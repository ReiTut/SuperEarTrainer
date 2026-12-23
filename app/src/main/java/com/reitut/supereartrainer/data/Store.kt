package com.reitut.supereartrainer.data

import com.reitut.supereartrainer.exercises.LEVELS
import android.util.AtomicFile
import java.io.File
import java.io.IOException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val APP_MARK = "SuperEarTrainer"
private const val DATA_VERSION = 1
private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

fun encode(data: AppData): String = json.encodeToString(data.copy(app = APP_MARK, version = DATA_VERSION))

/** Reads saved or imported data. Throws [IllegalArgumentException] with a message for the user. */
fun decode(text: String): AppData {
    val data = try { json.decodeFromString<AppData>(text) } catch (e: IllegalArgumentException) {
        throw IllegalArgumentException("This file is not a Super Ear Trainer backup.", e)
    }
    require(data.app == APP_MARK) { "This file is not a Super Ear Trainer backup." }
    require(data.version <= DATA_VERSION) { "This backup comes from a newer version. Update the app first." }
    require(data.progress.values.all { p ->
        p.level in 1..LEVELS.size && p.streak >= 0 && p.bestStreak >= p.streak &&
            p.byLevel.all { (level, t) -> level in 1..LEVELS.size && t.correct in 0..t.total }
    }) { "This backup is damaged." }
    return data
}

class Store(private val file: File) {
    private val atomic = AtomicFile(file)

    fun load(): AppData = try {
        decode(atomic.readFully().decodeToString())
    } catch (_: IOException) {
        AppData() // first start
    } catch (_: IllegalArgumentException) {
        file.copyTo(File(file.path + ".damaged"), overwrite = true) // keep it: the next save replaces the original
        AppData()
    }

    @Synchronized
    fun save(data: AppData) {
        val out = atomic.startWrite()
        try {
            out.write(encode(data).encodeToByteArray())
            atomic.finishWrite(out)
        } catch (e: IOException) {
            atomic.failWrite(out)
            throw e
        }
    }
}
