package com.reitut.supereartrainer.data

import com.reitut.supereartrainer.audio.Instrument
import com.reitut.supereartrainer.exercises.Mode
import org.junit.Assert.*
import org.junit.Test

class StoreTest {
    @Test fun backupRoundTrip() {
        val data = AppData(theme = ThemeChoice.DARK, instrument = Instrument.GUITAR, noteInput = NoteInput.GUITAR, autoUpdate = false,
            progress = mapOf(Mode.CHORDS to Progress(3, 4, 21, mapOf(1 to Tally(9, 12), 3 to Tally(4, 4)))))
        assertEquals(data, decode(encode(data)).copy(app = "", version = 0))
    }

    /** Written by version 1.0.1, before the guitar neck existed. */
    @Test fun readsDataFromOlderVersions() {
        val old = """{"app":"SuperEarTrainer","version":1,"theme":"LIGHT","instrument":"GUITAR","progress":{"PITCH":{"level":4,"streak":3,"bestStreak":9,"byLevel":{"4":{"correct":7,"total":10}}}}}"""
        val data = decode(old)
        assertEquals(NoteInput.PIANO, data.noteInput)
        assertEquals(Progress(4, 3, 9, mapOf(4 to Tally(7, 10))), data.of(Mode.PITCH))
    }

    @Test fun rejectsFilesThatAreNotGoodBackups() {
        val good = encode(AppData(progress = mapOf(Mode.PITCH to Progress(2, 1, 1, mapOf(2 to Tally(1, 1))))))
        val bad = listOf("", "hello", "{}", "[1]", good.take(80), good.replace("\"version\": 1", "\"version\": 99"),
            good.replace("\"level\": 2", "\"level\": 42"), good.replace("\"total\": 1", "\"total\": -5"))
        for (text in bad) assertThrows(text, IllegalArgumentException::class.java) { decode(text) }
    }

}
