package com.reitut.supereartrainer.data

import com.reitut.supereartrainer.audio.Instrument
import com.reitut.supereartrainer.exercises.Mode
import org.junit.Assert.*
import org.junit.Test

class StoreTest {
    @Test fun backupRoundTrip() {
        val data = AppData(theme = ThemeChoice.DARK, instrument = Instrument.GUITAR, autoUpdate = false,
            progress = mapOf(Mode.CHORDS to Progress(3, 4, 21, mapOf(1 to Tally(9, 12), 3 to Tally(4, 4)))))
        assertEquals(data, decode(encode(data)).copy(app = "", version = 0))
    }

    @Test fun rejectsFilesThatAreNotGoodBackups() {
        val good = encode(AppData(progress = mapOf(Mode.PITCH to Progress(2, 1, 1, mapOf(2 to Tally(1, 1))))))
        val bad = listOf("", "hello", "{}", "[1]", good.take(80), good.replace("\"version\": 1", "\"version\": 99"),
            good.replace("\"level\": 2", "\"level\": 42"), good.replace("\"total\": 1", "\"total\": -5"))
        for (text in bad) assertThrows(text, IllegalArgumentException::class.java) { decode(text) }
    }

}
