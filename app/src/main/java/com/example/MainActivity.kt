package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDestination
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.rememberTiltState
import com.example.ui.screens.ControlCentreScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.OverlayHost
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ColorCCTheme
import com.example.viewmodel.ColorCCViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            ColorCCApp()
        }
    }
}

@Composable
private fun ColorCCApp(viewModel: ColorCCViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val health by viewModel.healthState.collectAsStateWithLifecycle()
    val activeLook = if (state.destination == AppDestination.EDITOR) state.draftLook else state.look
    val tilt by rememberTiltState(enabled = activeLook.tiltEdgeShine)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    // Back closes active menu overlay first, then sub-screen (matching ColorCC README)
    BackHandler(enabled = state.overlay != com.example.data.OverlaySheet.None || state.destination != AppDestination.CONTROL_CENTRE) {
        viewModel.handleBack()
    }

    ColorCCTheme(useMonetColors = activeLook.useMonetColors) {
        GlassBackdrop(
            wallpaper = state.wallpaper,
            blurStrength = activeLook.effectiveBlurStrength,
            dimBrightness = if (state.destination == AppDestination.CONTROL_CENTRE) state.brightness else 1f
        ) {
            AnimatedContent(
                targetState = state.destination,
                transitionSpec = {
                    (fadeIn(spring(stiffness = 360f)) + scaleIn(initialScale = 0.96f, animationSpec = spring(stiffness = 360f))) togetherWith
                        (fadeOut(spring(stiffness = 420f)) + scaleOut(targetScale = 1.02f, animationSpec = spring(stiffness = 420f)))
                },
                label = "destination_transition"
            ) { destination ->
                when (destination) {
                    AppDestination.CONTROL_CENTRE -> ControlCentreScreen(
                        state = state,
                        tilt = tilt,
                        viewModel = viewModel
                    )
                    AppDestination.EDITOR -> EditorScreen(
                        state = state,
                        tilt = tilt,
                        viewModel = viewModel
                    )
                    AppDestination.SETTINGS -> SettingsScreen(
                        state = state,
                        tilt = tilt,
                        viewModel = viewModel
                    )
                    AppDestination.DIAGNOSTICS -> DiagnosticsScreen(
                        state = state,
                        health = health,
                        tilt = tilt,
                        viewModel = viewModel
                    )
                }
            }

        // Floating glass overlays (menus, media player, brightness/volume full views, torch, add items)
        OverlayHost(
            state = state,
            tilt = tilt,
            viewModel = viewModel
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 26.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xE0241A24),
                    contentColor = Color.White
                )
            }
        }
        }
    }
}
