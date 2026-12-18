package com.example.engine3d

enum class MaterialStyle {
    CONCRETE,
    WOOD_FLOOR,
    APARTMENT_WALL,
    STEEL_PANEL,
    RUSTED_METAL,
    RED_CORRIDOR,
    CINEMA_CARPET,
    BLACK_VOID,
    RUINS_STONE,
    GLOW_SCREEN,
    MONSTER_FLESH,
    MONSTER_EYE
}

data class Vec3(val x: Float, val y: Float, val z: Float)

data class Box3D(
    val cx: Float,
    val cy: Float,
    val cz: Float,
    val sx: Float,
    val sy: Float,
    val sz: Float,
    val r: Float,
    val g: Float,
    val b: Float,
    val material: MaterialStyle = MaterialStyle.CONCRETE,
    val emissive: Float = 0f,
    val textureSlot: Int = -1 // -1 none, 0=primary screen(TV/Cinema/Computer), 1=outerDoor, 2=innerElevator, 3=exitSign/power
)

data class ColliderBox(
    val minX: Float,
    val maxX: Float,
    val minZ: Float,
    val maxZ: Float
)

data class InteractableTarget(
    val id: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val radius: Float,
    val label: String
)

data class SceneRenderState(
    val camX: Float = 0f,
    val camY: Float = 1.65f,
    val camZ: Float = 0f,
    val yawDeg: Float = 0f,
    val pitchDeg: Float = 0f,
    val flashlightOn: Boolean = false,
    val ambientR: Float = 0.25f,
    val ambientG: Float = 0.25f,
    val ambientB: Float = 0.28f,
    val fogR: Float = 0.03f,
    val fogG: Float = 0.04f,
    val fogB: Float = 0.06f,
    val fogDensity: Float = 0.07f,
    val redAlertPulse: Float = 0f,
    val shakeIntensity: Float = 0f,
    val boxes: List<Box3D> = emptyList(),
    val monsterVisible: Boolean = false,
    val monsterX: Float = 0f,
    val monsterY: Float = 0f,
    val monsterZ: Float = 0f,
    val monsterScale: Float = 1f
)

enum class PrimaryScreenMode {
    NONE,
    CH1_HORROR_FILM,
    CH1_GREEN_WHITE_LINES,
    CH1_BLACK,
    CH1_NUCLEAR_ALERT,
    CH2_POWER_CONSOLE,
    CH3_BUNKER_IDLE,
    CH3_MONSTER_ALERT,
    CH3_BSOD,
    CH3_SERVER_RESTART,
    CH3_SERVER_ERROR_404,
    CH4_TRAIN_PANEL,
    CH5_VALVE_PANEL,
    CH6_CRYO_TERMINAL,
    CH7_REACTOR_CONSOLE,
    CH8_CCTV_WALL,
    CH10_CINEMA_MOVIE,
    CH10_CINEMA_KERNEL_PANIC,
    CH11_BSOD_COMPUTER
}

data class ScreenTextureSnapshot(
    val primaryMode: PrimaryScreenMode = PrimaryScreenMode.NONE,
    val primaryArgInt: Int = 0,
    val primaryArgFloat: Float = 0f,
    val outerDoorText: String = "",
    val outerDoorEmergency: Boolean = false,
    val innerElevatorText: String = "",
    val innerElevatorBlack: Boolean = false,
    val innerElevatorRed: Boolean = false,
    val signText: String = "",
    val signRed: Boolean = false
)
