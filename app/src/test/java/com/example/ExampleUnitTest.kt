package com.example

import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.model.HighlightSegment
import com.example.ui.components.formatDurationMs
import com.example.ui.components.formatFileSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `arabic and english localization include Abu Qir High Institute`() {
        val en = stringsFor(AppLanguage.ENGLISH)
        val ar = stringsFor(AppLanguage.ARABIC)
        assertTrue(en.aboutInstituteValue.contains("Abu Qir High Institute"))
        assertTrue(ar.aboutInstituteValue.contains("معهد أبو قير العالي"))
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertFalse(AppLanguage.ENGLISH.isRtl)
    }

    @Test
    fun `duration and file size formatting behave accurately`() {
        assertEquals("00:00", formatDurationMs(0L))
        assertEquals("02:15", formatDurationMs(135_000L))
        assertEquals("1:01:05", formatDurationMs(3_665_000L))
        assertEquals("2.0 MB", formatFileSize(2L * 1024L * 1024L))
    }

    @Test
    fun `highlight segment duration clamps negative ranges`() {
        val valid = HighlightSegment(startMs = 2_000L, endMs = 5_500L, label = "Hook", hookScore = 95)
        val invalid = HighlightSegment(startMs = 6_000L, endMs = 4_000L, label = "Invalid", hookScore = 10)
        assertEquals(3_500L, valid.durationMs)
        assertEquals(0L, invalid.durationMs)
    }
}
