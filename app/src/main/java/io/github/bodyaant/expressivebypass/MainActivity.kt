package io.github.bodyaant.expressivebypass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import io.github.bodyaant.expressivebypass.data.manager.UpdateCheckState
import io.github.bodyaant.expressivebypass.ui.AboutScreen
import io.github.bodyaant.expressivebypass.ui.MainScreen
import io.github.bodyaant.expressivebypass.ui.MainViewModel
import io.github.bodyaant.expressivebypass.ui.components.UpdateBottomSheet
import io.github.bodyaant.expressivebypass.ui.theme.ExpressiveBypassTheme

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by mainViewModel.themeMode.collectAsState()

            ExpressiveBypassTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    BypassApp(viewModel = mainViewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mainViewModel.refreshSystemIntegrity()
        mainViewModel.refreshEventLogs()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BypassApp(viewModel: MainViewModel) {
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var updateDialogDismissed by rememberSaveable { mutableStateOf(false) }

    val updateCheckState by viewModel.updateCheckState.collectAsState()
    val checkUpdatesOnStart by viewModel.checkUpdatesOnStart.collectAsState()
    val motion = MaterialTheme.motionScheme
    val dirMultiplier = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1

    LaunchedEffect(updateCheckState) {
        if (updateCheckState is UpdateCheckState.NewUpdate) {
            updateDialogDismissed = false
        }
    }

    BackHandler(enabled = showAbout) {
        showAbout = false
    }

    AnimatedContent(
        targetState = showAbout,
        transitionSpec = {
            if (targetState) {
                (slideInHorizontally(motion.defaultSpatialSpec()) { it / 4 * dirMultiplier } +
                    fadeIn(motion.defaultEffectsSpec())) togetherWith
                    (slideOutHorizontally(motion.fastSpatialSpec()) { -it / 6 * dirMultiplier } +
                        fadeOut(motion.fastEffectsSpec()))
            } else {
                (slideInHorizontally(motion.defaultSpatialSpec()) { -it / 6 * dirMultiplier } +
                    fadeIn(motion.defaultEffectsSpec())) togetherWith
                    (slideOutHorizontally(motion.fastSpatialSpec()) { it / 4 * dirMultiplier } +
                        fadeOut(motion.fastEffectsSpec()))
            }
        },
        label = "main_about_transition",
    ) { isAbout ->
        if (isAbout) {
            AboutScreen(
                onBack = { showAbout = false },
                updateCheckState = updateCheckState,
                onCheckForUpdates = { viewModel.checkForUpdates(isManual = true) },
                onOpenUpdateDialog = { updateDialogDismissed = false },
                onResetUpdateCheckState = { viewModel.resetUpdateCheckState() },
                checkUpdatesOnStart = checkUpdatesOnStart,
                onCheckUpdatesOnStartChange = { viewModel.setCheckUpdatesOnStart(it) },
            )
        } else {
            MainScreen(
                viewModel = viewModel,
                onOpenAbout = { showAbout = true },
            )
        }
    }

    val activeRelease = (updateCheckState as? UpdateCheckState.NewUpdate)?.release
    if (activeRelease != null && !updateDialogDismissed) {
        UpdateBottomSheet(
            release = activeRelease,
            onDismissRequest = { updateDialogDismissed = true },
        )
    }
}
