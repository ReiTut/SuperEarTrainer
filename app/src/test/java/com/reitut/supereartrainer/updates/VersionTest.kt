package com.reitut.supereartrainer.updates

import org.junit.Assert.*
import org.junit.Test

class VersionTest {
    @Test fun comparesVersions() {
        assertTrue(isNewer("v1.0.1", "1.0.0")); assertTrue(isNewer("v1.10.0", "1.9.9")); assertTrue(isNewer("2.0", "1.9.9"))
        assertFalse(isNewer("v1.0.0", "1.0.0")); assertFalse(isNewer("v0.9.0", "1.0.0")); assertFalse(isNewer("nightly", "1.0.0"))
    }
}
