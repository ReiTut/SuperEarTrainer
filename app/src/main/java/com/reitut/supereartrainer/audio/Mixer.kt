package com.reitut.supereartrainer.audio

import com.reitut.supereartrainer.exercises.HIGHEST_NOTE
import com.reitut.supereartrainer.exercises.Note
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow

const val SAMPLE_RATE = 32000
private const val WAV_HEADER = 44
private const val RELEASE = 0.09

enum class Instrument(val title: String, val folder: String) { PIANO("Piano", "piano"), GUITAR("Electric guitar", "guitar") }

/** Reads the 16-bit mono WAV files made by tools/samples. */
fun decodeWav(bytes: ByteArray): ShortArray {
    val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    check(buffer.getInt(24) == SAMPLE_RATE && buffer.getShort(22).toInt() == 1 && buffer.getShort(34).toInt() == 16)
    buffer.position(WAV_HEADER)
    return ShortArray(buffer.remaining() / 2).also { buffer.asShortBuffer().get(it) }
}

/** Mixes the notes of a question into one mono buffer, so their timing is exact. */
fun render(notes: List<Note>, sample: (Int) -> ShortArray): ShortArray {
    val mix = FloatArray(((notes.maxOf { it.start + it.length } + RELEASE) * SAMPLE_RATE).toInt() + 1)
    for (note in notes) {
        // The files end at C6. Only a wrong pick in Intervals is higher, and that is the C6 file played faster.
        val file = minOf(note.midi, HIGHEST_NOTE)
        val source = sample(file)
        val speed = 2.0.pow((note.midi - file) / 12.0 + note.cents / 1200.0)
        val offset = (note.start * SAMPLE_RATE).toInt()
        val hold = (note.length * SAMPLE_RATE).toInt()
        val fade = (RELEASE * SAMPLE_RATE).toInt()
        for (i in 0 until hold + fade) {
            val position = i * speed
            val k = position.toInt()
            if (k + 2 >= source.size || offset + i >= mix.size) break
            val value = if (speed == 1.0) source[k].toFloat() else cubic(source, k, (position - k).toFloat())
            val gain = if (i < hold) 1f else (0.5 + 0.5 * cos(PI * (i - hold) / fade)).toFloat()
            mix[offset + i] += value * gain
        }
    }
    val peak = mix.maxOf { abs(it) }.coerceAtLeast(1f)
    val scale = 0.85f * Short.MAX_VALUE / peak
    return ShortArray(mix.size) { (mix[it] * scale).toInt().toShort() }
}

private fun cubic(s: ShortArray, k: Int, t: Float): Float {
    val a = s[maxOf(k - 1, 0)].toFloat(); val b = s[k].toFloat(); val c = s[k + 1].toFloat(); val d = s[k + 2].toFloat()
    return b + 0.5f * t * (c - a + t * (2 * a - 5 * b + 4 * c - d + t * (3 * (b - c) + d - a)))
}
