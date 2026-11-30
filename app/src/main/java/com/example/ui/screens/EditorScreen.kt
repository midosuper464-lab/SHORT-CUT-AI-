package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.AspectRatioOption
import com.example.model.ContentMode
import com.example.model.FramingMode
import com.example.model.SelectedVideoInfo
import com.example.ui.components.NeonScissorsIcon
import com.example.ui.components.ShortCutTopBar
import com.example.ui.components.VideoPlayerPreview
import com.example.ui.components.formatDurationMs
import com.example.ui.components.formatFileSize
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanBright
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EditorScreen(
    strings: AppStrings,
    selectedVideo: SelectedVideoInfo?,
    selectedMode: ContentMode,
    selectedAspectRatio: AspectRatioOption,
    selectedFraming: FramingMode,
    errorMessage: String?,
    onVideoPicked: (Uri) -> Unit,
    onSelectMode: (ContentMode) -> Unit,
    onSelectAspectRatio: (AspectRatioOption) -> Unit,
    onSelectFraming: (FramingMode) -> Unit,
    onStartAutoCut: () -> Unit,
    onDismissError: () -> Unit,
    onToggleLanguage: () -> Unit,
    onAboutClick: () -> Unit
) {
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onVideoPicked(uri)
        }
    }

    val openGalleryPicker = {
        videoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
        )
    }

    Scaffold(
        containerColor = ObsidianVoid,
        topBar = {
            ShortCutTopBar(
                strings = strings,
                onToggleLanguage = onToggleLanguage,
                onAboutClick = onAboutClick
            )
        },
        bottomBar = {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.96f),
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val isEnabled = selectedVideo != null
                    Box(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                    ) {
                        Button(
                            onClick = onStartAutoCut,
                            enabled = isEnabled,
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = ObsidianCard
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("auto_cut_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = if (isEnabled) {
                                            Brush.linearGradient(
                                                colors = listOf(NeonPurple, ElectricCyan)
                                            )
                                        } else {
                                            Brush.linearGradient(
                                                colors = listOf(ObsidianCard, ObsidianCardElevated)
                                            )
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    NeonScissorsIcon(size = 20.dp)
                                    Text(
                                        text = strings.autoCutCta,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isEnabled) Color.White else TextMuted
                                    )
                                }
                            }
                        }
                    }

                    if (!isEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.selectVideoFirstHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Inline Error Banner if any
                if (!errorMessage.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ErrorRose.copy(alpha = 0.14f))
                            .border(1.dp, ErrorRose.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ErrorRose,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.errorTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        TextButton(onClick = onDismissError) {
                            Text(strings.dismissButton, color = ErrorRose)
                        }
                    }
                }

                // STEP 1: Video Upload
                SectionLabel(text = strings.stepPickVideo)
                if (selectedVideo == null) {
                    EmptyVideoUploadCard(
                        strings = strings,
                        onPickVideo = openGalleryPicker
                    )
                } else {
                    SelectedVideoCard(
                        strings = strings,
                        video = selectedVideo,
                        onChangeVideo = openGalleryPicker
                    )
                }

                // STEP 2: 3 Big Visual Content Mode Cards
                SectionLabel(text = strings.stepChooseMode)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ContentModeVisualCard(
                        title = strings.gamingTitle,
                        subtitle = strings.gamingSubtitle,
                        tag = strings.gamingTag,
                        icon = Icons.Rounded.SportsEsports,
                        imageRes = R.drawable.img_mode_gaming_1796058854583,
                        accent = NeonPurpleBright,
                        isSelected = selectedMode == ContentMode.GAMING,
                        testTag = "mode_card_gaming",
                        onClick = { onSelectMode(ContentMode.GAMING) }
                    )

                    ContentModeVisualCard(
                        title = strings.eduTitle,
                        subtitle = strings.eduSubtitle,
                        tag = strings.eduTag,
                        icon = Icons.Rounded.MenuBook,
                        imageRes = R.drawable.img_mode_edu_1796058810699,
                        accent = ElectricCyanBright,
                        isSelected = selectedMode == ContentMode.EDUCATIONAL,
                        testTag = "mode_card_educational",
                        onClick = { onSelectMode(ContentMode.EDUCATIONAL) }
                    )

                    ContentModeVisualCard(
                        title = strings.viralTitle,
                        subtitle = strings.viralSubtitle,
                        tag = strings.viralTag,
                        icon = Icons.Rounded.Whatshot,
                        imageRes = R.drawable.img_mode_viral_1796058810831,
                        accent = NeonMagenta,
                        isSelected = selectedMode == ContentMode.VIRAL,
                        testTag = "mode_card_viral",
                        onClick = { onSelectMode(ContentMode.VIRAL) }
                    )
                }

                // STEP 3: Aspect Ratio & Framing Selector
                SectionLabel(text = strings.stepAspectRatio)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AspectRatioCard(
                        title = strings.landscapeTitle,
                        subtitle = strings.landscapeSubtitle,
                        isLandscape = true,
                        isSelected = selectedAspectRatio == AspectRatioOption.LANDSCAPE_16_9,
                        testTag = "aspect_16_9_card",
                        onClick = { onSelectAspectRatio(AspectRatioOption.LANDSCAPE_16_9) },
                        modifier = Modifier.weight(1f)
                    )

                    AspectRatioCard(
                        title = strings.portraitTitle,
                        subtitle = strings.portraitSubtitle,
                        isLandscape = false,
                        isSelected = selectedAspectRatio == AspectRatioOption.PORTRAIT_9_16,
                        testTag = "aspect_9_16_card",
                        onClick = { onSelectAspectRatio(AspectRatioOption.PORTRAIT_9_16) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Framing Mode Sub-selector: Smart Center Crop vs Blurred Background Padding
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianCard)
                        .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.framingLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FramingChip(
                            label = strings.framingCenterCrop,
                            icon = Icons.Rounded.Crop,
                            isSelected = selectedFraming == FramingMode.SMART_CENTER_CROP,
                            testTag = "framing_crop_chip",
                            onClick = { onSelectFraming(FramingMode.SMART_CENTER_CROP) },
                            modifier = Modifier.weight(1f)
                        )
                        FramingChip(
                            label = strings.framingBlurredBg,
                            icon = Icons.Rounded.BlurOn,
                            isSelected = selectedFraming == FramingMode.BLURRED_PADDING,
                            testTag = "framing_blur_chip",
                            onClick = { onSelectFraming(FramingMode.BLURRED_PADDING) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
}

@Composable
private fun EmptyVideoUploadCard(
    strings: AppStrings,
    onPickVideo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = 0.14f),
                        ObsidianCard,
                        ElectricCyan.copy(alpha = 0.12f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(NeonPurple.copy(alpha = 0.65f), ElectricCyan.copy(alpha = 0.65f))
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onPickVideo)
            .padding(22.dp)
            .testTag("pick_video_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(ObsidianCardElevated)
                .border(1.dp, ElectricCyan.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VideoLibrary,
                contentDescription = null,
                tint = ElectricCyanBright,
                modifier = Modifier.size(30.dp)
            )
        }

        Text(
            text = strings.pickVideoTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = strings.pickVideoSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))

        Button(
            onClick = onPickVideo,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = ObsidianCardElevated,
                contentColor = ElectricCyanBright
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("pick_video_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.MovieCreation,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = strings.pickVideoButton,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun SelectedVideoCard(
    strings: AppStrings,
    video: SelectedVideoInfo,
    onChangeVideo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(ObsidianCard)
            .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        VideoPlayerPreview(
            videoUri = video.uri,
            autoPlay = false,
            loop = false,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SuccessEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = video.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${formatDurationMs(video.durationMs)}  •  ${video.width}×${video.height}  •  ${formatFileSize(video.sizeBytes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyanBright
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(
                onClick = onChangeVideo,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSubtle),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("change_video_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.changeVideoButton,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun ContentModeVisualCard(
    title: String,
    subtitle: String,
    tag: String,
    icon: ImageVector,
    @DrawableRes imageRes: Int,
    accent: Color,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) accent else OutlineSubtle
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(ObsidianCard)
            .border(borderWidth, borderColor, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isSelected) 0.58f else 0.34f)
        )

        // Contrast scrim so text is crisp in both LTR and RTL
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.94f),
                            ObsidianVoid.copy(alpha = 0.72f),
                            ObsidianVoid.copy(alpha = 0.45f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = if (isSelected) 0.28f else 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AspectRatioCard(
    title: String,
    subtitle: String,
    isLandscape: Boolean,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isLandscape) ElectricCyanBright else NeonPurpleBright
    val bgBrush = if (isSelected) {
        Brush.linearGradient(listOf(accent.copy(alpha = 0.18f), ObsidianCard))
    } else {
        Brush.linearGradient(listOf(ObsidianCard, ObsidianCard))
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accent else OutlineSubtle,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Miniature aspect-ratio frame preview
        Box(
            modifier = Modifier.height(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(
                        width = if (isLandscape) 46.dp else 22.dp,
                        height = if (isLandscape) 26.dp else 36.dp
                    )
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = if (isSelected) 0.24f else 0.10f))
                    .border(2.dp, if (isSelected) accent else TextSecondary, RoundedCornerShape(6.dp))
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) accent else TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FramingChip(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) NeonPurple.copy(alpha = 0.22f) else ObsidianCardElevated
            )
            .border(
                width = 1.dp,
                color = if (isSelected) NeonPurpleBright else OutlineSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) NeonPurpleBright else TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
