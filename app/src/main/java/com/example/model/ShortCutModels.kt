package com.example.model

import android.net.Uri

enum class AppLanguage(val code: String, val isRtl: Boolean) {
    ENGLISH("en", false),
    ARABIC("ar", true)
}

enum class ContentMode {
    GAMING,
    EDUCATIONAL,
    VIRAL
}

enum class AspectRatioOption(val ratioFloat: Float, val targetWidth: Int, val targetHeight: Int) {
    LANDSCAPE_16_9(16f / 9f, 1280, 720),
    PORTRAIT_9_16(9f / 16f, 720, 1280)
}

enum class FramingMode {
    SMART_CENTER_CROP,
    BLURRED_PADDING
}

data class SelectedVideoInfo(
    val uri: Uri,
    val displayName: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)

data class HighlightSegment(
    val startMs: Long,
    val endMs: Long,
    val label: String,
    val hookScore: Int
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(0L)
}

data class ExportResultInfo(
    val savedUri: Uri,
    val isPublicGallery: Boolean,
    val outputFileName: String,
    val originalDurationMs: Long,
    val cutDurationMs: Long,
    val clipCount: Int,
    val mode: ContentMode,
    val aspectRatio: AspectRatioOption,
    val framingMode: FramingMode,
    val segments: List<HighlightSegment>
)

enum class ProcessingStage {
    EXTRACTING_AUDIO,
    ANALYZING_MOMENTS,
    RENDERING_VIDEO,
    SAVING_GALLERY
}

sealed interface ProcessingUiState {
    data object Idle : ProcessingUiState
    data class Processing(
        val stage: ProcessingStage,
        val progress: Float
    ) : ProcessingUiState
    data class Success(val result: ExportResultInfo) : ProcessingUiState
    data class Error(val message: String) : ProcessingUiState
}
