package com.reitut.supereartrainer.data

import com.reitut.supereartrainer.audio.Instrument
import com.reitut.supereartrainer.exercises.LEVELS
import com.reitut.supereartrainer.exercises.Mode
import com.reitut.supereartrainer.exercises.STREAK_GOAL
import kotlinx.serialization.Serializable

enum class ThemeChoice(val title: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

/** Where the user enters notes. Separate from the instrument that plays. */
enum class NoteInput(val title: String) { PIANO("Piano keys"), GUITAR("Guitar neck") }

@Serializable
data class Tally(val correct: Int = 0, val total: Int = 0)

@Serializable
data class Progress(
    val level: Int = 1,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val byLevel: Map<Int, Tally> = emptyMap(),
) {
    val tally get() = byLevel[level] ?: Tally()

    fun answered(correct: Boolean): Progress {
        val newStreak = if (correct) streak + 1 else 0
        val newTally = Tally(tally.correct + if (correct) 1 else 0, tally.total + 1)
        return copy(streak = newStreak, bestStreak = maxOf(bestStreak, newStreak), byLevel = byLevel + (level to newTally))
    }

    /** True after every 15 right answers in a row, until the last level. */
    val earnedLevelUp get() = streak > 0 && streak % STREAK_GOAL == 0 && level < LEVELS.size

    fun atLevel(new: Int) = copy(level = new.coerceIn(1, LEVELS.size), streak = 0)
}

/** Everything the app remembers. The backup file is this same object. */
@Serializable
data class AppData(
    val app: String = "",
    val version: Int = 0,
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val instrument: Instrument = Instrument.PIANO,
    val noteInput: NoteInput = NoteInput.PIANO,
    val autoUpdate: Boolean = true,
    val progress: Map<Mode, Progress> = emptyMap(),
) {
    fun of(mode: Mode) = progress[mode] ?: Progress()
}
