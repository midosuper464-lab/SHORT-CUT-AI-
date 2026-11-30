package com.example.media

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.example.model.SelectedVideoInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "AudioExtractor"
private const val MAX_INLINE_AUDIO_BYTES = 18 * 1024 * 1024 // Stay safely below 20MB inline limit

class NoAudioTrackException : Exception("No audio track found in video")

data class ExtractedAudio(
    val file: File,
    val mimeType: String,
    val durationMs: Long
)

object AudioExtractor {

    suspend fun inspectVideo(context: Context, uri: Uri): SelectedVideoInfo =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val durationMs = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION
                )?.toLongOrNull() ?: 0L
                val rawWidth = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
                )?.toIntOrNull() ?: 1280
                val rawHeight = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
                )?.toIntOrNull() ?: 720
                val rotation = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION
                )?.toIntOrNull() ?: 0

                val (width, height) = if (rotation == 90 || rotation == 270) {
                    rawHeight to rawWidth
                } else {
                    rawWidth to rawHeight
                }

                var displayName = "video.mp4"
                var sizeBytes = 0L
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) {
                            displayName = cursor.getString(nameIdx) ?: displayName
                        }
                        if (sizeIdx >= 0) {
                            sizeBytes = cursor.getLong(sizeIdx)
                        }
                    }
                }

                SelectedVideoInfo(
                    uri = uri,
                    displayName = displayName,
                    durationMs = durationMs,
                    width = width,
                    height = height,
                    sizeBytes = sizeBytes
                )
            } finally {
                runCatching { retriever.release() }
            }
        }

    suspend fun extractAudioForAi(
        context: Context,
        videoUri: Uri,
        totalDurationMs: Long
    ): ExtractedAudio = withContext(Dispatchers.IO) {
        val cacheDir = File(context.cacheDir, "audio_extract").apply { mkdirs() }
        cacheDir.listFiles()?.forEach { it.delete() }

        val outFile = File(cacheDir, "audio_${System.currentTimeMillis()}.m4a")

        val fastSuccess = tryFastAacRemux(context, videoUri, outFile)
        if (fastSuccess && outFile.exists() && outFile.length() in 1..MAX_INLINE_AUDIO_BYTES) {
            return@withContext ExtractedAudio(
                file = outFile,
                mimeType = "audio/mp4",
                durationMs = totalDurationMs
            )
        }

        // Fallback or oversized file: transcode audio-only to compact AAC using Media3 Transformer.
        // If the video is ultra-long (>30 min), trim the analyzed audio window proportionally so it fits <18MB.
        outFile.delete()
        val maxAnalyzeDurationMs = if (totalDurationMs > 30 * 60_000L) {
            30 * 60_000L
        } else {
            totalDurationMs
        }
        transcodeAudioOnly(
            context = context,
            videoUri = videoUri,
            outputFile = outFile,
            maxDurationMs = maxAnalyzeDurationMs
        )

        if (!outFile.exists() || outFile.length() == 0L) {
            throw NoAudioTrackException()
        }

        ExtractedAudio(
            file = outFile,
            mimeType = "audio/mp4",
            durationMs = totalDurationMs
        )
    }

    private fun tryFastAacRemux(context: Context, videoUri: Uri, outFile: File): Boolean {
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        return try {
            extractor.setDataSource(context, videoUri, null)
            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    audioFormat = format
                    break
                }
            }
            if (audioTrackIndex == -1 || audioFormat == null) {
                throw NoAudioTrackException()
            }

            val mime = audioFormat.getString(MediaFormat.KEY_MIME)
            if (mime != MediaFormat.MIMETYPE_AUDIO_AAC) {
                Log.d(TAG, "Audio mime is $mime (not AAC); using Media3 audio transcode fallback.")
                return false
            }

            extractor.selectTrack(audioTrackIndex)
            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val muxerTrack = muxer.addTrack(audioFormat)
            muxer.start()

            val bufferSize = if (audioFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE).coerceAtLeast(64 * 1024)
            } else {
                256 * 1024
            }
            val buffer = ByteBuffer.allocate(bufferSize)
            val bufferInfo = android.media.MediaCodec.BufferInfo()

            while (true) {
                bufferInfo.offset = 0
                bufferInfo.size = extractor.readSampleData(buffer, 0)
                if (bufferInfo.size < 0) {
                    break
                }
                bufferInfo.presentationTimeUs = extractor.sampleTime
                val sampleFlags = extractor.sampleFlags
                bufferInfo.flags = if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                    android.media.MediaCodec.BUFFER_FLAG_KEY_FRAME
                } else {
                    0
                }
                muxer.writeSampleData(muxerTrack, buffer, bufferInfo)
                extractor.advance()

                if (outFile.length() > MAX_INLINE_AUDIO_BYTES) {
                    Log.w(TAG, "Fast AAC remux exceeded 18MB; switching to compressed transcode.")
                    return false
                }
            }
            true
        } catch (e: NoAudioTrackException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Fast AAC remux failed, falling back to Media3 Transformer", e)
            false
        } finally {
            runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
            runCatching { extractor.release() }
        }
    }

    private suspend fun transcodeAudioOnly(
        context: Context,
        videoUri: Uri,
        outputFile: File,
        maxDurationMs: Long
    ) {
        suspendCancellableCoroutine { continuation ->
            val mainHandler = Handler(Looper.getMainLooper())
            mainHandler.post {
                try {
                    val mediaItemBuilder = MediaItem.Builder().setUri(videoUri)
                    if (maxDurationMs > 0L) {
                        mediaItemBuilder.setClippingConfiguration(
                            MediaItem.ClippingConfiguration.Builder()
                                .setStartPositionMs(0L)
                                .setEndPositionMs(maxDurationMs)
                                .build()
                        )
                    }
                    val editedItem = EditedMediaItem.Builder(mediaItemBuilder.build())
                        .setRemoveVideo(true)
                        .build()

                    val transformer = Transformer.Builder(context)
                        .setAudioMimeType(MimeTypes.AUDIO_AAC)
                        .addListener(object : Transformer.Listener {
                            override fun onCompleted(
                                composition: Composition,
                                exportResult: ExportResult
                            ) {
                                if (continuation.isActive) {
                                    continuation.resume(Unit)
                                }
                            }

                            override fun onError(
                                composition: Composition,
                                exportResult: ExportResult,
                                exportException: ExportException
                            ) {
                                if (continuation.isActive) {
                                    continuation.resumeWithException(exportException)
                                }
                            }
                        })
                        .build()

                    continuation.invokeOnCancellation {
                        mainHandler.post { transformer.cancel() }
                    }
                    transformer.start(editedItem, outputFile.absolutePath)
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        }
    }
}
