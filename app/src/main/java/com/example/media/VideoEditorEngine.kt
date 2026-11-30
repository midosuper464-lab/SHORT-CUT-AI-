package com.example.media

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.annotation.OptIn
import androidx.core.content.FileProvider
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.example.model.AspectRatioOption
import com.example.model.FramingMode
import com.example.model.HighlightSegment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class SavedGalleryFile(
    val uri: Uri,
    val fileName: String,
    val isPublicGallery: Boolean
)

object VideoEditorEngine {

    @OptIn(UnstableApi::class)
    suspend fun cutMergeAndFormat(
        context: Context,
        sourceUri: Uri,
        segments: List<HighlightSegment>,
        aspectRatio: AspectRatioOption,
        framingMode: FramingMode,
        onProgress: (Float) -> Unit
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        exportDir.listFiles()?.forEach { it.delete() }
        val tempOutputFile = File(exportDir, "shortcut_cut_${System.currentTimeMillis()}.mp4")

        val videoEffects: List<Effect> = when (framingMode) {
            FramingMode.SMART_CENTER_CROP -> listOf(
                Presentation.createForWidthAndHeight(
                    aspectRatio.targetWidth,
                    aspectRatio.targetHeight,
                    Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
                )
            )

            FramingMode.BLURRED_PADDING -> listOf(
                BlurredBackdropGlEffect(
                    targetWidth = aspectRatio.targetWidth,
                    targetHeight = aspectRatio.targetHeight
                )
            )
        }

        val itemEffects = Effects(emptyList(), videoEffects)

        val editedClips = segments.map { segment ->
            val mediaItem = MediaItem.Builder()
                .setUri(sourceUri)
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(segment.startMs)
                        .setEndPositionMs(segment.endMs)
                        .build()
                )
                .build()

            EditedMediaItem.Builder(mediaItem)
                .setEffects(itemEffects)
                .build()
        }

        val sequence = EditedMediaItemSequence.withAudioAndVideoFrom(editedClips)
        val composition = Composition.Builder(sequence).build()

        suspendCancellableCoroutine { continuation ->
            val mainHandler = Handler(Looper.getMainLooper())
            mainHandler.post {
                try {
                    var isFinished = false
                    val progressHolder = ProgressHolder()
                    var transformerRef: Transformer? = null

                    val progressRunnable = object : Runnable {
                        override fun run() {
                            if (isFinished || !continuation.isActive) return
                            val transformer = transformerRef ?: return
                            val state = transformer.getProgress(progressHolder)
                            if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                                onProgress((progressHolder.progress / 100f).coerceIn(0f, 0.99f))
                            }
                            mainHandler.postDelayed(this, 120L)
                        }
                    }

                    val listener = object : Transformer.Listener {
                        override fun onCompleted(
                            composition: Composition,
                            exportResult: ExportResult
                        ) {
                            isFinished = true
                            mainHandler.removeCallbacks(progressRunnable)
                            onProgress(1f)
                            if (continuation.isActive) {
                                continuation.resume(Unit)
                            }
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            isFinished = true
                            mainHandler.removeCallbacks(progressRunnable)
                            if (continuation.isActive) {
                                continuation.resumeWithException(exportException)
                            }
                        }
                    }

                    val transformer = Transformer.Builder(context)
                        .setVideoMimeType(MimeTypes.VIDEO_H264)
                        .setAudioMimeType(MimeTypes.AUDIO_AAC)
                        .addListener(listener)
                        .build()
                    transformerRef = transformer

                    continuation.invokeOnCancellation {
                        isFinished = true
                        mainHandler.post {
                            mainHandler.removeCallbacks(progressRunnable)
                            transformer.cancel()
                        }
                    }

                    transformer.start(composition, tempOutputFile.absolutePath)
                    mainHandler.postDelayed(progressRunnable, 120L)
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        }

        return tempOutputFile
    }

    suspend fun saveToGallery(context: Context, sourceFile: File): SavedGalleryFile =
        withContext(Dispatchers.IO) {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "ShortCutAI_$timestamp.mp4"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(
                        MediaStore.Video.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_MOVIES}/ShortCut AI"
                    )
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val collection =
                    MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val insertedUri = resolver.insert(collection, values)
                    ?: throw IllegalStateException("Failed to create MediaStore gallery entry.")

                try {
                    resolver.openOutputStream(insertedUri)?.use { outputStream ->
                        sourceFile.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    } ?: throw IllegalStateException("Could not open gallery output stream.")

                    val completeValues = ContentValues().apply {
                        put(MediaStore.Video.Media.IS_PENDING, 0)
                    }
                    resolver.update(insertedUri, completeValues, null, null)

                    SavedGalleryFile(
                        uri = insertedUri,
                        fileName = fileName,
                        isPublicGallery = true
                    )
                } catch (e: Exception) {
                    runCatching { resolver.delete(insertedUri, null, null) }
                    throw e
                }
            } else {
                // Scoped app movies directory on Android 7-9 without requesting broad storage permissions
                val appMoviesDir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_MOVIES),
                    "ShortCut AI"
                ).apply { mkdirs() }
                val destFile = File(appMoviesDir, fileName)
                sourceFile.copyTo(destFile, overwrite = true)

                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(destFile.absolutePath),
                    arrayOf("video/mp4"),
                    null
                )

                val fileUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    destFile
                )
                SavedGalleryFile(
                    uri = fileUri,
                    fileName = fileName,
                    isPublicGallery = false
                )
            }
        }
}
