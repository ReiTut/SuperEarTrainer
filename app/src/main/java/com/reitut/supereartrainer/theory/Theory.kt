package com.reitut.supereartrainer.theory



private const val LETTERS = "CDEFGAB"
private val NATURAL = listOf(0, 2, 4, 5, 7, 9, 11)

/** One chord or scale tone: distance from the root in semitones and in letter names. */
data class Tone(val semitones: Int, val steps: Int)

/** Reads a formula such as "1 b3 5 b7", where numbers are major-scale degrees. */
fun parseFormula(formula: String): List<Tone> = formula.split(' ').map { part ->
    val steps = part.trimStart('b', '#').toInt() - 1
    val shift = part.count { it == '#' } - part.count { it == 'b' }
    Tone(NATURAL[steps % 7] + 12 * (steps / 7) + shift, steps)
}

/** A named interval, chord or scale. */
data class Pattern(val name: String, val formula: String) {
    val tones = parseFormula(formula)
    val semitones = tones.map { it.semitones }
}

val INTERVALS = listOf(
    Pattern("Minor 2nd", "b2"), Pattern("Major 2nd", "2"), Pattern("Minor 3rd", "b3"),
    Pattern("Major 3rd", "3"), Pattern("Perfect 4th", "4"), Pattern("Tritone", "#4"),
    Pattern("Perfect 5th", "5"), Pattern("Minor 6th", "b6"), Pattern("Major 6th", "6"),
    Pattern("Minor 7th", "b7"), Pattern("Major 7th", "7"), Pattern("Octave", "8"),
    Pattern("Minor 9th", "b9"), Pattern("Major 9th", "9"), Pattern("Minor 10th", "b10"),
    Pattern("Major 10th", "10"), Pattern("Perfect 11th", "11"), Pattern("Sharp 11th", "#11"),
    Pattern("Perfect 12th", "12"), Pattern("Minor 13th", "b13"), Pattern("Major 13th", "13"),
)

val CHORDS = listOf(
    Pattern("Major", "1 3 5"), Pattern("Minor", "1 b3 5"),
    Pattern("Diminished", "1 b3 b5"), Pattern("Augmented", "1 3 #5"),
    Pattern("Sus2", "1 2 5"), Pattern("Sus4", "1 4 5"),
    Pattern("Major 7", "1 3 5 7"), Pattern("Dominant 7", "1 3 5 b7"), Pattern("Minor 7", "1 b3 5 b7"),
    Pattern("Half-dim 7", "1 b3 b5 b7"), Pattern("Diminished 7", "1 b3 b5 bb7"), Pattern("Minor-major 7", "1 b3 5 7"),
    Pattern("Major 9", "1 3 5 7 9"), Pattern("Dominant 9", "1 3 5 b7 9"), Pattern("Minor 9", "1 b3 5 b7 9"),
    Pattern("7♭9", "1 3 5 b7 b9"), Pattern("7♯9", "1 3 5 b7 #9"), Pattern("7♯11", "1 3 5 b7 #11"),
    Pattern("Dominant 13", "1 3 5 b7 9 13"),
)

val SCALES = listOf(
    Pattern("Major", "1 2 3 4 5 6 7"), Pattern("Natural minor", "1 2 b3 4 5 b6 b7"),
    Pattern("Major pentatonic", "1 2 3 5 6"), Pattern("Minor pentatonic", "1 b3 4 5 b7"),
    Pattern("Harmonic minor", "1 2 b3 4 5 b6 7"), Pattern("Blues", "1 b3 4 b5 5 b7"),
    Pattern("Dorian", "1 2 b3 4 5 6 b7"), Pattern("Phrygian", "1 b2 b3 4 5 b6 b7"),
    Pattern("Lydian", "1 2 3 #4 5 6 7"), Pattern("Mixolydian", "1 2 3 4 5 6 b7"),
    Pattern("Locrian", "1 b2 b3 4 b5 b6 b7"), Pattern("Melodic minor", "1 2 b3 4 5 6 7"),
    Pattern("Altered", "1 b2 b3 b4 b5 b6 b7"), Pattern("Lydian dominant", "1 2 3 #4 5 6 b7"),
    Pattern("Whole tone", "1 2 3 #4 #5 b7"), Pattern("Half-whole diminished", "1 b2 b3 3 #4 5 6 b7"),
    Pattern("Whole-half diminished", "1 2 b3 4 b5 b6 6 7"), Pattern("Phrygian dominant", "1 b2 3 4 5 b6 b7"),
)

/** Labels for the twelve keys of the on-screen keyboard. */
val PITCH_CLASSES = listOf("C", "C♯/D♭", "D", "D♯/E♭", "E", "F", "F♯/G♭", "G", "G♯/A♭", "A", "A♯/B♭", "B")

/** Letter index (0 = C) plus sharps (positive) or flats (negative). */
data class Spelling(val letter: Int, val accidental: Int) {
    val pitchClass get() = (NATURAL[letter] + accidental).mod(12)
    override fun toString() =
        LETTERS[letter] + if (accidental >= 0) "♯".repeat(accidental) else "♭".repeat(-accidental)
}

fun spell(root: Spelling, tone: Tone): Spelling {
    val letter = (root.letter + tone.steps).mod(7)
    val accidental = (root.pitchClass + tone.semitones - NATURAL[letter] + 6).mod(12) - 6
    return Spelling(letter, accidental)
}

/** Names the tones over [rootMidi], choosing the root spelling that needs the fewest accidentals. */
fun spellAll(rootMidi: Int, tones: List<Tone>): List<Spelling> {
    val roots = (0..6).flatMap { l -> (-1..1).map { Spelling(l, it) } }
        .filter { it.pitchClass == rootMidi.mod(12) && it.toString() !in listOf("C♭", "B♯", "E♯", "F♭") }
    return roots.map { root -> tones.map { spell(root, it) } }
        .minBy { names -> names.sumOf { it.accidental * it.accidental } }
}

fun keyName(tonicMidi: Int, minor: Boolean): String {
    val scale = SCALES[if (minor) 1 else 0]
    return "${spellAll(tonicMidi, scale.tones).first()} ${if (minor) "minor" else "major"}"
}

/** Scientific pitch name, middle C = C4 = MIDI 60. */
fun noteName(midi: Int) = PITCH_CLASSES[midi.mod(12)].split('/').joinToString("/") { it + (midi / 12 - 1) }
