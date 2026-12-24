package com.reitut.supereartrainer.exercises

import com.reitut.supereartrainer.theory.CHORDS
import com.reitut.supereartrainer.theory.Pattern
import com.reitut.supereartrainer.theory.SCALES
import com.reitut.supereartrainer.theory.keyName
import com.reitut.supereartrainer.theory.noteName
import kotlin.math.abs
import kotlin.random.Random

private val DEGREE_NAMES = listOf("1", "♭2", "2", "♭3", "3", "4", "♯4", "5", "♭6", "6", "♭7", "7")

internal fun degree(level: Int, r: Random): Question {
    val minor = level == 4 && r.nextBoolean()
    val pool = when {
        level == 1 -> listOf(0, 4, 7)
        level == 2 -> listOf(0, 2, 4, 5, 7)
        level >= 5 -> (0..11).toList()
        else -> SCALES[if (minor) 1 else 0].semitones
    }
    val tonic = (55..66).random(r)
    val target = pool.random(r)
    val octaves = if (level == 6) listOf(-12, 0, 12) else listOf(0)
    val note = octaves.map { tonic + target + it }.filter { it in LOWEST_NOTE..HIGHEST_NOTE }.random(r)
    val setup = if (level == 6) playChords(tonic, listOf("I"), 1.4) else playChords(tonic, cadence(minor), 0.75)
    val start = setup.maxOf { it.start + it.length } + 0.3
    return Question(
        prompt = "The chords set the key. Which note of the scale follows?",
        options = pool.map { DEGREE_NAMES[it] },
        answer = listOf(DEGREE_NAMES[target]),
        notes = setup + Note(note, start, 1.8),
        reveal = "Note ${DEGREE_NAMES[target]} in ${keyName(tonic, minor)}",
        // In the octave of the note that played. The highest have no sound file there, so they go one octave down.
        sounds = pool.map { note - target + it }.map { if (it > HIGHEST_NOTE) it - 12 else it },
    )
}

/** Roman numerals: root above the tonic in semitones, and chord formula. */
val NUMERALS: Map<String, Pair<Int, Pattern>> = run {
    fun c(name: String) = CHORDS.first { it.name == name }
    mapOf(
        "I" to (0 to c("Major")), "ii" to (2 to c("Minor")), "iii" to (4 to c("Minor")), "IV" to (5 to c("Major")),
        "V" to (7 to c("Major")), "vi" to (9 to c("Minor")), "vii°" to (11 to c("Diminished")),
        "i" to (0 to c("Minor")), "iv" to (5 to c("Minor")), "♭III" to (3 to c("Major")),
        "♭VI" to (8 to c("Major")), "♭VII" to (10 to c("Major")), "V/V" to (2 to c("Major")),
        "Imaj7" to (0 to c("Major 7")), "ii7" to (2 to c("Minor 7")), "iii7" to (4 to c("Minor 7")),
        "IVmaj7" to (5 to c("Major 7")), "V7" to (7 to c("Dominant 7")), "vi7" to (9 to c("Minor 7")),
        "V7/ii" to (9 to c("Dominant 7")), "♭II7" to (1 to c("Dominant 7")),
    )
}

private fun cadence(minor: Boolean) = if (minor) listOf("i", "iv", "V", "i") else listOf("I", "IV", "V", "I")

/** Plays chords with the root in the bass and the upper notes moving as little as possible. */
private fun playChords(tonic: Int, numerals: List<String>, length: Double): List<Note> {
    var previous = listOf(60, 64, 67)
    return numerals.flatMapIndexed { i, numeral ->
        val (offset, pattern) = NUMERALS.getValue(numeral)
        val classes = pattern.semitones.map { (tonic + offset + it) % 12 }
        val upper = (55..66).filter { it % 12 in classes }.map { lowest ->
            (lowest until lowest + 12).filter { it % 12 in classes }
        }.minBy { voicing -> abs(voicing.average() - previous.average()) }
        previous = upper
        val bass = (LOWEST_NOTE until LOWEST_NOTE + 12).first { it % 12 == (tonic + offset) % 12 }
        (upper + bass).map { Note(it, i * length, if (i == numerals.lastIndex) length + 0.6 else length) }
    }
}

internal fun progression(level: Int, r: Random): Question {
    val minor = level == 4 && r.nextBoolean()
    val pool = when {
        level == 1 -> listOf("I", "IV", "V")
        level == 2 -> listOf("I", "IV", "V", "vi")
        level == 3 -> listOf("I", "ii", "iii", "IV", "V", "vi")
        minor -> listOf("i", "♭III", "iv", "V", "♭VI", "♭VII")
        level == 4 -> listOf("I", "ii", "iii", "IV", "V", "vi", "vii°")
        level == 5 -> listOf("I", "ii", "iii", "IV", "V", "vi", "iv", "♭VI", "♭VII", "V/V")
        else -> listOf("Imaj7", "ii7", "iii7", "IVmaj7", "V7", "vi7", "V7/ii", "♭II7")
    }
    val chords = mutableListOf(pool.first())
    repeat(if (level == 6) 4 else 3) { chords += pool.filter { it != chords.last() }.random(r) }
    val tonic = (55..66).random(r)
    return Question(
        prompt = "Which chords follow the first one?",
        options = pool,
        answer = chords.drop(1),
        notes = playChords(tonic, chords, if (level == 6) 1.1 else 1.3),
        reveal = "${chords.joinToString("  ")} in ${keyName(tonic, minor)}",
        given = chords.first(),
    )
}

internal fun melody(level: Int, r: Random): Question {
    val minor = level >= 4 && r.nextBoolean()
    val tonic = when (level) { 1 -> 60; 2 -> listOf(60, 65, 67).random(r); else -> (55..67).random(r) }
    val scale = SCALES[if (minor) 1 else 0].semitones + 12
    val ladder = (if (level <= 2) scale.take(5) else scale).map { tonic + it }
    val leap = listOf(2, 2, 3, 4, 4, 7)[level - 1]
    var position = ladder.indices.random(r)
    val midis = mutableListOf(ladder[position])
    repeat(level + 1) {
        position = ladder.indices.filter { ladder[it] != midis.last() && it != position && abs(it - position) <= leap }.random(r)
        val chromatic = ladder[position] + if (r.nextBoolean()) 1 else -1
        midis += if (level >= 5 && r.nextInt(100) < 30 && chromatic != midis.last()) chromatic else ladder[position]
    }
    val setup = playChords(tonic, if (level >= 5) listOf(if (minor) "i" else "I") else cadence(minor), 0.7)
    val start = setup.maxOf { it.start + it.length } + 0.3
    val step = listOf(0.75, 0.7, 0.62, 0.55, 0.48, 0.38)[level - 1]
    val labels = midis.map(::noteName)
    val outside = if (level >= 5) 1 else 0 // chromatic notes can go just past the scale
    val choices = if (level <= 2) ladder else (ladder.first() - outside..ladder.last() + outside).toList()
    return Question(
        prompt = "${keyName(tonic, minor)}. Which notes follow?",
        options = choices.map(::noteName),
        answer = labels.drop(1),
        notes = setup + midis.mapIndexed { i, m -> Note(m, start + i * step, if (i == midis.lastIndex) 1.2 else step) },
        reveal = "The melody was ${labels.joinToString("  ")}",
        given = labels.first(),
        keyboard = true,
        sounds = choices,
    )
}
