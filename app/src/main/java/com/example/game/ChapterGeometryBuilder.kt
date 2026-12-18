package com.example.game

import com.example.engine3d.Box3D
import com.example.engine3d.ColliderBox
import com.example.engine3d.InteractableTarget
import com.example.engine3d.MaterialStyle

data class BuiltLevel(
    val boxes: List<Box3D>,
    val colliders: List<ColliderBox>,
    val interactables: List<InteractableTarget>
)

object ChapterGeometryBuilder {

    fun buildChapter(
        chapter: Int,
        doorOpenProgress: Float,
        secondaryProgress: Float,
        inBlackRoom: Boolean
    ): BuiltLevel {
        return when (chapter) {
            1 -> buildChapter1Apartment(doorOpenProgress)
            2 -> buildChapter2AbandonedBunker(doorOpenProgress, secondaryProgress)
            3 -> buildChapter3TheBunker(doorOpenProgress)
            4 -> buildChapter4MetroStation(doorOpenProgress)
            5 -> buildChapter5MaintenanceShaft(doorOpenProgress)
            6 -> buildChapter6CryoContainment(doorOpenProgress)
            7 -> buildChapter7ReactorCore(doorOpenProgress)
            8 -> buildChapter8CctvArchive(doorOpenProgress)
            9 -> buildChapter9AbyssalLift(doorOpenProgress)
            10 -> buildChapter10Cinema()
            11 -> buildChapter11ControlRoom()
            12 -> if (inBlackRoom) buildChapter12BlackRoom(doorOpenProgress) else buildChapter12LevelRun()
            13 -> buildChapter13Ruins()
            else -> buildChapter1Apartment(doorOpenProgress)
        }
    }

