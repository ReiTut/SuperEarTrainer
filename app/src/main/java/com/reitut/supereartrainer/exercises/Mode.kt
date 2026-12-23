package com.reitut.supereartrainer.exercises

import com.reitut.supereartrainer.theory.CHORDS
import com.reitut.supereartrainer.theory.INTERVALS
import com.reitut.supereartrainer.theory.SCALES

const val STREAK_GOAL = 15

val LEVELS = listOf("Beginner", "Novice", "Intermediate", "Advanced", "Expert", "Professional")

/** [levels] describes what each of the six levels adds. */
enum class Mode(val title: String, val glyph: String, val blurb: String, val levels: List<String>) {
    PITCH("Pitch", "A", "Name a single note", listOf(
        "The first note, its 3rd or its 5th", "The first five notes of a major scale", "A whole major scale",
        "All 12 notes in one octave", "Up to an octave above or below the first note", "Full range, with no first note to compare",
    )),
    INTERVALS("Intervals", "P5", "Measure the distance between two notes", listOf(
        "Major 3rd, 5th and octave", "Adds minor 3rd and 4th", "Adds 2nds and major 6th, up and down",
        "All 12 intervals, up and down", "All 12, also played together", "Compound intervals up to a 13th",
    )),
    CHORDS("Chords", "m7", "Recognise chord quality", listOf(
        "Major and minor", "Adds diminished and augmented", "Adds sus2 and sus4",
        "Adds 7th chords, no arpeggio", "All 7th chords, with inversions", "Adds 9ths, 13ths and altered chords",
    )),
    SCALES("Scales", "Do", "Identify a scale by its sound", listOf(
        "Major and natural minor", "Adds the pentatonics", "Adds harmonic minor and blues",
        "The common modes", "All modes and both jazz minors, up or down", "Altered, diminished, whole tone and more",
    )),
    DEGREES("Play by ear", "5", "Hear where a note sits in the key", listOf(
        "Notes 1, 3 and 5", "Notes 1 to 5", "The whole major scale",
        "Major and minor keys", "All 12 notes in any key", "All 12, wide range, only one chord to set the key",
    )),
    PROGRESSIONS("Progressions", "IV", "Follow the chords of a song", listOf(
        "I, IV and V", "Adds vi", "Adds ii and iii",
        "Minor keys and vii°", "Borrowed and secondary chords", "Jazz 7ths and substitutions",
    )),
    MELODY("Transcription", "♫", "Write down the melody you hear", listOf(
        "3 notes in C, mostly steps", "4 notes in easy keys", "5 notes in any major key",
        "6 notes, major or minor", "7 notes with chromatic notes", "8 notes, fast, wide leaps",
    )),
    TUNING("Tuning", "¢", "Judge whether a note is flat or sharp", listOf(
        "50 cents off", "35 cents off", "25 cents off", "15 cents off", "10 cents off", "6 cents off",
    )),
}
