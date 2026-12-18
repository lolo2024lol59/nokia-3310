package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppScreen
import com.example.ui.screens.ChapterSelectScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BunkerHorrorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BunkerHorrorTheme {
                val vm: BunkerViewModel = viewModel()
                val screen by vm.currentScreen.collectAsStateWithLifecycle()
                val prefs by vm.preferences.collectAsStateWithLifecycle()
                val hud by vm.hudState.collectAsStateWithLifecycle()

                when (screen) {
                    AppScreen.HOME -> HomeScreen(
                        prefs = prefs,
                        touchDetected = vm.isTouchScreenDevice,
                        onStartChapter1 = { vm.startChapter1() },
                        onContinueChapter = { vm.continueSavedChapter() },
                        onOpenChapters = { vm.openChapterSelect() },
                        onOpenSettings = { vm.openSettings() }
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        prefs = prefs,
                        touchDetected = vm.isTouchScreenDevice,
                        onSelectLanguage = { vm.setLanguage(it) },
                        onSelectTouchMode = { vm.setTouchControlsMode(it) },
                        onToggleAutoScale = { vm.setAutoScale(it) },
                        onToggleSound = { vm.setSoundEnabled(it) },
                        onBack = { vm.returnHome() }
                    )

                    AppScreen.CHAPTER_SELECT -> ChapterSelectScreen(
                        prefs = prefs,
                        onSelectChapter = { vm.launchChapter(it) },
                        onBack = { vm.returnHome() }
                    )

                    AppScreen.PLAYING -> GamePlayScreen(
                        prefs = prefs,
                        hud = hud,
                        glRenderer = vm.glRenderer,
                        showTouchControls = vm.shouldShowTouchControls(prefs.touchControlsMode),
                        onUpdateInput = { vm.updateControlInput(it) },
                        onAddLookDelta = { dy, dp -> vm.addLookDelta(dy, dp) },
                        onToggleFlashlight = { vm.toggleFlashlight() },
                        onPushPowerDown = { vm.pushPowerDown() },
                        onInteract = { vm.triggerInteract() },
                        onTogglePause = { vm.togglePause() },
                        onContinueToChapter = { next -> vm.advanceToChapter(next) },
                        onRetryChapter = { vm.launchChapter(hud.chapter) },
                        onReturnHome = { vm.returnHome() }
                    )
                }
            }
        }
    }
}
