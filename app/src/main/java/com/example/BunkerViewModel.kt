package com.example

import android.app.Application
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HorrorSoundEngine
import com.example.data.AppScreen
import com.example.data.GameHudState
import com.example.data.GameLanguage
import com.example.data.PlayerControlInput
import com.example.data.SettingsRepository
import com.example.data.TouchControlsMode
import com.example.data.UserPreferences
import com.example.engine3d.BunkerGlRenderer
import com.example.game.BunkerGameEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BunkerViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    val soundEngine = HorrorSoundEngine(application)
    val gameEngine = BunkerGameEngine(soundEngine)

    val preferences: StateFlow<UserPreferences> = settingsRepo.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val hudState: StateFlow<GameHudState> = gameEngine.hudState

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    val isTouchScreenDevice: Boolean = detectTouchScreen(application)

    val glRenderer = BunkerGlRenderer(
        onStepFrame = { dt -> gameEngine.stepFrame(dt) },
        getRenderState = { gameEngine.getRenderStateSnapshot() },
        getScreenSnapshot = { gameEngine.getScreenTextureSnapshot() }
    )

    init {
        viewModelScope.launch {
            settingsRepo.preferences.collect { prefs ->
                gameEngine.setLanguage(prefs.language)
                soundEngine.soundEnabled = prefs.soundEnabled
            }
        }
    }

    private fun detectTouchScreen(app: Application): Boolean {
        val hasFeature = app.packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
        val configTouch = app.resources.configuration.touchscreen != Configuration.TOUCHSCREEN_NOTOUCH
        return hasFeature && configTouch
    }

    fun shouldShowTouchControls(mode: TouchControlsMode): Boolean = when (mode) {
        TouchControlsMode.AUTO_DETECT -> isTouchScreenDevice
        TouchControlsMode.ALWAYS_ON -> true
        TouchControlsMode.OFF -> false
    }

    fun openSettings() {
        _currentScreen.value = AppScreen.SETTINGS
    }

    fun openChapterSelect() {
        _currentScreen.value = AppScreen.CHAPTER_SELECT
    }

    fun returnHome() {
        gameEngine.setPaused(true)
        soundEngine.stopAllLoops()
        soundEngine.stopSpeech()
        _currentScreen.value = AppScreen.HOME
    }

    fun startChapter1() {
        launchChapter(1)
    }

    fun continueSavedChapter() {
        launchChapter(preferences.value.savedChapter)
    }

    fun launchChapter(chapter: Int) {
        val target = chapter.coerceIn(1, 13)
        viewModelScope.launch {
            settingsRepo.saveChapterProgress(target)
        }
        gameEngine.startChapter(target)
        _currentScreen.value = AppScreen.PLAYING
    }

    fun advanceToChapter(nextChapter: Int) {
        launchChapter(nextChapter)
    }

    fun setLanguage(language: GameLanguage) {
        viewModelScope.launch {
            settingsRepo.setLanguage(language)
        }
    }

    fun setTouchControlsMode(mode: TouchControlsMode) {
        viewModelScope.launch {
            settingsRepo.setTouchControlsMode(mode)
        }
    }

    fun setAutoScale(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setAutoScale(enabled)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setSoundEnabled(enabled)
        }
    }

    fun updateControlInput(input: PlayerControlInput) {
        gameEngine.updateInput(input)
    }

    fun addLookDelta(dYaw: Float, dPitch: Float) {
        gameEngine.addLookDelta(dYaw, dPitch)
    }

    fun toggleFlashlight() {
        gameEngine.toggleFlashlight()
    }

    fun pushPowerDown() {
        gameEngine.pushPowerDown()
    }

    fun triggerInteract() {
        gameEngine.triggerInteract()
    }

    fun togglePause() {
        val nowPaused = !hudState.value.isPaused
        gameEngine.setPaused(nowPaused)
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
