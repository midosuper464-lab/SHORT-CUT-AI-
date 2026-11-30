package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.i18n.stringsFor
import com.example.model.ProcessingUiState
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.ProcessingScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ShortCutAITheme
import com.example.viewmodel.ShortCutViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianVoid.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianVoid.toArgb())
        )

        setContent {
            val viewModel: ShortCutViewModel = viewModel()
            val language by viewModel.language.collectAsStateWithLifecycle()
            val selectedVideo by viewModel.selectedVideo.collectAsStateWithLifecycle()
            val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
            val selectedAspectRatio by viewModel.selectedAspectRatio.collectAsStateWithLifecycle()
            val selectedFraming by viewModel.selectedFraming.collectAsStateWithLifecycle()
            val processingState by viewModel.processingState.collectAsStateWithLifecycle()

            var showSplash by rememberSaveable { mutableStateOf(true) }
            var showAbout by rememberSaveable { mutableStateOf(false) }

            val strings = stringsFor(language)
            val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                ShortCutAITheme(isArabic = language.isRtl) {
                    when {
                        showSplash -> {
                            SplashScreen(
                                strings = strings,
                                onFinished = { showSplash = false }
                            )
                        }

                        showAbout -> {
                            AboutScreen(
                                strings = strings,
                                onBack = { showAbout = false },
                                onToggleLanguage = viewModel::toggleLanguage
                            )
                        }

                        processingState is ProcessingUiState.Processing -> {
                            val current = processingState as ProcessingUiState.Processing
                            ProcessingScreen(
                                strings = strings,
                                stage = current.stage,
                                progress = current.progress,
                                onCancel = viewModel::cancelProcessing,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onAboutClick = { showAbout = true }
                            )
                        }

                        processingState is ProcessingUiState.Success -> {
                            val result = (processingState as ProcessingUiState.Success).result
                            ResultScreen(
                                strings = strings,
                                result = result,
                                onCutAnother = viewModel::resetToEditor,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onAboutClick = { showAbout = true }
                            )
                        }

                        else -> {
                            val errorMsg = (processingState as? ProcessingUiState.Error)?.message
                            EditorScreen(
                                strings = strings,
                                selectedVideo = selectedVideo,
                                selectedMode = selectedMode,
                                selectedAspectRatio = selectedAspectRatio,
                                selectedFraming = selectedFraming,
                                errorMessage = errorMsg,
                                onVideoPicked = viewModel::onVideoPicked,
                                onSelectMode = viewModel::selectMode,
                                onSelectAspectRatio = viewModel::selectAspectRatio,
                                onSelectFraming = viewModel::selectFraming,
                                onStartAutoCut = viewModel::startAutoCut,
                                onDismissError = viewModel::dismissError,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onAboutClick = { showAbout = true }
                            )
                        }
                    }
                }
            }
        }
    }
}
