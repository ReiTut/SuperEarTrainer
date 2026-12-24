package com.reitut.supereartrainer.exercises

import com.reitut.supereartrainer.data.Progress
import com.reitut.supereartrainer.data.Tally
import com.reitut.supereartrainer.theory.CHORDS
import com.reitut.supereartrainer.theory.INTERVALS
import com.reitut.supereartrainer.theory.SCALES
import com.reitut.supereartrainer.theory.noteName
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class ExercisesTest {
    private fun questions(mode: Mode, level: Int) = Random(mode.ordinal * 10 + level).let { r -> List(1500) { newQuestion(mode, level, random = r) } }

    @Test fun everyQuestionIsAnswerableAndPlayable() {
        for (mode in Mode.entries) {
            assertEquals(LEVELS.size, mode.levels.size)
            for (level in 1..LEVELS.size) for (q in questions(mode, level)) {
                assertTrue("$mode $level $q", q.answer.isNotEmpty() && q.options.containsAll(q.answer))
                assertEquals(q.options.size, q.options.toSet().size)
                assertTrue("$mode $level $q", q.notes.all { it.midi in LOWEST_NOTE..HIGHEST_NOTE && it.length > 0 && it.length <= 2.6 })
                assertEquals("doubled note in $q", q.notes.size, q.notes.map { it.midi to it.start }.toSet().size)
                assertTrue(q.cents().isEmpty() || mode == Mode.TUNING)
            }
        }
    }

    private fun Question.cents() = notes.map { it.cents }.filter { it != 0 }

    @Test fun everyOptionGetsAsked() {
        for (mode in Mode.entries) for (level in 1..LEVELS.size) {
            val all = questions(mode, level)
            // Exact notes move with each question, so compare them without the octave.
            fun names(labels: List<String>) = labels.map { if (all[0].keyboard) it.filterNot(Char::isDigit) else it }.toSet()
            assertEquals("$mode $level", names(all.flatMap { it.options }), names(all.flatMap { it.answer }))
            if (mode == Mode.PITCH) assertEquals("$level", all[0].options.indices.toSet(), all.map { it.options.indexOf(it.answer[0]) }.toSet())
        }
    }

    /** A level has no end: questions keep coming, and the same one never plays twice in a row. */
    @Test fun levelsNeverRunOutOrRepeatBackToBack() {
        for (mode in Mode.entries) for (level in 1..LEVELS.size) {
            val random = Random(level)
            var question = newQuestion(mode, level, random = random)
            val heard = mutableSetOf(question.notes)
            repeat(3000) {
                val next = newQuestion(mode, level, question, random)
                assertNotEquals("$mode $level", question.notes, next.notes)
                question = next
                heard += next.notes
            }
            assertTrue("$mode $level has only ${heard.size} different sounds", heard.size >= 9)
        }
    }

    /** Works the answer out again from the notes that will sound, not from how the question was built. */
    @Test fun theSoundMatchesTheAnswer() {
        for (level in 1..LEVELS.size) {
            for (q in questions(Mode.PITCH, level)) assertEquals(listOf(q.answer[0], q.reveal), List(2) { noteName(q.notes.last().midi) })
            for (q in questions(Mode.INTERVALS, level)) {
                val size = kotlin.math.abs(q.notes[0].midi - q.notes[1].midi)
                assertEquals(size, INTERVALS.first { it.name == q.answer[0] }.semitones[0])
                assertTrue("too low for a phone speaker: $q", q.notes.all { it.midi >= 60 })
            }
            for (q in questions(Mode.CHORDS, level)) {
                val block = q.notes.filter { it.start == q.notes.last().start }.map { it.midi % 12 }.toSet()
                val wanted = CHORDS.first { it.name == q.answer[0] }.semitones
                assertTrue("$q", (0..11).any { root -> wanted.map { (it + root) % 12 }.toSet() == block })
                val others = q.options.filter { name -> name != q.answer[0] && (0..11).any { root -> CHORDS.first { it.name == name }.semitones.map { (it + root) % 12 }.toSet() == block } }
                // Only sus2/sus4 share notes, and those are never inverted, so the bass tells them apart.
                assertTrue("$q could also be $others", others.all { it.startsWith("Sus") && q.answer[0].startsWith("Sus") })
            }
            for (q in questions(Mode.SCALES, level)) {
                val midis = q.notes.map { it.midi }.sorted()
                assertEquals(SCALES.first { it.name == q.answer[0] }.semitones + 12, midis.map { it - midis[0] })
            }
            for (q in questions(Mode.TUNING, level)) {
                assertEquals(q.answer[0], listOf("Flat", "In tune", "Sharp")[Integer.signum(q.notes[1].cents) + 1])
            }
            for (q in questions(Mode.DEGREES, level)) {
                val tonicBass = q.notes.filter { it.start == 0.0 }.minOf { it.midi }
                val degrees = listOf("1", "♭2", "2", "♭3", "3", "4", "♯4", "5", "♭6", "6", "♭7", "7")
                assertEquals(q.answer[0], degrees[(q.notes.last().midi - tonicBass).mod(12)])
            }
            for (q in questions(Mode.PROGRESSIONS, level)) {
                val chords = q.notes.groupBy { it.start }.toSortedMap().values.toList()
                val tonic = chords[0].minOf { it.midi }
                assertEquals(q.answer.size + 1, chords.size)
                (listOf(q.given!!) + q.answer).zip(chords).forEach { (numeral, notes) ->
                    val (offset, pattern) = NUMERALS.getValue(numeral)
                    assertEquals("$q", pattern.semitones.map { (it + tonic + offset) % 12 }.toSet(), notes.map { it.midi % 12 }.toSet())
                    assertEquals("root in bass", (tonic + offset) % 12, notes.minOf { it.midi } % 12)
                }
            }
            for (q in questions(Mode.MELODY, level)) {
                val tune = q.notes.takeLast(q.answer.size + 1).map { it.midi }
                assertEquals(listOf(q.given!!) + q.answer, tune.map(::noteName))
                assertEquals(level + 2, tune.size)
                assertTrue("$q", tune.zipWithNext().all { (a, b) -> a != b })
            }
        }
    }

    /** A picked note is played, so each choice must sound like its name, and the right one like the question. */
    @Test fun everyNoteToPickHasItsOwnSound() {
        for (mode in Mode.entries) for (level in 1..LEVELS.size) for (q in questions(mode, level)) {
            if (mode !in listOf(Mode.PITCH, Mode.INTERVALS, Mode.DEGREES, Mode.MELODY)) { assertTrue("$q", q.sounds.isEmpty()); continue }
            // Wrong intervals can go above C6, as far as AudioTest listens.
            val highest = if (mode == Mode.INTERVALS) HIGHEST_NOTE + 9 else HIGHEST_NOTE
            assertTrue("no sound: $q", q.sounds.all { it in LOWEST_NOTE..highest })
            assertEquals("$q", q.notes.last().midi, q.sounds[q.options.indexOf(q.answer.last())])
            if (mode == Mode.INTERVALS) {
                val (first, second) = q.notes.map { it.midi }
                val direction = Integer.signum(second - first)
                assertEquals("$q", q.options, q.sounds.map { s -> INTERVALS.first { it.semitones[0] == (s - first) * direction }.name })
            } else if (q.keyboard) assertEquals(q.options, q.sounds.map(::noteName)) else {
                val degrees = listOf("1", "♭2", "2", "♭3", "3", "4", "♯4", "5", "♭6", "6", "♭7", "7")
                val tonic = q.notes.filter { it.start == 0.0 }.minOf { it.midi }
                assertEquals("$q", q.options, q.sounds.map { degrees[(it - tonic).mod(12)] })
            }
        }
    }

    /** The screen names the first note, so that name must be what plays, and it must vary. */
    @Test fun pitchNamesTheFirstNoteItPlays() {
        for (level in 1..5) {
            val all = questions(Mode.PITCH, level)
            for (q in all) {
                assertEquals(2, q.notes.size)
                assertEquals("After ${noteName(q.notes[0].midi)}, which note?", q.prompt)
            }
            assertEquals("every note can come first", 12, all.map { it.notes[0].midi % 12 }.toSet().size)
        }
        assertTrue(questions(Mode.PITCH, 6).all { it.notes.size == 1 && it.prompt == "Which note is this?" })
    }

    @Test fun fifteenInARowOffersTheNextLevel() {
        var p = Progress()
        repeat(14) { p = p.answered(true); assertFalse(p.earnedLevelUp) }
        assertTrue(p.answered(true).earnedLevelUp)
        assertEquals(0, p.answered(false).streak)
        assertFalse(p.answered(false).earnedLevelUp)
        assertEquals(Progress(level = 2, bestStreak = 15, byLevel = mapOf(1 to Tally(15, 15))), p.answered(true).atLevel(2))
        p = Progress(level = 6); repeat(15) { p = p.answered(true) }
        assertFalse(p.earnedLevelUp)
    }
}
