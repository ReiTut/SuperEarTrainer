package com.reitut.supereartrainer.exercises

import kotlin.random.Random

const val LOWEST_NOTE = 40 // E2
const val HIGHEST_NOTE = 84 // C6

/** A note to play. [cents] detunes it, for the tuning exercise only. */
data class Note(val midi: Int, val start: Double, val length: Double, val cents: Int = 0)

data class Question(
    val prompt: String,
    /** With [keyboard], exact notes from low to high, such as "E4". */
    val options: List<String>,
    /** What the user must enter, in order. One entry for a simple choice. */
    val answer: List<String>,
    val notes: List<Note>,
    /** Shown once answered. */
    val reveal: String,
    /** First item of a sequence, shown up front. */
    val given: String? = null,
    val keyboard: Boolean = false,
    /** The MIDI note of each option, played when it is picked. Empty when an option is more than one note, such as a chord. */
    val sounds: List<Int> = emptyList(),
)

fun newQuestion(mode: Mode, level: Int, previous: Question? = null, random: Random = Random): Question {
    var question = generate(mode, level, random)
    repeat(20) { if (question.notes == previous?.notes) question = generate(mode, level, random) }
    return question
}

private fun generate(mode: Mode, level: Int, r: Random) = when (mode) {
    Mode.PITCH -> pitch(level, r)
    Mode.INTERVALS -> interval(level, r)
    Mode.CHORDS -> chord(level, r)
    Mode.SCALES -> scale(level, r)
    Mode.DEGREES -> degree(level, r)
    Mode.PROGRESSIONS -> progression(level, r)
    Mode.MELODY -> melody(level, r)
    Mode.TUNING -> tuning(level, r)
}
