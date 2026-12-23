package com.reitut.supereartrainer.trainer

import com.reitut.supereartrainer.exercises.LEVELS
import com.reitut.supereartrainer.exercises.Mode
import com.reitut.supereartrainer.exercises.newQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GuitarNeckTest {
    /** Typed from a standard-tuning fretboard chart, frets 0 to 12, high E first. */
    private val chart = listOf(
        "E F F♯ G G♯ A A♯ B C C♯ D D♯ E",
        "B C C♯ D D♯ E F F♯ G G♯ A A♯ B",
        "G G♯ A A♯ B C C♯ D D♯ E F F♯ G",
        "D D♯ E F F♯ G G♯ A A♯ B C C♯ D",
        "A A♯ B C C♯ D D♯ E F F♯ G G♯ A",
        "E F F♯ G G♯ A A♯ B C C♯ D D♯ E",
    )

    @Test fun everyPositionMatchesTheChart() {
        assertEquals(chart, OPEN_STRINGS.indices.map { s -> (0..12).joinToString(" ") { neckNote(s, it).substringBefore('/') } })
    }

    /** The neck does not scroll, so every section must hold every possible answer and the first note at its real pitch. */
    @Test fun theSectionShownHoldsEveryAnswerAndTheFirstNote() {
        val starts = mutableSetOf<Int>()
        for (mode in listOf(Mode.PITCH, Mode.MELODY)) for (level in 1..LEVELS.size) {
            val random = Random(level)
            repeat(1000) {
                val q = newQuestion(mode, level, random = random)
                val start = sectionStart(q.firstNote).also { starts += it }
                val frets = start until start + FRETS_SHOWN
                val names = OPEN_STRINGS.indices.flatMap { s -> frets.map { neckNote(s, it) } }.toSet()
                assertTrue("$mode $level from fret $start", names.containsAll(q.options))
                q.firstNote?.let { first -> assertTrue("$first from fret $start", OPEN_STRINGS.any { first - it in frets }) }
            }
        }
        assertEquals(setOf(0, 5, 10, 15), starts)
        assertEquals("nothing named on screen, so the neck gives no hint", 0, sectionStart(null))
    }
}
