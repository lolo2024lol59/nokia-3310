package com.example.data

enum class AppScreen {
    HOME,
    SETTINGS,
    CHAPTER_SELECT,
    PLAYING
}

enum class DisplayTextureMode {
    NONE,
    TV_HORROR_FILM,
    TV_GREEN_WHITE_LINES,
    TV_BLACK,
    TV_NUCLEAR_ALERT,
    TV_MONSTER_ALERT,
    TV_BSOD,
    TV_SERVER_RESTART,
    TV_SERVER_ERROR_404,
    ELEVATOR_OUTER_EMERGENCY,
    ELEVATOR_INNER_LEVEL,
    ELEVATOR_INNER_BLACK,
    CINEMA_APPROACH,
    CINEMA_KERNEL_PANIC,
    BSOD_COMPUTER_GLITCH,
    LVL_RUN_EXIT,
    ROOF_ELEVATOR_LEVEL
}

enum class ChapterOutcome {
    NONE,
    CHAPTER_1_COMPLETE,
    CHAPTER_COMPLETE,
    CHAPTER_10_DIED,
    CHAPTER_11_DIED,
    CHAPTER_12_CAUGHT,
    CHAPTER_12_ROOF_CINEMATIC,
    CHAPTER_13_GAME_END
}

data class GameHudState(
    val chapter: Int = 1,
    val objectiveText: String = "",
    val subStatusText: String = "",
    val wakeUpFadeAlpha: Float = 0f,
    val screenShakeIntensity: Float = 0f,
    val redAlertIntensity: Float = 0f,
    val flashWhiteAlpha: Float = 0f,
    val flashlightOn: Boolean = false,
    val flashlightAvailable: Boolean = false,
    val powerPushAvailable: Boolean = false,
    val powerLevelPercent: Int = 0,
    val canInteract: Boolean = false,
    val interactHint: String = "",
    val sprintActive: Boolean = false,
    val monsterDistance: Float = 999f,
    val showMonsterAlertBanner: Boolean = false,
    val showBsodOverlay: Boolean = false,
    val bsodPercent: Int = 0,
    val showServerRestart: Boolean = false,
    val showServerError404: Boolean = false,
    val showSelfDestructBanner: Boolean = false,
    val selfDestructCountdown: Int = 3,
    val elevatorDisplayText: String = "",
    val outcome: ChapterOutcome = ChapterOutcome.NONE,
    val isPaused: Boolean = false,
    val ch11CountdownSec: Int = 3
)

data class PlayerControlInput(
    val moveX: Float = 0f, // -1 left .. +1 right
    val moveY: Float = 0f, // -1 back .. +1 forward
    val lookDeltaYaw: Float = 0f,
    val lookDeltaPitch: Float = 0f,
    val sprinting: Boolean = false
)
