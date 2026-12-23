package com.reitut.supereartrainer.trainer

import com.reitut.supereartrainer.theory.PITCH_CLASSES
import org.junit.Assert.assertEquals
import org.junit.Test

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
        assertEquals(chart, OPEN_STRINGS.indices.map { s -> (0..FRETS).joinToString(" ") { neckNote(s, it).substringBefore('/') } })
    }

    /** A phone shows at least six frets, so any answer can be tapped without scrolling. */
    @Test fun sixNeighbouringFretsHoldEveryNote() {
        for (start in 0..FRETS - 5) {
            val seen = OPEN_STRINGS.indices.flatMap { s -> (start until start + 6).map { neckNote(s, it) } }.toSet()
            assertEquals("from fret $start", PITCH_CLASSES.toSet(), seen)
        }
    }
}
