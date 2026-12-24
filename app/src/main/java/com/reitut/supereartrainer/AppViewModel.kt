package com.reitut.supereartrainer

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.reitut.supereartrainer.audio.Player
import com.reitut.supereartrainer.audio.SAMPLE_RATE
import com.reitut.supereartrainer.data.AppData
import com.reitut.supereartrainer.data.Store
import com.reitut.supereartrainer.data.decode
import com.reitut.supereartrainer.data.encode
import com.reitut.supereartrainer.exercises.Mode
import com.reitut.supereartrainer.exercises.Note
import com.reitut.supereartrainer.exercises.Question
import com.reitut.supereartrainer.exercises.newQuestion
import com.reitut.supereartrainer.updates.UpdateState
import com.reitut.supereartrainer.updates.Updater
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class App : Application() {
    val updater by lazy { Updater(this) }
    /** For the updater. Work tied to a screen stops when the screen closes, which would leave the updater busy for ever. */
    val scope = MainScope()
}

/** The question on screen and what the user entered so far. */
data class Session(val mode: Mode, val question: Question, val picked: List<String> = emptyList(), val checked: Boolean = false) {
    val correct get() = picked == question.answer
    val complete get() = picked.size == question.answer.size
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(File(app.filesDir, "data.json"))
    private val saving = Mutex()
    private val player = Player(app)
    private var playing: Job? = null
    val updater = getApplication<App>().updater

    var data by mutableStateOf(store.load()); private set
    var session by mutableStateOf<Session?>(null); private set
    var showSettings by mutableStateOf(false)
    var offerLevelUp by mutableStateOf(false); private set
    /** One-off message for the user, shown as a snackbar. */
    var message by mutableStateOf<String?>(null)
    /** A backup that was read and waits for confirmation. */
    var pendingImport by mutableStateOf<AppData?>(null)

    init {
        if (data.autoUpdate) checkForUpdate()
    }

    fun checkForUpdate() { getApplication<App>().scope.launch { updater.check() } }

    fun installUpdate(ready: UpdateState.Ready) { getApplication<App>().scope.launch { updater.install(ready) } }

    fun change(new: AppData) {
        data = new
        viewModelScope.launch {
            // The newest state wins, whatever order the saves run in.
            try { saving.withLock { withContext(Dispatchers.IO) { store.save(data) } } } catch (e: IOException) {
                Log.e("SuperEarTrainer", "save failed", e)
                message = "Your progress could not be saved. Check the free storage."
            }
        }
    }

    fun open(mode: Mode) = ask(mode)

    fun close() {
        stopSound()
        session = null
        offerLevelUp = false
    }

    private fun ask(mode: Mode) {
        val question = newQuestion(mode, data.of(mode).level, session?.takeIf { it.mode == mode }?.question)
        session = Session(mode, question)
        replay()
    }

    fun next() { session?.let { ask(it.mode) } }

    fun replay() { session?.let { play(it.question.notes) } }

    /** Leaves out what comes before [from], in seconds. */
    private fun play(notes: List<Note>, from: Double = 0.0) {
        playing?.cancel()
        playing = viewModelScope.launch {
            val pcm = withContext(Dispatchers.Default) { player.prepare(notes, data.instrument).let { it.copyOfRange((from * SAMPLE_RATE).toInt(), it.size) } }
            try { player.play(pcm) } catch (e: RuntimeException) {
                Log.e("SuperEarTrainer", "playback failed", e)
                message = "The sound could not be played."
            }
        }
    }

    fun stopSound() {
        playing?.cancel()
        player.stop()
    }

    fun pick(option: String) {
        val s = session ?: return
        if (s.checked || s.complete) return
        session = s.copy(picked = s.picked + option)
        s.question.sounds.getOrNull(s.question.options.indexOf(option))?.let {
            // Mixed after its question, because alone it would be about twice as loud as the notes to compare it with.
            val end = s.question.notes.maxOf { note -> note.start + note.length } + 0.1
            play(s.question.notes + Note(it, end, 1.8), from = end)
        }
        if (s.question.answer.size == 1) check()
    }

    fun undo() { session?.let { if (!it.checked) session = it.copy(picked = it.picked.dropLast(1)) } }

    fun check() {
        val s = session ?: return
        if (s.checked || !s.complete) return
        session = s.copy(checked = true)
        val progress = data.of(s.mode).answered(s.correct)
        change(data.copy(progress = data.progress + (s.mode to progress)))
        offerLevelUp = progress.earnedLevelUp
    }

    fun answerLevelUp(accepted: Boolean) {
        offerLevelUp = false
        val mode = session?.mode ?: return
        if (accepted) setLevel(mode, data.of(mode).level + 1)
    }

    fun setLevel(mode: Mode, level: Int) {
        if (level != data.of(mode).level) change(data.copy(progress = data.progress + (mode to data.of(mode).atLevel(level))))
        if (session?.mode == mode) ask(mode)
    }

    fun export(target: Uri) {
        viewModelScope.launch {
            message = try {
                withContext(Dispatchers.IO) {
                    val out = getApplication<App>().contentResolver.openOutputStream(target, "wt") ?: throw IOException()
                    out.use { it.write(encode(data).encodeToByteArray()) }
                }
                "Backup saved."
            } catch (e: IOException) { "The backup could not be saved." } catch (e: SecurityException) { "The backup could not be saved." }
        }
    }

    fun readBackup(source: Uri) {
        viewModelScope.launch {
            try {
                pendingImport = withContext(Dispatchers.IO) {
                    val input = getApplication<App>().contentResolver.openInputStream(source) ?: throw IOException()
                    val bytes = ByteArray(MAX_BACKUP + 1)
                    val size = input.use { stream ->
                        var n = 0
                        while (n < bytes.size) { val read = stream.read(bytes, n, bytes.size - n); if (read < 0) break; n += read }
                        n
                    }
                    require(size <= MAX_BACKUP) { "This file is not a Super Ear Trainer backup." }
                    decode(bytes.decodeToString(0, size))
                }
            } catch (e: IOException) { message = "The file could not be read." } catch (e: SecurityException) {
                message = "The file could not be read."
            } catch (e: IllegalArgumentException) { message = e.message }
        }
    }

    fun confirmImport() {
        pendingImport?.let { change(it); message = "Backup restored." }
        pendingImport = null
    }

    override fun onCleared() = player.stop()

    private companion object { const val MAX_BACKUP = 1_000_000 }
}
