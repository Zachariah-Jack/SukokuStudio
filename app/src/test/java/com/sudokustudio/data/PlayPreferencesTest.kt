package com.sudokustudio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PlayPreferencesTest {
    @Test
    fun preferencesCodecRoundTripsUserChoices() {
        val preferences = PlayPreferences(
            showMistakes = false,
            highlightSameNumbers = false,
            pauseOnBackground = true,
        )

        val restored = PlayPreferencesCodec.decode(PlayPreferencesCodec.encode(preferences))

        assertNotNull(restored)
        assertEquals(preferences, restored)
    }

    @Test
    fun preferencesCodecRejectsUnknownVersions() {
        assertNull(PlayPreferencesCodec.decode("unknown|true|true|true"))
    }
}