    private fun buildChapter1Apartment(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Main apartment room: x [-4.5..4.5], z [-6..5.5]
        addRoomShell(boxes, cols, -4.5f, 4.5f, -6f, 5.5f, 3.2f,
            floorMat = MaterialStyle.WOOD_FLOOR, floorRgb = Triple(0.32f, 0.21f, 0.14f),
            wallMat = MaterialStyle.APARTMENT_WALL, wallRgb = Triple(0.45f, 0.42f, 0.38f),
            northGapMinX = -1.2f, northGapMaxX = 1.2f
        )

        // Bed on right back corner
        boxes += Box3D(2.9f, 0.35f, 3.6f, 2.2f, 0.55f, 2.4f, 0.35f, 0.20f, 0.18f, MaterialStyle.WOOD_FLOOR)
        boxes += Box3D(2.9f, 0.68f, 4.3f, 1.9f, 0.25f, 0.6f, 0.78f, 0.76f, 0.74f, MaterialStyle.APARTMENT_WALL)
        cols += ColliderBox(1.8f, 4.1f, 2.4f, 4.9f)

        // TV stand & 3D TV facing player (slot 0)
        boxes += Box3D(0f, 0.45f, -4.2f, 2.2f, 0.8f, 0.8f, 0.22f, 0.16f, 0.12f, MaterialStyle.WOOD_FLOOR)
        boxes += Box3D(0f, 1.45f, -4.25f, 2.0f, 1.15f, 0.18f, 0.08f, 0.08f, 0.1f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0f, 1.45f, -4.14f, 1.82f, 0.96f, 0.03f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 0)
        cols += ColliderBox(-1.15f, 1.15f, -4.7f, -3.75f)

        // Emergency Evacuation Switch on right wall near corridor
        boxes += Box3D(2.4f, 1.35f, -5.85f, 0.42f, 0.52f, 0.12f, 0.75f, 0.12f, 0.12f, MaterialStyle.STEEL_PANEL, emissive = 0.35f)
        ints += InteractableTarget("ch1_evac_btn", 2.4f, 1.35f, -5.85f, 2.3f, "Emergency Switch")

        // Hallway to Emergency Elevator Cage: x [-1.4..1.4], z [-9.0..-6.0]
        addRoomShell(boxes, cols, -1.4f, 1.4f, -9.0f, -6.0f, 3.0f,
            floorMat = MaterialStyle.STEEL_PANEL, floorRgb = Triple(0.24f, 0.26f, 0.28f),
            wallMat = MaterialStyle.CONCRETE, wallRgb = Triple(0.32f, 0.34f, 0.36f),
            southGapMinX = -1.2f, southGapMaxX = 1.2f,
            northGapMinX = -1.1f, northGapMaxX = 1.1f
        )

        // Outer Auto Doors Screen saying "⚠️Emergency⚠️" (slot 1)
        boxes += Box3D(0f, 2.55f, -8.85f, 1.9f, 0.48f, 0.10f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 1)

        // Sliding Outer Auto Doors at z = -8.95
        val slide = doorOpen * 1.15f
        boxes += Box3D(-0.55f - slide, 1.15f, -8.95f, 1.1f, 2.3f, 0.12f, 0.38f, 0.42f, 0.45f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0.55f + slide, 1.15f, -8.95f, 1.1f, 2.3f, 0.12f, 0.38f, 0.42f, 0.45f, MaterialStyle.STEEL_PANEL)
        if (doorOpen < 0.7f) {
            cols += ColliderBox(-1.4f, 1.4f, -9.15f, -8.8f)
        }

        // Emergency Elevator Cage: x [-1.35..1.35], z [-11.8..-9.0]
        addRoomShell(boxes, cols, -1.35f, 1.35f, -11.8f, -9.0f, 2.8f,
            floorMat = MaterialStyle.STEEL_PANEL, floorRgb = Triple(0.18f, 0.20f, 0.22f),
            wallMat = MaterialStyle.STEEL_PANEL, wallRgb = Triple(0.28f, 0.30f, 0.33f),
            southGapMinX = -1.1f, southGapMaxX = 1.1f
        )
        // Inner-Display inside elevator (slot 2) + Press Button
        boxes += Box3D(1.22f, 1.45f, -10.4f, 0.08f, 0.56f, 0.56f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 2)
        boxes += Box3D(1.20f, 1.02f, -10.4f, 0.10f, 0.20f, 0.20f, 0.9f, 0.2f, 0.2f, MaterialStyle.GLOW_SCREEN, emissive = 0.8f)
        ints += InteractableTarget("ch1_inner_btn", 1.2f, 1.2f, -10.4f, 2.1f, "Elevator Button")

        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter2AbandonedBunker(doorOpen: Float, powerPct: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Abandoned bunker hall: x [-4..4], z [-12..4]
        addRoomShell(boxes, cols, -4f, 4f, -12f, 4f, 3.4f,
            floorMat = MaterialStyle.CONCRETE, floorRgb = Triple(0.20f, 0.22f, 0.20f),
            wallMat = MaterialStyle.RUSTED_METAL, wallRgb = Triple(0.28f, 0.24f, 0.20f),
            northGapMinX = -1.3f, northGapMaxX = 1.3f
        )
        // Rusted support pillars
        for (z in listOf(-3f, -8f)) {
            boxes += Box3D(-2.6f, 1.7f, z, 0.65f, 3.4f, 0.65f, 0.25f, 0.20f, 0.16f, MaterialStyle.RUSTED_METAL)
            boxes += Box3D(2.6f, 1.7f, z, 0.65f, 3.4f, 0.65f, 0.25f, 0.20f, 0.16f, MaterialStyle.RUSTED_METAL)
            cols += ColliderBox(-2.95f, -2.25f, z - 0.35f, z + 0.35f)
            cols += ColliderBox(2.25f, 2.95f, z - 0.35f, z + 0.35f)
        }

        // Power Generator Console on center-left (slot 0)
        boxes += Box3D(-1.6f, 0.9f, -5.5f, 1.3f, 1.8f, 1.0f, 0.24f, 0.26f, 0.22f, MaterialStyle.RUSTED_METAL)
        boxes += Box3D(-1.6f, 1.35f, -4.96f, 1.05f, 0.72f, 0.05f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 0)
        // Mechanical lever handle
        val leverY = 1.0f - (powerPct / 100f) * 0.35f
        boxes += Box3D(-0.88f, leverY, -5.5f, 0.16f, 0.55f, 0.16f, 0.9f, 0.6f, 0.1f, MaterialStyle.GLOW_SCREEN, emissive = 0.5f)
        cols += ColliderBox(-2.3f, -0.9f, -6.05f, -4.95f)
        ints += InteractableTarget("ch2_generator", -1.6f, 1.2f, -5.5f, 3.0f, "Power Generator")

        // Blast door at z = -12
        val slide = doorOpen * 1.35f
        boxes += Box3D(-0.68f - slide, 1.4f, -12f, 1.35f, 2.8f, 0.28f, 0.32f, 0.34f, 0.36f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0.68f + slide, 1.4f, -12f, 1.35f, 2.8f, 0.28f, 0.32f, 0.34f, 0.36f, MaterialStyle.STEEL_PANEL)
        if (doorOpen < 0.7f) {
            cols += ColliderBox(-1.4f, 1.4f, -12.2f, -11.8f)
        }

        // Next Bunker vestibule behind blast door
        addRoomShell(boxes, cols, -2.5f, 2.5f, -15.5f, -12f, 3.2f,
            floorMat = MaterialStyle.STEEL_PANEL, floorRgb = Triple(0.18f, 0.22f, 0.22f),
            wallMat = MaterialStyle.STEEL_PANEL, wallRgb = Triple(0.24f, 0.28f, 0.30f),
            southGapMinX = -1.3f, southGapMaxX = 1.3f
        )

        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter3TheBunker(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Large dark Bunker Command Hall: x [-5..5], z [-15..4]
        addRoomShell(boxes, cols, -5f, 5f, -15f, 4f, 3.6f,
            floorMat = MaterialStyle.STEEL_PANEL, floorRgb = Triple(0.16f, 0.18f, 0.20f),
            wallMat = MaterialStyle.CONCRETE, wallRgb = Triple(0.24f, 0.26f, 0.28f),
            northGapMinX = -1.4f, northGapMaxX = 1.4f
        )

        // Central Bunker TV Monitor (slot 0)
        boxes += Box3D(0f, 0.7f, -4.5f, 2.6f, 1.2f, 0.9f, 0.16f, 0.18f, 0.20f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0f, 1.95f, -4.5f, 2.5f, 1.4f, 0.16f, 0.10f, 0.11f, 0.13f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0f, 1.95f, -4.39f, 2.3f, 1.2f, 0.04f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 0)
        cols += ColliderBox(-1.35f, 1.35f, -5.0f, -4.0f)

        // Train Station Sign above North Gate (slot 3)
        boxes += Box3D(0f, 2.95f, -14.8f, 2.4f, 0.55f, 0.12f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 3)

        val slide = doorOpen * 1.45f
        boxes += Box3D(-0.72f - slide, 1.35f, -15f, 1.42f, 2.7f, 0.2f, 0.3f, 0.32f, 0.35f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0.72f + slide, 1.35f, -15f, 1.42f, 2.7f, 0.2f, 0.3f, 0.32f, 0.35f, MaterialStyle.STEEL_PANEL)
        if (doorOpen < 0.7f) {
            cols += ColliderBox(-1.45f, 1.45f, -15.2f, -14.8f)
        }

        // Train station tunnel entry
        addRoomShell(boxes, cols, -2.5f, 2.5f, -18.5f, -15f, 3.2f,
            floorMat = MaterialStyle.CONCRETE, floorRgb = Triple(0.14f, 0.15f, 0.16f),
            wallMat = MaterialStyle.CONCRETE, wallRgb = Triple(0.2f, 0.2f, 0.22f),
            southGapMinX = -1.4f, southGapMaxX = 1.4f
        )

        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter4MetroStation(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Metro Platform: x [-4.5..4.5], z [-16..4]
        addRoomShell(boxes, cols, -4.5f, 4.5f, -16f, 4f, 3.6f,
            floorMat = MaterialStyle.CONCRETE, floorRgb = Triple(0.20f, 0.20f, 0.22f),
            wallMat = MaterialStyle.CONCRETE, wallRgb = Triple(0.26f, 0.28f, 0.32f)
        )
        // Metro Train Car on left side
        boxes += Box3D(-2.6f, 1.35f, -8f, 2.2f, 2.6f, 11.5f, 0.18f, 0.24f, 0.32f, MaterialStyle.STEEL_PANEL)
        cols += ColliderBox(-3.8f, -1.45f, -13.8f, -2.2f)

        // Power Relay Console on right side (slot 0)
        boxes += Box3D(3.6f, 1.15f, -4f, 0.8f, 1.8f, 1.2f, 0.25f, 0.28f, 0.30f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(3.18f, 1.4f, -4f, 0.04f, 0.65f, 0.9f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 0)
        ints += InteractableTarget("ch4_relay", 3.6f, 1.2f, -4f, 2.6f, "Metro Relay")

        // Boarding door on train (slot 3 sign)
        boxes += Box3D(-1.45f, 2.4f, -11.5f, 0.15f, 0.4f, 1.4f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 3)
        if (doorOpen > 0.5f) {
            ints += InteractableTarget("ch4_board", -1.45f, 1.2f, -11.5f, 2.5f, "Board Train")
        }

        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter5MaintenanceShaft(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        addRoomShell(boxes, cols, -3.5f, 3.5f, -14f, 4f, 3.2f,
            floorMat = MaterialStyle.RUSTED_METAL, floorRgb = Triple(0.18f, 0.20f, 0.18f),
            wallMat = MaterialStyle.CONCRETE, wallRgb = Triple(0.24f, 0.26f, 0.24f)
        )
        // Valve 1 & Valve 2
        boxes += Box3D(-2.8f, 1.3f, -3f, 0.5f, 0.5f, 0.5f, 0.85f, 0.25f, 0.15f, MaterialStyle.GLOW_SCREEN, emissive = 0.4f)
        boxes += Box3D(2.8f, 1.3f, -8f, 0.5f, 0.5f, 0.5f, 0.85f, 0.25f, 0.15f, MaterialStyle.GLOW_SCREEN, emissive = 0.4f)
        ints += InteractableTarget("ch5_valve1", -2.8f, 1.3f, -3f, 2.4f, "Steam Valve 1")
        ints += InteractableTarget("ch5_valve2", 2.8f, 1.3f, -8f, 2.4f, "Steam Valve 2")

        // Exit hatch at z = -13.5
        boxes += Box3D(0f, 1.3f, -13.7f, 1.6f, 2.2f, 0.2f, 0.2f, 0.45f, 0.28f, MaterialStyle.STEEL_PANEL, emissive = if (doorOpen > 0.5f) 0.5f else 0.1f)
        boxes += Box3D(0f, 2.65f, -13.6f, 1.4f, 0.4f, 0.08f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 3)
        if (doorOpen > 0.5f) {
            ints += InteractableTarget("ch5_hatch", 0f, 1.3f, -13.5f, 2.4f, "Exit Hatch")
        }
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter6CryoContainment(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        addRoomShell(boxes, cols, -4f, 4f, -15f, 4f, 3.4f,
            floorMat = MaterialStyle.STEEL_PANEL, floorRgb = Triple(0.16f, 0.24f, 0.30f),
            wallMat = MaterialStyle.STEEL_PANEL, wallRgb = Triple(0.22f, 0.30f, 0.38f)
        )
        // Cryo Pods
        for (z in listOf(-3f, -8f)) {
            boxes += Box3D(-2.6f, 1.2f, z, 0.9f, 2.4f, 0.9f, 0.25f, 0.65f, 0.85f, MaterialStyle.GLOW_SCREEN, emissive = 0.25f)
            boxes += Box3D(2.6f, 1.2f, z, 0.9f, 2.4f, 0.9f, 0.25f, 0.65f, 0.85f, MaterialStyle.GLOW_SCREEN, emissive = 0.25f)
            cols += ColliderBox(-3.1f, -2.1f, z - 0.5f, z + 0.5f)
            cols += ColliderBox(2.1f, 3.1f, z - 0.5f, z + 0.5f)
        }
        // Keycard terminal (slot 0)
        boxes += Box3D(0f, 1.15f, -5.5f, 1.2f, 1.5f, 0.8f, 0.18f, 0.24f, 0.32f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0f, 1.5f, -5.06f, 0.95f, 0.55f, 0.04f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 0)
        cols += ColliderBox(-0.65f, 0.65f, -5.95f, -5.05f)
        ints += InteractableTarget("ch6_keycard", 0f, 1.3f, -5.5f, 2.5f, "Cryo Terminal")

        // Airlock
        boxes += Box3D(0f, 2.6f, -14.7f, 1.8f, 0.45f, 0.1f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 3)
        if (doorOpen > 0.5f) {
            ints += InteractableTarget("ch6_airlock", 0f, 1.3f, -14.5f, 2.6f, "Enter Airlock")
        }
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter7ReactorCore(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        addRoomShell(boxes, cols, -4.5f, 4.5f, -18f, 4f, 4.2f,
            floorMat = MaterialStyle.RUSTED_METAL, floorRgb = Triple(0.22f, 0.18f, 0.14f),
            wallMat = MaterialStyle.STEEL_PANEL, wallRgb = Triple(0.26f, 0.20f, 0.18f)
        )
        // Glowing central Reactor Core column
        boxes += Box3D(0f, 2.1f, -9f, 1.4f, 4.2f, 1.4f, 0.95f, 0.45f, 0.10f, MaterialStyle.GLOW_SCREEN, emissive = 0.65f)
        cols += ColliderBox(-0.8f, 0.8f, -9.8f, -8.2f)

        // Two Coolant Breakers
        boxes += Box3D(-3.8f, 1.3f, -4f, 0.5f, 0.8f, 0.6f, 0.95f, 0.65f, 0.1f, MaterialStyle.GLOW_SCREEN, emissive = 0.5f)
        boxes += Box3D(3.8f, 1.3f, -12f, 0.5f, 0.8f, 0.6f, 0.95f, 0.65f, 0.1f, MaterialStyle.GLOW_SCREEN, emissive = 0.5f)
        ints += InteractableTarget("ch7_breaker1", -3.8f, 1.3f, -4f, 2.6f, "Coolant Breaker 1")
        ints += InteractableTarget("ch7_breaker2", 3.8f, 1.3f, -12f, 2.6f, "Coolant Breaker 2")

        boxes += Box3D(0f, 2.6f, -17.7f, 1.8f, 0.45f, 0.1f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 3)
        if (doorOpen > 0.5f) {
            ints += InteractableTarget("ch7_exit", 0f, 1.3f, -17.4f, 2.6f, "Sector 8 Gate")
        }
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter8CctvArchive(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        addRoomShell(boxes, cols, -4f, 4f, -12f, 4f, 3.2f,
            floorMat = MaterialStyle.CONCRETE, floorRgb = Triple(0.16f, 0.17f, 0.19f),
            wallMat = MaterialStyle.STEEL_PANEL, wallRgb = Triple(0.22f, 0.24f, 0.26f)
        )
        // CCTV Wall Monitor (slot 0)
        boxes += Box3D(0f, 1.6f, -5.5f, 2.8f, 1.5f, 0.5f, 0.12f, 0.14f, 0.16f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0f, 1.65f, -5.2f, 2.5f, 1.25f, 0.04f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 0)
        cols += ColliderBox(-1.45f, 1.45f, -5.8f, -5.2f)
        ints += InteractableTarget("ch8_override", 0f, 1.4f, -5.2f, 2.6f, "CCTV Override")

        boxes += Box3D(0f, 2.5f, -11.7f, 1.8f, 0.45f, 0.1f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 3)
        if (doorOpen > 0.5f) {
            ints += InteractableTarget("ch8_lift", 0f, 1.3f, -11.5f, 2.5f, "Abyssal Lift")
        }
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter9AbyssalLift(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Deep industrial elevator cage: x [-2..2], z [-2.5..2.5]
        addRoomShell(boxes, cols, -2f, 2f, -2.5f, 2.5f, 3.0f,
            floorMat = MaterialStyle.RUSTED_METAL, floorRgb = Triple(0.18f, 0.18f, 0.20f),
            wallMat = MaterialStyle.STEEL_PANEL, wallRgb = Triple(0.24f, 0.25f, 0.28f)
        )
        // Inner elevator panel (slot 2)
        boxes += Box3D(1.88f, 1.5f, 0f, 0.08f, 0.65f, 0.65f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 2)
        ints += InteractableTarget("ch9_lift_btn", 1.88f, 1.3f, 0f, 2.5f, "Start Descent")
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter10Cinema(): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Cinema Theater: x [-5.5..5.5], z [-14..5]
        addRoomShell(boxes, cols, -5.5f, 5.5f, -14f, 5f, 4.8f,
            floorMat = MaterialStyle.CINEMA_CARPET, floorRgb = Triple(0.32f, 0.06f, 0.08f),
            wallMat = MaterialStyle.CINEMA_CARPET, wallRgb = Triple(0.22f, 0.05f, 0.07f)
        )
        // Giant Cinema Screen (slot 0)
        boxes += Box3D(0f, 2.5f, -13.6f, 8.5f, 4.0f, 0.2f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 0)

        // Cinema Seat Rows
        for (rowZ in listOf(-3.5f, -6.5f)) {
            for (seatX in listOf(-3.2f, -1.6f, 1.6f, 3.2f)) {
                boxes += Box3D(seatX, 0.5f, rowZ, 0.85f, 0.9f, 0.7f, 0.45f, 0.06f, 0.09f, MaterialStyle.CINEMA_CARPET)
                cols += ColliderBox(seatX - 0.45f, seatX + 0.45f, rowZ - 0.4f, rowZ + 0.4f)
            }
        }
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter11ControlRoom(): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Cinema Control Room: x [-3.5..3.5], z [-5..3.5]
        addRoomShell(boxes, cols, -3.5f, 3.5f, -5f, 3.5f, 3.0f,
            floorMat = MaterialStyle.STEEL_PANEL, floorRgb = Triple(0.18f, 0.19f, 0.22f),
            wallMat = MaterialStyle.CONCRETE, wallRgb = Triple(0.25f, 0.24f, 0.26f)
        )
        // Bugging BSOD Computer Desk (slot 0)
        boxes += Box3D(0f, 0.55f, -3.5f, 2.6f, 0.9f, 1.0f, 0.20f, 0.22f, 0.25f, MaterialStyle.STEEL_PANEL)
        boxes += Box3D(0f, 1.45f, -3.55f, 1.7f, 1.0f, 0.12f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 0)
        cols += ColliderBox(-1.35f, 1.35f, -4.05f, -2.95f)
        ints += InteractableTarget("ch11_bsod_pc", 0f, 1.3f, -3.5f, 2.6f, "BSOD Computer")

        // Projector box
        boxes += Box3D(-2.4f, 1.1f, -3.2f, 0.9f, 1.6f, 1.1f, 0.15f, 0.16f, 0.18f, MaterialStyle.RUSTED_METAL)
        cols += ColliderBox(-2.9f, -1.9f, -3.8f, -2.6f)
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter12LevelRun(): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // LVL ! Long Crimson Corridor: x [-3..3], z [-48..5]
        addRoomShell(boxes, cols, -3f, 3f, -48f, 5f, 3.3f,
            floorMat = MaterialStyle.RED_CORRIDOR, floorRgb = Triple(0.28f, 0.08f, 0.08f),
            wallMat = MaterialStyle.RED_CORRIDOR, wallRgb = Triple(0.45f, 0.10f, 0.10f)
        )
        // Dodging pillars along the corridor
        val obstacleZ = listOf(-8f, -15f, -22f, -29f, -36f, -41f)
        obstacleZ.forEachIndexed { idx, z ->
            val x = if (idx % 2 == 0) -1.2f else 1.2f
            boxes += Box3D(x, 1.65f, z, 1.0f, 3.3f, 1.0f, 0.25f, 0.06f, 0.06f, MaterialStyle.CONCRETE)
            cols += ColliderBox(x - 0.55f, x + 0.55f, z - 0.55f, z + 0.55f)
        }
        // Glowing EXIT sign at the end of LVL !
        boxes += Box3D(0f, 2.55f, -47.7f, 1.8f, 0.55f, 0.1f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 3)
        boxes += Box3D(0f, 1.2f, -47.8f, 1.5f, 2.4f, 0.15f, 0.02f, 0.02f, 0.02f, MaterialStyle.BLACK_VOID)
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter12BlackRoom(doorOpen: Float): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Pitch-black room: x [-4.5..4.5], z [-10..4]
        addRoomShell(boxes, cols, -4.5f, 4.5f, -10f, 4f, 3.6f,
            floorMat = MaterialStyle.BLACK_VOID, floorRgb = Triple(0.03f, 0.03f, 0.04f),
            wallMat = MaterialStyle.BLACK_VOID, wallRgb = Triple(0.04f, 0.04f, 0.05f),
            northGapMinX = -1.2f, northGapMaxX = 1.2f
        )
        // Glowing EXIT ELEVATOR sign (slot 3) & Outer Doors
        boxes += Box3D(0f, 2.7f, -9.8f, 2.1f, 0.5f, 0.1f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 3)
        val slide = doorOpen * 1.15f
        boxes += Box3D(-0.55f - slide, 1.2f, -9.9f, 1.1f, 2.4f, 0.12f, 0.25f, 0.28f, 0.30f, MaterialStyle.STEEL_PANEL, emissive = 0.2f)
        boxes += Box3D(0.55f + slide, 1.2f, -9.9f, 1.1f, 2.4f, 0.12f, 0.25f, 0.28f, 0.30f, MaterialStyle.STEEL_PANEL, emissive = 0.2f)
        if (doorOpen < 0.7f) {
            cols += ColliderBox(-1.3f, 1.3f, -10.1f, -9.7f)
        }

        // Exit Elevator Cage ("LVL-0 to R")
        addRoomShell(boxes, cols, -1.4f, 1.4f, -12.8f, -10f, 2.9f,
            floorMat = MaterialStyle.STEEL_PANEL, floorRgb = Triple(0.14f, 0.16f, 0.18f),
            wallMat = MaterialStyle.STEEL_PANEL, wallRgb = Triple(0.20f, 0.22f, 0.25f),
            southGapMinX = -1.2f, southGapMaxX = 1.2f
        )
        // Inner Roof Elevator Screen (slot 2)
        boxes += Box3D(1.28f, 1.5f, -11.4f, 0.08f, 0.62f, 0.62f, 1f, 1f, 1f, MaterialStyle.GLOW_SCREEN, emissive = 1f, textureSlot = 2)
        ints += InteractableTarget("ch12_roof_elev_btn", 1.28f, 1.4f, -11.4f, 2.3f, "Roof Elevator (R)")
        return BuiltLevel(boxes, cols, ints)
    }

    private fun buildChapter13Ruins(): BuiltLevel {
        val boxes = mutableListOf<Box3D>()
        val cols = mutableListOf<ColliderBox>()
        val ints = mutableListOf<InteractableTarget>()

        // Open shattered Ruins courtyard (no ceiling, ash floor)
        boxes += Box3D(0f, -0.1f, -4f, 24f, 0.2f, 28f, 0.22f, 0.18f, 0.16f, MaterialStyle.RUINS_STONE)
        // Outer boundary walls (broken low ruins)
        cols += ColliderBox(-10f, -9.5f, -16f, 8f)
        cols += ColliderBox(9.5f, 10f, -16f, 8f)
        cols += ColliderBox(-10f, 10f, -16.5f, -16f)
        cols += ColliderBox(-10f, 10f, 7.5f, 8f)

        // Shattered concrete pillars & rubble
        val rubble = listOf(
            Triple(-4f, -3f, 2.8f),
            Triple(4.2f, -4.5f, 2.2f),
            Triple(-2.5f, -9f, 3.4f),
            Triple(3.2f, -11f, 1.9f),
            Triple(0f, -13.5f, 2.6f)
        )
        rubble.forEach { (x, z, h) ->
            boxes += Box3D(x, h / 2f, z, 1.1f, h, 1.1f, 0.30f, 0.25f, 0.22f, MaterialStyle.RUINS_STONE)
            cols += ColliderBox(x - 0.6f, x + 0.6f, z - 0.6f, z + 0.6f)
        }
        // Glowing self-destruct beacon at z = -12
        boxes += Box3D(0f, 0.8f, -11.5f, 0.8f, 1.6f, 0.8f, 0.95f, 0.15f, 0.15f, MaterialStyle.GLOW_SCREEN, emissive = 0.8f)
        return BuiltLevel(boxes, cols, ints)
    }

    private fun addRoomShell(
        boxes: MutableList<Box3D>,
        cols: MutableList<ColliderBox>,
        minX: Float,
        maxX: Float,
        minZ: Float,
        maxZ: Float,
        height: Float,
        floorMat: MaterialStyle,
        floorRgb: Triple<Float, Float, Float>,
        wallMat: MaterialStyle,
        wallRgb: Triple<Float, Float, Float>,
        northGapMinX: Float? = null,
        northGapMaxX: Float? = null,
        southGapMinX: Float? = null,
        southGapMaxX: Float? = null
    ) {
        val cx = (minX + maxX) / 2f
        val cz = (minZ + maxZ) / 2f
        val w = maxX - minX
        val d = maxZ - minZ

        // Floor & Ceiling
        boxes += Box3D(cx, -0.05f, cz, w, 0.1f, d, floorRgb.first, floorRgb.second, floorRgb.third, floorMat)
        boxes += Box3D(cx, height + 0.05f, cz, w, 0.1f, d, wallRgb.first * 0.6f, wallRgb.second * 0.6f, wallRgb.third * 0.6f, wallMat)

        // West & East walls
        boxes += Box3D(minX - 0.1f, height / 2f, cz, 0.2f, height, d, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
        boxes += Box3D(maxX + 0.1f, height / 2f, cz, 0.2f, height, d, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
        cols += ColliderBox(minX - 0.3f, minX + 0.05f, minZ, maxZ)
        cols += ColliderBox(maxX - 0.05f, maxX + 0.3f, minZ, maxZ)

        // North Wall (minZ) with optional doorway gap
        if (northGapMinX != null && northGapMaxX != null) {
            val lw = northGapMinX - minX
            if (lw > 0.05f) {
                boxes += Box3D(minX + lw / 2f, height / 2f, minZ - 0.1f, lw, height, 0.2f, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
                cols += ColliderBox(minX, northGapMinX, minZ - 0.3f, minZ + 0.05f)
            }
            val rw = maxX - northGapMaxX
            if (rw > 0.05f) {
                boxes += Box3D(northGapMaxX + rw / 2f, height / 2f, minZ - 0.1f, rw, height, 0.2f, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
                cols += ColliderBox(northGapMaxX, maxX, minZ - 0.3f, minZ + 0.05f)
            }
            val headerH = height - 2.4f
            if (headerH > 0.05f) {
                boxes += Box3D((northGapMinX + northGapMaxX) / 2f, 2.4f + headerH / 2f, minZ - 0.1f, northGapMaxX - northGapMinX, headerH, 0.2f, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
            }
        } else {
            boxes += Box3D(cx, height / 2f, minZ - 0.1f, w, height, 0.2f, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
            cols += ColliderBox(minX, maxX, minZ - 0.3f, minZ + 0.05f)
        }

        // South Wall (maxZ) with optional doorway gap
        if (southGapMinX != null && southGapMaxX != null) {
            val lw = southGapMinX - minX
            if (lw > 0.05f) {
                boxes += Box3D(minX + lw / 2f, height / 2f, maxZ + 0.1f, lw, height, 0.2f, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
                cols += ColliderBox(minX, southGapMinX, maxZ - 0.05f, maxZ + 0.3f)
            }
            val rw = maxX - southGapMaxX
            if (rw > 0.05f) {
                boxes += Box3D(southGapMaxX + rw / 2f, height / 2f, maxZ + 0.1f, rw, height, 0.2f, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
                cols += ColliderBox(southGapMaxX, maxX, maxZ - 0.05f, maxZ + 0.3f)
            }
            val headerH = height - 2.4f
            if (headerH > 0.05f) {
                boxes += Box3D((southGapMinX + southGapMaxX) / 2f, 2.4f + headerH / 2f, maxZ + 0.1f, southGapMaxX - southGapMinX, headerH, 0.2f, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
            }
        } else {
            boxes += Box3D(cx, height / 2f, maxZ + 0.1f, w, height, 0.2f, wallRgb.first, wallRgb.second, wallRgb.third, wallMat)
            cols += ColliderBox(minX, maxX, maxZ - 0.05f, maxZ + 0.3f)
        }
    }
}
