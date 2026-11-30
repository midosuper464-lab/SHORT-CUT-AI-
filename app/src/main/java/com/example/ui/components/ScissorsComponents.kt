package com.example.ui.components

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.i18n.AppStrings
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanBright
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextPrimary
import java.util.Locale

@Composable
fun NeonScissorsIcon(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    animatedSnip: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "scissors_snip")
    val snipAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (animatedSnip) 14f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "snip_angle"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.11f
        val pivot = Offset(w * 0.50f, h * 0.50f)

        val bladeBrush = Brush.linearGradient(
            colors = listOf(NeonPurpleBright, ElectricCyanBright),
            start = Offset.Zero,
            end = Offset(w, h)
        )
        val handleBrush = Brush.linearGradient(
            colors = listOf(NeonPurple, ElectricCyan),
            start = Offset(0f, h),
            end = Offset(w, 0f)
        )

        // Upper blade + bottom-left handle
        rotate(degrees = -snipAngle, pivot = pivot) {
            drawLine(
                brush = bladeBrush,
                start = Offset(w * 0.25f, h * 0.72f),
                end = Offset(w * 0.86f, h * 0.18f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawCircle(
                brush = handleBrush,
                radius = w * 0.14f,
                center = Offset(w * 0.22f, h * 0.76f),
                style = Stroke(width = strokeWidth * 0.9f)
            )
        }

        // Lower blade + top-left handle
        rotate(degrees = snipAngle, pivot = pivot) {
            drawLine(
                brush = bladeBrush,
                start = Offset(w * 0.25f, h * 0.28f),
                end = Offset(w * 0.86f, h * 0.82f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawCircle(
                brush = handleBrush,
                radius = w * 0.14f,
                center = Offset(w * 0.22f, h * 0.24f),
                style = Stroke(width = strokeWidth * 0.9f)
            )
        }

        // Glowing center pivot screw
        drawCircle(
            color = ElectricCyanBright,
            radius = w * 0.065f,
            center = pivot
        )
    }
}

@Composable
fun ShortCutTopBar(
    strings: AppStrings,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onAboutClick: () -> Unit
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.92f),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("back_button")
                            .clip(CircleShape)
                            .background(ObsidianCard)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.backContentDesc,
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        NeonPurple.copy(alpha = 0.22f),
                                        ElectricCyan.copy(alpha = 0.20f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(NeonPurple.copy(alpha = 0.6f), ElectricCyan.copy(alpha = 0.6f))
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        NeonScissorsIcon(size = 22.dp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Text(
                    text = if (showBackButton) strings.aboutScreenTitle else strings.appTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Language switcher pill (عربي / EN)
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("language_toggle_button")
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianCard)
                        .border(1.dp, OutlineSubtle, RoundedCornerShape(50))
                        .clickable(onClick = onToggleLanguage)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = ElectricCyanBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.langToggleLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }

                if (!showBackButton) {
                    IconButton(
                        onClick = onAboutClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("about_button")
                            .clip(CircleShape)
                            .background(ObsidianCard)
                            .border(1.dp, OutlineSubtle, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = strings.aboutContentDesc,
                            tint = NeonPurpleBright
                        )
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerPreview(
    videoUri: Uri,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = false,
    loop: Boolean = false
) {
    val context = LocalContext.current
    val exoPlayer = remember(videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUri))
            repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            playWhenReady = autoPlay
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = true
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
            }
        },
        update = { playerView ->
            if (playerView.player !== exoPlayer) {
                playerView.player = exoPlayer
            }
        },
        modifier = modifier
    )
}

fun formatDurationMs(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "—"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f MB", mb)
    } else {
        val kb = bytes / 1024.0
        String.format(Locale.US, "%.0f KB", kb)
    }
}
