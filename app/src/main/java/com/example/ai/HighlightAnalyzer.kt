package com.example.ai

import android.util.Log
import com.example.model.ContentMode
import com.example.model.HighlightSegment
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File

private const val TAG = "HighlightAnalyzer"

class HighlightAnalyzer {

    private val highlightSchema = Schema.obj(
        properties = mapOf(
            "segments" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "startMs" to Schema.integer(
                            description = "Exact start timestamp in milliseconds (integer >= 0)"
                        ),
                        "endMs" to Schema.integer(
                            description = "Exact end timestamp in milliseconds (integer > startMs)"
                        ),
                        "label" to Schema.string(
                            description = "Concise 2 to 5 word summary of this highlight"
                        ),
                        "hookScore" to Schema.integer(
                            description = "Engagement or value score from 1 to 100"
                        )
                    )
                ),
                description = "Ordered list of highest-value non-overlapping highlight segments"
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = highlightSchema
                temperature = 0.2f
            }
        )
    }

    suspend fun analyzeAudio(
        audioFile: File,
        mimeType: String,
        totalDurationMs: Long,
        mode: ContentMode,
        isArabicUi: Boolean
    ): List<HighlightSegment> {
        val audioBytes = withContext(Dispatchers.IO) {
            audioFile.readBytes()
        }

        val prompt = buildPrompt(
            totalDurationMs = totalDurationMs,
            mode = mode,
            isArabicUi = isArabicUi
        )

        return try {
            val response = withTimeout(60_000L) {
                model.generateContent(
                    content {
                        inlineData(audioBytes, mimeType)
                        text(prompt)
                    }
                )
            }

            val rawJson = response.text
                ?: throw IllegalStateException("Empty analysis response.")

            parseAndNormalizeSegments(
                jsonString = rawJson,
                totalDurationMs = totalDurationMs,
                mode = mode
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Audio highlight analysis timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Audio highlight analysis failed", e)
            throw e
        }
    }

    private fun buildPrompt(
        totalDurationMs: Long,
        mode: ContentMode,
        isArabicUi: Boolean
    ): String {
        val langHint = if (isArabicUi) {
            "Write each 'label' in concise Arabic (2-5 words)."
        } else {
            "Write each 'label' in concise English (2-5 words)."
        }

        val modeDirective = when (mode) {
            ContentMode.GAMING -> """
                MODE: GAMING HIGHLIGHTS.
                Detect the highest-energy gaming moments: excitement, shouts, laughter, intense action, clutch plays, reactions, and dramatic audio spikes.
                Skip all quiet gameplay, loading screens, pauses, and dead air.
                Return the selected highlight segments in chronological order from start to finish.
            """.trimIndent()

            ContentMode.EDUCATIONAL -> """
                MODE: EDUCATIONAL SUMMARY.
                Extract ONLY the core definitions, main explanations, key concepts, and final takeaways.
                Remove all long pauses, silences, throat-clearing, repetition, and filler phrases ("um", "uh", "يعني", etc.).
                Strictly preserve chronological order from start to finish so the explanation flows logically.
            """.trimIndent()

            ContentMode.VIRAL -> """
                MODE: VIRAL REELS / TIKTOK.
                Find the punchiest, highest-retention moments and strongest hooks in the audio.
                CRITICAL ORDERING RULE: Identify the single most attention-grabbing hook sentence (ideally 2,500 to 3,500 ms long) anywhere in the video and place that 3-second hook segment FIRST at index 0 in the returned 'segments' array!
                Follow index 0 with the remaining top high-impact moments (cut tightly, zero silences or filler).
            """.trimIndent()
        }

        return """
            You are an expert audio-driven video editor engine.
            Analyze the attached audio track (total video duration: $totalDurationMs ms).

            $modeDirective

            STRICT RULES:
            1. Remove ALL silences, dead air, and low-value filler.
            2. Automatically choose the ideal number of high-value moments (typically 2 to 8 clips depending on video length) — do NOT pad with weak clips.
            3. Every segment MUST satisfy: 0 <= startMs < endMs <= $totalDurationMs, and (endMs - startMs) >= 1000 ms.
            4. Segments MUST NOT overlap each other.
            5. $langHint
            6. Return ONLY valid JSON matching the configured schema.
        """.trimIndent()
    }

    internal fun parseAndNormalizeSegments(
        jsonString: String,
        totalDurationMs: Long,
        mode: ContentMode
    ): List<HighlightSegment> {
        val root = JSONObject(jsonString)
        val array = root.optJSONArray("segments") ?: return emptyList()
        val parsed = mutableListOf<HighlightSegment>()

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val rawStart = obj.optLong("startMs", -1L)
            val rawEnd = obj.optLong("endMs", -1L)
            val label = obj.optString("label", "").trim().ifBlank { "Highlight ${i + 1}" }
            val hookScore = obj.optInt("hookScore", 80).coerceIn(1, 100)

            val clampedStart = rawStart.coerceIn(0L, (totalDurationMs - 700L).coerceAtLeast(0L))
            val clampedEnd = rawEnd.coerceIn(clampedStart, totalDurationMs)

            if (clampedEnd - clampedStart >= 700L) {
                parsed.add(
                    HighlightSegment(
                        startMs = clampedStart,
                        endMs = clampedEnd,
                        label = label,
                        hookScore = hookScore
                    )
                )
            }
        }

        if (parsed.isEmpty()) return emptyList()

        // Deduplicate/remove overlapping intervals while preserving order (important for Viral hook-first!)
        val nonOverlapping = mutableListOf<HighlightSegment>()
        for (candidate in parsed) {
            val overlaps = nonOverlapping.any { existing ->
                candidate.startMs < existing.endMs && candidate.endMs > existing.startMs
            }
            if (!overlaps) {
                nonOverlapping.add(candidate)
            }
        }

        // Educational & Gaming should always be strictly chronological
        return if (mode == ContentMode.VIRAL) {
            nonOverlapping
        } else {
            nonOverlapping.sortedBy { it.startMs }
        }
    }
}
