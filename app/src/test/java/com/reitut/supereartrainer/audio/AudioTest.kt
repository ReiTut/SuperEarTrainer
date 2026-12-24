package com.reitut.supereartrainer.audio

import com.reitut.supereartrainer.exercises.HIGHEST_NOTE
import com.reitut.supereartrainer.exercises.LOWEST_NOTE
import com.reitut.supereartrainer.exercises.Note
import com.reitut.supereartrainer.exercises.pitch
import com.reitut.supereartrainer.theory.noteName
import java.io.File
import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.pow
import org.junit.Assert.*
import org.junit.Test

/** Listens to the real sound files with a pitch detector and compares them with equal temperament, A4 = 440 Hz. */
class AudioTest {
    private fun wav(i: Instrument, midi: Int) = decodeWav(File("src/main/assets/${i.folder}/$midi.wav").readBytes())
    private fun hz(midi: Int) = 440 * 2.0.pow((midi - 69) / 12.0)

    /** Normalised autocorrelation over the whole playable range, so octave errors are caught too. */
    private fun detect(pcm: ShortArray, start: Int, window: Int = 2400): Double {
        val maxLag = (SAMPLE_RATE / hz(LOWEST_NOTE - 3)).toInt()
        val minLag = (SAMPLE_RATE / hz(HIGHEST_NOTE + 12)).toInt()
        val score = DoubleArray(maxLag + 2) { lag ->
            var cross = 0.0; var a = 0.0; var b = 0.0
            for (i in start until start + window) {
                val x = pcm[i].toDouble(); val y = pcm[i + lag].toDouble()
                cross += x * y; a += x * x; b += y * y
            }
            2 * cross / (a + b)
        }
        val top = (minLag..maxLag).maxOf { score[it] }
        val lag = (minLag..maxLag).first { score[it] > 0.93 * top && score[it] >= score[it - 1] && score[it] >= score[it + 1] }
        val (l, c, r) = listOf(score[lag - 1], score[lag], score[lag + 1])
        return SAMPLE_RATE / (lag + (l - r) / (2 * (l - 2 * c + r)))
    }

    private fun centsOff(pcm: ShortArray, midi: Int, from: Double, to: Double): Double =
        generateSequence(from) { it + 0.09 }.takeWhile { it <= to }
            .map { 1200 * log2(detect(pcm, (it * SAMPLE_RATE).toInt()) / hz(midi)) }.sorted().toList().let { it[it.size / 2] }

    private fun checkNotes(instrument: Instrument) {
        for (midi in LOWEST_NOTE..HIGHEST_NOTE) {
            val off = centsOff(wav(instrument, midi), midi, 0.1, 1.3)
            assertTrue("$instrument ${noteName(midi)} is $off cents off", abs(off) < 4)
        }
    }

    @Test fun pianoIsInTune() = checkNotes(Instrument.PIANO)
    @Test fun guitarIsInTune() = checkNotes(Instrument.GUITAR)

    @Test fun mixedMelodyPlaysTheRightNotesAtTheRightTime() {
        for (instrument in Instrument.entries) {
            val tune = listOf(60, 64, 67, 72, 55, 48)
            val pcm = render(tune.mapIndexed { i, m -> Note(m, i * 0.5, 0.5) }) { wav(instrument, it) }
            tune.forEachIndexed { i, m -> assertTrue("$instrument note $i", abs(centsOff(pcm, m, i * 0.5 + 0.15, i * 0.5 + 0.35)) < 6) }
        }
    }

    @Test fun chordContainsExactlyItsNotes() {
        val pcm = render(listOf(60, 63, 67).map { Note(it, 0.0, 2.0) }) { wav(Instrument.PIANO, it) }
        fun energy(midi: Int): Double {
            var re = 0.0; var im = 0.0; val n = 32000
            for (i in 0 until n) {
                val w = 0.5 - 0.5 * kotlin.math.cos(2 * Math.PI * i / n); val t = 2 * Math.PI * hz(midi) * i / SAMPLE_RATE
                re += pcm[i + 1600] * w * kotlin.math.cos(t); im += pcm[i + 1600] * w * kotlin.math.sin(t)
            }
            return re * re + im * im
        }
        val loudest = (55..71).sortedByDescending(::energy).take(3).toSet()
        assertEquals(setOf(60, 63, 67), loudest)
    }

    @Test fun notesAboveTheLastFileAreInTune() {
        for (instrument in Instrument.entries) for (midi in HIGHEST_NOTE + 1..HIGHEST_NOTE + 9) {
            val off = centsOff(render(listOf(Note(midi, 0.0, 1.8))) { wav(instrument, it) }, midi, 0.1, 1.2)
            assertTrue("$instrument ${noteName(midi)} is $off cents off", abs(off) < 6)
        }
    }

    @Test fun detuningIsExact() {
        for (cents in listOf(-50, -6, 6, 10, 50)) {
            val note = Note(64, 0.0, 1.5); val sample = { m: Int -> wav(Instrument.GUITAR, m) }
            val base = centsOff(render(listOf(note), sample), 64, 0.2, 1.2)
            val bent = centsOff(render(listOf(note.copy(cents = cents)), sample), 64, 0.2, 1.2)
            assertEquals(cents.toDouble(), bent - base, 1.5)
        }
    }
}
