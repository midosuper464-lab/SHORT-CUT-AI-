package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.HighlightAnalyzer
import com.example.data.LanguagePreferences
import com.example.i18n.stringsFor
import com.example.media.AudioExtractor
import com.example.media.NoAudioTrackException
import com.example.media.VideoEditorEngine
import com.example.model.AppLanguage
import com.example.model.AspectRatioOption
import com.example.model.ContentMode
import com.example.model.ExportResultInfo
import com.example.model.FramingMode
import com.example.model.ProcessingStage
import com.example.model.ProcessingUiState
import com.example.model.SelectedVideoInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "ShortCutViewModel"

class ShortCutViewModel(application: Application) : AndroidViewModel(application) {

    private val languagePreferences = LanguagePreferences(application)
    private val highlightAnalyzer = HighlightAnalyzer()

    val language: StateFlow<AppLanguage> = languagePreferences.languageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppLanguage.ENGLISH
    )

    private val _selectedVideo = MutableStateFlow<SelectedVideoInfo?>(null)
    val selectedVideo: StateFlow<SelectedVideoInfo?> = _selectedVideo.asStateFlow()

    private val _selectedMode = MutableStateFlow(ContentMode.VIRAL)
    val selectedMode: StateFlow<ContentMode> = _selectedMode.asStateFlow()

    private val _selectedAspectRatio = MutableStateFlow(AspectRatioOption.PORTRAIT_9_16)
    val selectedAspectRatio: StateFlow<AspectRatioOption> = _selectedAspectRatio.asStateFlow()

    private val _selectedFraming = MutableStateFlow(FramingMode.SMART_CENTER_CROP)
    val selectedFraming: StateFlow<FramingMode> = _selectedFraming.asStateFlow()

    private val _processingState = MutableStateFlow<ProcessingUiState>(ProcessingUiState.Idle)
    val processingState: StateFlow<ProcessingUiState> = _processingState.asStateFlow()

    private var activeJob: Job? = null

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.ARABIC) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.ARABIC
        }
        viewModelScope.launch {
            languagePreferences.setLanguage(next)
        }
    }

    fun selectMode(mode: ContentMode) {
        _selectedMode.value = mode
        // Helpful default aspect ratio matching the creator intent (user can always override)
        when (mode) {
            ContentMode.VIRAL -> _selectedAspectRatio.value = AspectRatioOption.PORTRAIT_9_16
            ContentMode.GAMING, ContentMode.EDUCATIONAL ->
                _selectedAspectRatio.value = AspectRatioOption.LANDSCAPE_16_9
        }
    }

    fun selectAspectRatio(aspectRatio: AspectRatioOption) {
        _selectedAspectRatio.value = aspectRatio
    }

    fun selectFraming(framingMode: FramingMode) {
        _selectedFraming.value = framingMode
    }

    fun onVideoPicked(uri: Uri) {
        val context = getApplication<Application>()
        viewModelScope.launch {
            try {
                val info = AudioExtractor.inspectVideo(context, uri)
                _selectedVideo.value = info
                if (_processingState.value is ProcessingUiState.Error) {
                    _processingState.value = ProcessingUiState.Idle
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to inspect picked video", e)
                val strings = stringsFor(language.value)
                _processingState.value = ProcessingUiState.Error(strings.errorVideoRead)
            }
        }
    }

    fun startAutoCut() {
        val video = _selectedVideo.value ?: return
        if (_processingState.value is ProcessingUiState.Processing) return

        val context = getApplication<Application>()
        val mode = _selectedMode.value
        val aspectRatio = _selectedAspectRatio.value
        val framing = _selectedFraming.value
        val currentLang = language.value
        val strings = stringsFor(currentLang)

        activeJob = viewModelScope.launch {
            var extractedAudioFile: java.io.File? = null
            var tempCutFile: java.io.File? = null
            try {
                // Stage 1: Extract audio locally
                _processingState.value = ProcessingUiState.Processing(
                    stage = ProcessingStage.EXTRACTING_AUDIO,
                    progress = 0.08f
                )
                val extracted = AudioExtractor.extractAudioForAi(
                    context = context,
                    videoUri = video.uri,
                    totalDurationMs = video.durationMs
                )
                extractedAudioFile = extracted.file

                // Stage 2: Background AI highlight & silence analysis
                _processingState.value = ProcessingUiState.Processing(
                    stage = ProcessingStage.ANALYZING_MOMENTS,
                    progress = 0.25f
                )
                val segments = highlightAnalyzer.analyzeAudio(
                    audioFile = extracted.file,
                    mimeType = extracted.mimeType,
                    totalDurationMs = video.durationMs,
                    mode = mode,
                    isArabicUi = currentLang == AppLanguage.ARABIC
                )

                if (segments.isEmpty()) {
                    _processingState.value = ProcessingUiState.Error(strings.errorNoMomentsFound)
                    return@launch
                }

                // Stage 3: Rapid on-device Media3 cutting, merging & formatting
                _processingState.value = ProcessingUiState.Processing(
                    stage = ProcessingStage.RENDERING_VIDEO,
                    progress = 0.42f
                )
                tempCutFile = VideoEditorEngine.cutMergeAndFormat(
                    context = context,
                    sourceUri = video.uri,
                    segments = segments,
                    aspectRatio = aspectRatio,
                    framingMode = framing,
                    onProgress = { renderFraction ->
                        // Map Media3 0..1 into overall 0.42..0.92 progress bar
                        val mapped = 0.42f + (renderFraction * 0.50f)
                        _processingState.value = ProcessingUiState.Processing(
                            stage = ProcessingStage.RENDERING_VIDEO,
                            progress = mapped
                        )
                    }
                )

                // Stage 4: Save directly to phone gallery
                _processingState.value = ProcessingUiState.Processing(
                    stage = ProcessingStage.SAVING_GALLERY,
                    progress = 0.95f
                )
                val savedFile = VideoEditorEngine.saveToGallery(context, tempCutFile)

                val cutDurationMs = segments.sumOf { it.durationMs }
                _processingState.value = ProcessingUiState.Success(
                    ExportResultInfo(
                        savedUri = savedFile.uri,
                        isPublicGallery = savedFile.isPublicGallery,
                        outputFileName = savedFile.fileName,
                        originalDurationMs = video.durationMs,
                        cutDurationMs = cutDurationMs,
                        clipCount = segments.size,
                        mode = mode,
                        aspectRatio = aspectRatio,
                        framingMode = framing,
                        segments = segments
                    )
                )
            } catch (e: NoAudioTrackException) {
                Log.w(TAG, "Video has no audio track", e)
                _processingState.value = ProcessingUiState.Error(strings.errorNoAudioTrack)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Auto-cut analysis timed out", e)
                _processingState.value = ProcessingUiState.Error(strings.errorTimeout)
            } catch (e: CancellationException) {
                Log.d(TAG, "Auto-cut cancelled by user")
                _processingState.value = ProcessingUiState.Idle
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Auto-cut pipeline failed", e)
                _processingState.value = ProcessingUiState.Error(
                    e.localizedMessage?.takeIf { it.isNotBlank() } ?: strings.errorVideoRead
                )
            } finally {
                runCatching { extractedAudioFile?.delete() }
                runCatching { tempCutFile?.delete() }
            }
        }
    }

    fun cancelProcessing() {
        activeJob?.cancel()
        activeJob = null
        _processingState.value = ProcessingUiState.Idle
    }

    fun resetToEditor() {
        _processingState.value = ProcessingUiState.Idle
    }

    fun dismissError() {
        _processingState.value = ProcessingUiState.Idle
    }
}
