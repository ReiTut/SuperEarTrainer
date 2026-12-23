package com.reitut.supereartrainer.exercises

import com.reitut.supereartrainer.theory.CHORDS
import com.reitut.supereartrainer.theory.INTERVALS
import com.reitut.supereartrainer.theory.PITCH_CLASSES
import com.reitut.supereartrainer.theory.SCALES
import com.reitut.supereartrainer.theory.Tone
import com.reitut.supereartrainer.theory.spellAll
import kotlin.random.Random

internal fun pitch(level: Int, r: Random): Question {
    // The first note can be any note. The choices move with it, so a level is equally hard from every start.
    val first = (48..72).random(r)
    val steps = when (level) {
        1 -> listOf(0, 4, 7)
        2 -> listOf(0, 2, 4, 5, 7)
        3 -> listOf(0, 2, 4, 5, 7, 9, 11)
        else -> (0..11).toList()
    }
    val note = when (level) {
        5 -> (48..83).random(r)
        6 -> (LOWEST_NOTE..HIGHEST_NOTE).random(r)
        else -> first + steps.random(r)
    }
    val compare = level < 6
    return Question(
        prompt = if (compare) "First note: ${PITCH_CLASSES[first % 12]}. Which note follows?" else "Which note is this?",
        options = steps.map { PITCH_CLASSES[(first + it) % 12] },
        answer = listOf(PITCH_CLASSES[note % 12]),
        notes = if (compare) listOf(Note(first, 0.0, 0.9), Note(note, 1.3, 1.8)) else listOf(Note(note, 0.0, 2.0)),
        // Only the name is asked: the piano has one octave, and the neck may not reach the note that played.
        reveal = "${PITCH_CLASSES[note % 12]}, in any octave",
        keyboard = true,
        firstNote = if (compare) first else null,
    )
}

internal fun interval(level: Int, r: Random): Question {
    val pool = when (level) {
        1 -> listOf(4, 7, 12)
        2 -> listOf(3, 4, 5, 7, 12)
        3 -> listOf(1, 2, 3, 4, 5, 7, 9, 12)
        4, 5 -> (1..12).toList()
        else -> (1..21).toList()
    }
    val chosen = INTERVALS[pool.random(r) - 1]
    val low = (48..minOf(67, HIGHEST_NOTE - chosen.semitones[0])).random(r)
    val high = low + chosen.semitones[0]
    val (lowName, highName) = spellAll(low, listOf(Tone(0, 0)) + chosen.tones)
    val shape = when (level) { 1, 2 -> 0; 3, 4 -> r.nextInt(2); else -> r.nextInt(3) }
    return Question(
        prompt = if (shape == 2) "Two notes together. Which interval?" else "Which interval is this?",
        options = pool.map { INTERVALS[it - 1].name },
        answer = listOf(chosen.name),
        notes = when (shape) {
            0 -> listOf(Note(low, 0.0, 0.9), Note(high, 0.9, 1.5))
            1 -> listOf(Note(high, 0.0, 0.9), Note(low, 0.9, 1.5))
            else -> listOf(Note(low, 0.0, 2.2), Note(high, 0.0, 2.2))
        },
        reveal = when (shape) {
            0 -> "${chosen.name} up, $lowName to $highName"
            1 -> "${chosen.name} down, $highName to $lowName"
            else -> "${chosen.name}, $lowName and $highName"
        },
    )
}

internal fun chord(level: Int, r: Random): Question {
    val pool = CHORDS.take(listOf(2, 4, 6, 9, 12, 19)[level - 1])
    val chosen = pool.random(r)
    val root = (48..60).random(r)
    // Inverted sus2 chords are sus4 chords, and inverted 9ths blur into other chords, so those stay in root position.
    val canInvert = level >= 5 && !chosen.name.startsWith("Sus") && chosen.semitones.last() < 12
    val inversion = if (canInvert) r.nextInt(chosen.tones.size) else 0
    val midis = chosen.semitones.mapIndexed { i, s -> root + s + if (i < inversion) 12 else 0 }.sorted()
    val arpeggio = if (level <= 3) midis.mapIndexed { i, m -> Note(m, i * 0.45, 0.45) } else emptyList()
    val blockStart = arpeggio.size * 0.45
    val names = spellAll(root, chosen.tones).joinToString(" ")
    return Question(
        prompt = "Which chord is this?",
        options = pool.map { it.name },
        answer = listOf(chosen.name),
        notes = arpeggio + midis.map { Note(it, blockStart, 2.4) },
        reveal = "${chosen.name}, $names" + listOf("", " (1st inversion)", " (2nd inversion)", " (3rd inversion)")[inversion],
    )
}

internal fun scale(level: Int, r: Random): Question {
    fun named(vararg names: String) = names.map { n -> SCALES.first { it.name == n } }
    val pool = when (level) {
        1, 2, 3 -> SCALES.take(level * 2)
        4 -> named("Major", "Natural minor", "Dorian", "Phrygian", "Lydian", "Mixolydian")
        5 -> named("Major", "Natural minor", "Dorian", "Phrygian", "Lydian", "Mixolydian", "Locrian", "Harmonic minor", "Melodic minor")
        else -> named(
            "Dorian", "Phrygian", "Lydian", "Mixolydian", "Locrian", "Harmonic minor", "Melodic minor", "Altered",
            "Lydian dominant", "Phrygian dominant", "Whole tone", "Half-whole diminished", "Whole-half diminished",
        )
    }
    val chosen = pool.random(r)
    val root = (48..67).random(r)
    val step = listOf(0.45, 0.42, 0.4, 0.36, 0.32, 0.26)[level - 1]
    val up = (chosen.semitones + 12).map { root + it }
    val midis = if (level >= 5 && r.nextBoolean()) up.reversed() else up
    return Question(
        prompt = "Which scale is this?",
        options = pool.map { it.name },
        answer = listOf(chosen.name),
        notes = midis.mapIndexed { i, m -> Note(m, i * step, if (i == midis.lastIndex) 1.4 else step) },
        reveal = "${chosen.name}, ${spellAll(root, chosen.tones).joinToString(" ")}",
    )
}

internal fun tuning(level: Int, r: Random): Question {
    val cents = listOf(50, 35, 25, 15, 10, 6)[level - 1]
    val note = (52..76).random(r)
    val names = listOf("Flat", "In tune", "Sharp")
    val choice = r.nextInt(3)
    return Question(
        prompt = "The first note is in tune. How is the second?",
        options = names,
        answer = listOf(names[choice]),
        notes = listOf(Note(note, 0.0, 1.2), Note(note, 1.4, 1.6, (choice - 1) * cents)),
        reveal = if (choice == 1) "Both notes were the same" else "The second note was $cents cents ${names[choice].lowercase()}",
    )
}
