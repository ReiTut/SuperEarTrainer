package com.reitut.supereartrainer.trainer

import androidx.compose.ui.unit.dp
import com.reitut.supereartrainer.Session
import com.reitut.supereartrainer.exercises.LEVELS
import com.reitut.supereartrainer.exercises.Mode
import com.reitut.supereartrainer.exercises.newQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertEquals(chart, OPEN_STRINGS.indices.map { s -> (0..12).joinToString(" ") { neckNote(s, it).substringBefore('/').dropLast(1) } })
        assertEquals("E4 B3 G3 D3 A2 E2", OPEN_STRINGS.indices.joinToString(" ") { neckNote(it, 0) })
        assertEquals("E5 B4 G4 D4 A3 E3", OPEN_STRINGS.indices.joinToString(" ") { neckNote(it, 12) })
    }

    @Test fun theRightNameInAnotherOctaveIsWrong() {
        val random = Random(1)
        val session = generateSequence { newQuestion(Mode.PITCH, 5, random = random) }.first { it.answer[0].replace('3', '4') in it.options && it.answer[0].last() == '3' }
            .let { Session(Mode.PITCH, it, picked = listOf(it.answer[0].replace('3', '4')), checked = true) }
        assertFalse(session.correct)
        assertEquals(Mark.WRONG, session.mark(session.picked[0]))
        assertEquals(Mark.RIGHT, session.mark(session.question.answer[0]))
        assertTrue(session.copy(picked = session.question.answer).correct)
    }

    /** Nothing scrolls, so every choice must be on the frets shown, and the piano must need three rows at most. */
    @Test fun everyChoiceFitsOnTheScreen() {
        val starts = mutableSetOf<Int>()
        for (mode in listOf(Mode.PITCH, Mode.MELODY)) for (level in 1..LEVELS.size) {
            val random = Random(level)
            repeat(1000) {
                val q = newQuestion(mode, level, random = random)
                val used = usedFrets(q.options).also { starts += it.first }
                val shown = shownFrets(used)
                assertEquals(13, shown.count())
                assertTrue("$used on $shown", shown.first <= used.first && used.last <= shown.last)
                val names = OPEN_STRINGS.indices.flatMap { s -> used.map { neckNote(s, it) } }
                assertTrue("$mode $level on frets $used", names.containsAll(q.options + q.answer + listOfNotNull(q.given)))
                assertTrue("$mode $level ${q.options}", q.options.map { it.last() }.toSet().size <= 3)
            }
        }
        assertEquals(setOf(0, 5, 8, 10, 15), starts)
    }

    @Test fun theUsedFretsStayWideEnoughToTap() {
        fun widths(width: Int, used: IntRange) = fretEdges(0..12, used, width.dp).zipWithNext { a, b -> (b - a) * width }
        for (used in listOf(0..4, 5..9, 8..12)) {
            val phone = widths(371, used)
            assertEquals(371f, phone.sum(), 0.1f)
            phone.forEachIndexed { fret, width -> if (fret in used) assertTrue("$width", width >= 48) else assertTrue("$width", width in 12f..20f) }
            widths(1200, used).forEach { assertEquals(1200 / 13f, it, 0.1f) }
        }
    }
}
