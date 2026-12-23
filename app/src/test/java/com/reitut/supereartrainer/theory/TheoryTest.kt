package com.reitut.supereartrainer.theory

import org.junit.Assert.assertEquals
import org.junit.Test

/** Compares our theory with theory.txt, which the independent "tonal" library generated (tools/samples/golden.mjs). */
class TheoryTest {
    private val golden = javaClass.getResource("/theory.txt")!!.readText().trim().lines().map { it.split('|') }

    private val intervalIds = listOf("2m", "2M", "3m", "3M", "4P", "4A", "5P", "6m", "6M", "7m", "7M", "8P", "9m", "9M", "10m", "10M", "11P", "11A", "12P", "13m", "13M")
    private val chordIds = listOf("M", "m", "dim", "aug", "sus2", "sus4", "maj7", "7", "m7", "m7b5", "dim7", "mMaj7", "maj9", "9", "m9", "7b9", "7#9", "7#11", "13")
    private val scaleIds = listOf("major", "minor", "major pentatonic", "minor pentatonic", "harmonic minor", "minor blues", "dorian", "phrygian", "lydian", "mixolydian", "locrian", "melodic minor", "altered", "lydian dominant", "whole tone", "half-whole diminished", "diminished", "phrygian dominant")
    // Same notes, but musicians spell these scales in more than one accepted way.
    private val spellingVaries = setOf("altered", "whole tone", "half-whole diminished", "diminished")

    private fun parse(name: String) = Spelling("CDEFGAB".indexOf(name[0]), name.count { it == '#' } - name.drop(1).count { it == 'b' })

    @Test fun everyPatternMatchesTheReferenceInEveryKey() {
        val ours = mapOf("I" to intervalIds.zip(INTERVALS), "C" to chordIds.zip(CHORDS), "S" to scaleIds.zip(SCALES))
        assertEquals(INTERVALS.size, intervalIds.size); assertEquals(CHORDS.size, chordIds.size); assertEquals(SCALES.size, scaleIds.size)
        var checked = 0
        for ((kind, id, root, semitones, notes) in golden) {
            val pattern = ours.getValue(kind).first { it.first == id }.second
            assertEquals("$id semitones", semitones, pattern.semitones.joinToString(" "))
            val spelled = pattern.tones.map { spell(parse(root), it) }
            val expected = notes.split(' ').map(::parse)
            assertEquals("$root $id sound", expected.map { it.pitchClass }, spelled.map { it.pitchClass })
            if (id !in spellingVaries) assertEquals("$root $id names", expected, spelled)
            checked++
        }
        assertEquals((21 + 19 + 18) * 17, checked)
    }

    @Test fun picksTheUsualKeyNames() {
        assertEquals(listOf("C", "D♭", "D", "E♭", "E", "F", "G", "A♭", "A", "B♭", "B"), (60..71).filter { it != 66 }.map { keyName(it, false).substringBefore(' ') })
        assertEquals("C♯ minor", keyName(61, true))
        assertEquals("C4", noteName(60)); assertEquals("A4", noteName(69)); assertEquals("E2", noteName(40))
    }
}
