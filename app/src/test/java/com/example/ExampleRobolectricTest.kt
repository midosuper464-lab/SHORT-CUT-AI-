package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ai.HighlightAnalyzer
import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.model.ContentMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches ShortCut AI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ShortCut AI", appName)
    }

    @Test
    fun `arabic and english localization include Abu Qir High Institute`() {
        val en = stringsFor(AppLanguage.ENGLISH)
        val ar = stringsFor(AppLanguage.ARABIC)
        assertTrue(en.aboutInstituteValue.contains("Abu Qir High Institute"))
        assertTrue(ar.aboutInstituteValue.contains("معهد أبو قير العالي"))
        assertTrue(AppLanguage.ARABIC.isRtl)
    }

    @Test
    fun `viral mode preserves hook-first order while educational sorts chronologically`() {
        val analyzer = HighlightAnalyzer()
        val sampleJson = """
            {
              "segments": [
                {"startMs": 14000, "endMs": 17000, "label": "Big Hook", "hookScore": 98},
                {"startMs": 2000, "endMs": 6000, "label": "Intro Concept", "hookScore": 85},
                {"startMs": 9000, "endMs": 12000, "label": "Key Explanation", "hookScore": 80}
              ]
            }
        """.trimIndent()

        val viralResult = analyzer.parseAndNormalizeSegments(sampleJson, 20_000L, ContentMode.VIRAL)
        assertEquals(3, viralResult.size)
        assertEquals(14_000L, viralResult.first().startMs)

        val eduResult = analyzer.parseAndNormalizeSegments(sampleJson, 20_000L, ContentMode.EDUCATIONAL)
        assertEquals(3, eduResult.size)
        assertEquals(2_000L, eduResult[0].startMs)
        assertEquals(9_000L, eduResult[1].startMs)
        assertEquals(14_000L, eduResult[2].startMs)
    }
}
