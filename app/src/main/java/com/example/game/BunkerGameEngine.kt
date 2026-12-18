package com.example.game

import com.example.audio.HorrorSoundEngine
import com.example.data.ChapterOutcome
import com.example.data.GameHudState
import com.example.data.GameLanguage
import com.example.data.GameStrings
import com.example.data.PlayerControlInput
import com.example.engine3d.ColliderBox
import com.example.engine3d.InteractableTarget
import com.example.engine3d.PrimaryScreenMode
import com.example.engine3d.SceneRenderState
import com.example.engine3d.ScreenTextureSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class BunkerGameEngine(
    private val soundEngine: HorrorSoundEngine
) {
    private val _hudState = MutableStateFlow(GameHudState())
    val hudState: StateFlow<GameHudState> = _hudState.asStateFlow()

    @Volatile
    private var language: GameLanguage = GameLanguage.ENGLISH

    @Volatile
    private var controlInput = PlayerControlInput()

    @Volatile
    private var renderState = SceneRenderState()

    @Volatile
    private var screenSnapshot = ScreenTextureSnapshot()

    fun getRenderStateSnapshot(): SceneRenderState = renderState

    fun getScreenTextureSnapshot(): ScreenTextureSnapshot = screenSnapshot

    // Player state
    private var playerX = 0f
    private var playerZ = 3.5f
    private var playerYaw = 0f
    private var playerPitch = 0f
    private var flashlightOn = false

    // Chapter progression internals
    private var currentChapter = 1
    private var chapterTime = 0f
    private var doorOpenProgress = 0f
    private var secondaryProgress = 0f
    private var isPaused = false
    private var outcome = ChapterOutcome.NONE

    // Chapter-specific state machines
    private var ch1Stage = 0 // 0=wakeup, 1=horror, 2=lines, 3=black, 4=nuclear_alert, 5=door_open, 6=in_elevator_descend, 7=crashed
    private var ch1ElevTimer = 0f
    private var ch1ElevLevel = 10
    private var ch1Lvl7FlashTimer = 0f
    private var ch1Lvl5Spoken = false

    private var ch2PowerPercent = 0
    private var ch2PushCooldown = 0f

    private var ch3Stage = 0 // 0=explore, 1=monster_alert, 2=bsod, 3=restart, 4=err404
    private var ch3StageTimer = 0f

    private var ch4RelayDone = false
    private var ch5Valves = 0
    private var ch5V1Done = false
    private var ch5V2Done = false
    private var ch6HasKeycard = false
    private var ch7Breakers = 0
    private var ch7B1Done = false
    private var ch7B2Done = false
    private var ch8OverrideDone = false

    private var ch9Descending = false
    private var ch9Timer = 0f
    private var ch9Level = 1

    private var ch10Stage = 0 // 0=approaching, 1=kernel_panic_emerge, 2=died
    private var ch10Timer = 0f

    private var ch11Timer = 3.0f
    private var ch11Overriding = false

    private var ch12InBlackRoom = false
    private var ch12ElevStage = 0 // 0=black_room_open, 1=climbing, 2=power_lost_lvl9, 3=falling_to_0, 4=done
    private var ch12ElevTimer = 0f
    private var ch12Level = 0

    private var ch13Stage = 0 // 0=explore, 1=countdown, 2=exploded
    private var ch13Timer = 0f

    // Monster state
    private var monsterVisible = false
    private var monsterX = 0f
    private var monsterZ = 10f
    private var monsterScale = 1f

    // Cached level geometry
    private var cachedBuilt: BuiltLevel = ChapterGeometryBuilder.buildChapter(1, 0f, 0f, false)
    private var lastDoorForGeo = -1f
    private var lastSecForGeo = -1f
    private var lastBlackForGeo = false

    private val lock = Any()

    fun setLanguage(lang: GameLanguage) {
        language = lang
        soundEngine.setLanguage(lang)
    }

    fun setPaused(paused: Boolean) {
        synchronized(lock) {
            isPaused = paused
            if (paused) {
                soundEngine.stopAllLoops()
            } else if (currentChapter == 12 && outcome == ChapterOutcome.NONE) {
                soundEngine.startLevelRunMusic()
            }
            _hudState.value = _hudState.value.copy(isPaused = paused)
        }
    }

    fun updateInput(input: PlayerControlInput) {
        controlInput = input
    }

    fun addLookDelta(dYaw: Float, dPitch: Float) {
        synchronized(lock) {
            if (isPaused || outcome != ChapterOutcome.NONE) return
            playerYaw = (playerYaw + dYaw) % 360f
            playerPitch = (playerPitch + dPitch).coerceIn(-65f, 65f)
        }
    }

    fun toggleFlashlight() {
        synchronized(lock) {
            if (currentChapter < 3) return
            flashlightOn = !flashlightOn
            soundEngine.playFlashlightClick()
        }
    }

    fun pushPowerDown() {
        synchronized(lock) {
            if (currentChapter != 2 || outcome != ChapterOutcome.NONE) return
            if (ch2PowerPercent >= 100) return
            if (ch2PushCooldown > 0f) return
            ch2PushCooldown = 0.08f
            ch2PowerPercent = (ch2PowerPercent + 10).coerceAtMost(100)
            secondaryProgress = ch2PowerPercent.toFloat()
            soundEngine.playPowerPump(ch2PowerPercent)
            if (ch2PowerPercent >= 100) {
                soundEngine.playDoorSlide()
            }
        }
    }

    fun triggerInteract() {
        synchronized(lock) {
            if (isPaused || outcome != ChapterOutcome.NONE) return
            val target = findNearestInteractable() ?: return
            handleInteract(target.id)
        }
    }

    fun startChapter(chapter: Int) {
        synchronized(lock) {
            soundEngine.stopAllLoops()
            soundEngine.stopSpeech()
            currentChapter = chapter.coerceIn(1, 13)
            chapterTime = 0f
            doorOpenProgress = 0f
            secondaryProgress = 0f
            isPaused = false
            outcome = ChapterOutcome.NONE
            flashlightOn = false
            monsterVisible = false
            monsterScale = 1f
            playerPitch = 0f

            // Reset chapter variables
            ch1Stage = 0; ch1ElevTimer = 0f; ch1ElevLevel = 10; ch1Lvl7FlashTimer = 0f; ch1Lvl5Spoken = false
            ch2PowerPercent = 0; ch2PushCooldown = 0f
            ch3Stage = 0; ch3StageTimer = 0f
            ch4RelayDone = false
            ch5Valves = 0; ch5V1Done = false; ch5V2Done = false
            ch6HasKeycard = false
            ch7Breakers = 0; ch7B1Done = false; ch7B2Done = false
            ch8OverrideDone = false
            ch9Descending = false; ch9Timer = 0f; ch9Level = 1
            ch10Stage = 0; ch10Timer = 0f
            ch11Timer = 3.0f; ch11Overriding = false
            ch12InBlackRoom = false; ch12ElevStage = 0; ch12ElevTimer = 0f; ch12Level = 0
            ch13Stage = 0; ch13Timer = 0f

            when (currentChapter) {
                1 -> {
                    playerX = 0f; playerZ = 2.8f; playerYaw = 0f
                    soundEngine.playWakeUpDrone()
                }
                2 -> {
                    playerX = 0f; playerZ = 2.6f; playerYaw = 0f
                }
                3 -> {
                    playerX = 0f; playerZ = 2.5f; playerYaw = 0f
                    flashlightOn = true
                }
                4 -> {
                    playerX = 0f; playerZ = 2.5f; playerYaw = 0f
                    flashlightOn = true
                    monsterVisible = true; monsterX = -1.8f; monsterZ = -14f
                }
                5 -> {
                    playerX = 0f; playerZ = 2.5f; playerYaw = 0f
                    flashlightOn = true
                }
                6 -> {
                    playerX = 0f; playerZ = 2.5f; playerYaw = 0f
                    flashlightOn = true
                    monsterVisible = true; monsterX = 0f; monsterZ = -13f
                }
                7 -> {
                    playerX = 0f; playerZ = 2.5f; playerYaw = 0f
                    flashlightOn = true
                }
                8 -> {
                    playerX = 0f; playerZ = 2.5f; playerYaw = 0f
                    flashlightOn = true
                }
                9 -> {
                    playerX = 0f; playerZ = 0f; playerYaw = 90f
                    flashlightOn = true
                }
                10 -> {
                    playerX = 0f; playerZ = 2.2f; playerYaw = 0f
                    soundEngine.playHorrorFilmCue()
                }
                11 -> {
                    playerX = 0f; playerZ = 1.8f; playerYaw = 0f
                    soundEngine.playBsodGlitch()
                }
                12 -> {
                    playerX = 0f; playerZ = 1.2f; playerYaw = 0f
                    monsterVisible = true; monsterX = 0f; monsterZ = 4.4f; monsterScale = 1.15f
                    soundEngine.startLevelRunMusic()
                }
                13 -> {
                    playerX = 0f; playerZ = 4.5f; playerYaw = 0f
                }
            }

            rebuildGeo(force = true)
            updateRenderAndHud(0f)
        }
    }

    fun stepFrame(dtSec: Float) {
        synchronized(lock) {
            if (isPaused || outcome != ChapterOutcome.NONE) return
            chapterTime += dtSec
            if (ch2PushCooldown > 0f) ch2PushCooldown = (ch2PushCooldown - dtSec).coerceAtLeast(0f)

            // Apply look delta from input
            if (abs(controlInput.lookDeltaYaw) > 0.001f || abs(controlInput.lookDeltaPitch) > 0.001f) {
                playerYaw = (playerYaw + controlInput.lookDeltaYaw) % 360f
                playerPitch = (playerPitch + controlInput.lookDeltaPitch).coerceIn(-65f, 65f)
            }

            // Allow movement unless frozen inside wake-up or elevator crash
            val canMove = when (currentChapter) {
                1 -> ch1Stage >= 1 && ch1Stage < 6
                9 -> !ch9Descending
                12 -> !ch12InBlackRoom || ch12ElevStage == 0
                else -> true
            }

            if (canMove) {
                val baseSpeed = if (currentChapter == 12 && !ch12InBlackRoom) 4.1f else 4.2f
                val speed = if (controlInput.sprinting) baseSpeed * 1.95f else baseSpeed
                val yawRad = Math.toRadians(playerYaw.toDouble())
                val fwdX = sin(yawRad).toFloat()
                val fwdZ = -cos(yawRad).toFloat()
                val rightX = cos(yawRad).toFloat()
                val rightZ = sin(yawRad).toFloat()

                val vx = (fwdX * controlInput.moveY + rightX * controlInput.moveX) * speed * dtSec
                val vz = (fwdZ * controlInput.moveY + rightZ * controlInput.moveX) * speed * dtSec
                moveWithCollision(vx, vz)
            }

            stepChapterLogic(dtSec)
            rebuildGeo(force = false)
            updateRenderAndHud(dtSec)
        }
    }

    private fun moveWithCollision(dx: Float, dz: Float) {
        val r = 0.36f
        val nextX = playerX + dx
        if (!collides(nextX, playerZ, r, cachedBuilt.colliders)) {
            playerX = nextX
        }
        val nextZ = playerZ + dz
        if (!collides(playerX, nextZ, r, cachedBuilt.colliders)) {
            playerZ = nextZ
        }
    }

    private fun collides(x: Float, z: Float, r: Float, colliders: List<ColliderBox>): Boolean {
        for (c in colliders) {
            if (x + r > c.minX && x - r < c.maxX && z + r > c.minZ && z - r < c.maxZ) {
                return true
            }
        }
        return false
    }

    private fun stepChapterLogic(dt: Float) {
        val s = GameStrings.get(language)
        when (currentChapter) {
            1 -> {
                when (ch1Stage) {
                    0 -> if (chapterTime >= 3.0f) {
                        ch1Stage = 1
                        soundEngine.playHorrorFilmCue()
                    }
                    1 -> if (chapterTime >= 6.0f) {
                        ch1Stage = 2
                        soundEngine.playTvStatic(2.0f)
                    }
                    2 -> if (chapterTime >= 8.0f) {
                        ch1Stage = 3
                    }
                    3 -> if (chapterTime >= 11.0f) {
                        ch1Stage = 4
                        soundEngine.startNuclearSiren()
                    }
                    4 -> {
                        // Waiting for player to activate evac button
                    }
                    5 -> {
                        doorOpenProgress = (doorOpenProgress + dt * 1.4f).coerceAtMost(1f)
                    }
                    6 -> {
                        // Doors close, elevator descends LVL-10 -> LVL-0
                        doorOpenProgress = (doorOpenProgress - dt * 1.8f).coerceAtLeast(0f)
                        ch1ElevTimer += dt
                        if (ch1ElevLevel == 7) {
                            ch1Lvl7FlashTimer += dt
                        }
                        if (ch1ElevLevel == 5 && !ch1Lvl5Spoken) {
                            ch1Lvl5Spoken = true
                            soundEngine.speak(s.ch1Lvl5VoiceWarning, pitch = 0.8f, rate = 0.95f)
                        }
                        val stepDur = if (ch1ElevLevel == 7) 1.55f else if (ch1ElevLevel == 5) 2.9f else 1.0f
                        if (ch1ElevTimer >= stepDur) {
                            ch1ElevTimer = 0f
                            if (ch1ElevLevel > 0) {
                                ch1ElevLevel--
                                ch1Lvl7FlashTimer = 0f
                                if (ch1ElevLevel != 5 && ch1ElevLevel > 0) {
                                    soundEngine.playElevatorDing(high = true)
                                }
                            } else {
                                // Crash at LVL-0!
                                ch1Stage = 7
                                soundEngine.stopAllLoops()
                                soundEngine.playElevatorCrash()
                                outcome = ChapterOutcome.CHAPTER_1_COMPLETE
                            }
                        }
                    }
                }
            }
            2 -> {
                if (ch2PowerPercent >= 100) {
                    doorOpenProgress = (doorOpenProgress + dt * 1.2f).coerceAtMost(1f)
                }
                if (playerZ < -12.4f && doorOpenProgress > 0.8f) {
                    outcome = ChapterOutcome.CHAPTER_COMPLETE
                }
            }
            3 -> {
                when (ch3Stage) {
                    0 -> if (chapterTime >= 3.0f) {
                        ch3Stage = 1
                        ch3StageTimer = 0f
                        soundEngine.playMonsterRoar()
                        soundEngine.speak(
                            "${s.ch3MonsterAlertHeader}. ${s.ch3MonsterAlertBody1}. ${s.ch3MonsterAlertBody2}",
                            pitch = 0.78f
                        )
                    }
                    1 -> {
                        ch3StageTimer += dt
                        if (ch3StageTimer >= 4.4f) {
                            ch3Stage = 2
                            ch3StageTimer = 0f
                            soundEngine.playBsodGlitch()
                        }
                    }
                    2 -> {
                        ch3StageTimer += dt
                        if (ch3StageTimer >= 2.6f) {
                            ch3Stage = 3
                            ch3StageTimer = 0f
                        }
                    }
                    3 -> {
                        ch3StageTimer += dt
                        if (ch3StageTimer >= 1.6f) {
                            ch3Stage = 4
                            ch3StageTimer = 0f
                            soundEngine.playBsodGlitch()
                            soundEngine.startNuclearSiren()
                        }
                    }
                    4 -> {
                        doorOpenProgress = (doorOpenProgress + dt * 1.2f).coerceAtMost(1f)
                        if (playerZ < -15.3f && doorOpenProgress > 0.7f) {
                            soundEngine.stopAllLoops()
                            outcome = ChapterOutcome.CHAPTER_COMPLETE
                        }
                    }
                }
            }
            4 -> {
                if (ch4RelayDone) {
                    doorOpenProgress = (doorOpenProgress + dt * 1.5f).coerceAtMost(1f)
                    // Monster slowly stalks closer
                    monsterZ += dt * 1.25f
                }
            }
            5 -> {
                if (ch5Valves >= 2) {
                    doorOpenProgress = (doorOpenProgress + dt * 1.5f).coerceAtMost(1f)
                }
            }
            6 -> {
                if (ch6HasKeycard) {
                    doorOpenProgress = (doorOpenProgress + dt * 1.5f).coerceAtMost(1f)
                }
                // Monster subtly creeps closer in fog
                if (monsterZ < -7.5f) {
                    monsterZ += dt * 0.35f
                }
            }
            7 -> {
                if (ch7Breakers >= 2) {
                    doorOpenProgress = (doorOpenProgress + dt * 1.5f).coerceAtMost(1f)
                }
            }
            8 -> {
                if (ch8OverrideDone) {
                    doorOpenProgress = (doorOpenProgress + dt * 1.5f).coerceAtMost(1f)
                }
            }
            9 -> {
                if (ch9Descending) {
                    ch9Timer += dt
                    val newLvl = 1 + (ch9Timer / 0.9f).toInt()
                    if (newLvl != ch9Level && newLvl <= 5) {
                        ch9Level = newLvl
                        soundEngine.playElevatorDing(high = false)
                    }
                    if (ch9Timer >= 4.6f) {
                        soundEngine.stopAllLoops()
                        soundEngine.playElevatorCrash()
                        outcome = ChapterOutcome.CHAPTER_COMPLETE
                    }
                }
            }
            10 -> {
                when (ch10Stage) {
                    0 -> {
                        ch10Timer += dt
                        if (ch10Timer >= 4.2f) {
                            ch10Stage = 1
                            ch10Timer = 0f
                            monsterVisible = true
                            monsterX = 0f
                            monsterZ = -13.0f
                            monsterScale = 1.25f
                            soundEngine.playBsodGlitch()
                            soundEngine.playMonsterRoar()
                        }
                    }
                    1 -> {
                        ch10Timer += dt
                        // Monster steps out of the cinema screen and rushes player
                        val dz = playerZ - monsterZ
                        val dx = playerX - monsterX
                        val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                        monsterX += (dx / dist) * 5.8f * dt
                        monsterZ += (dz / dist) * 5.8f * dt
                        if (dist < 1.35f) {
                            ch10Stage = 2
                            soundEngine.playMonsterRoar()
                            outcome = ChapterOutcome.CHAPTER_10_DIED
                        }
                    }
                }
            }
            11 -> {
                ch11Timer = (ch11Timer - dt).coerceAtLeast(0f)
                if (ch11Timer <= 0f) {
                    soundEngine.stopAllLoops()
                    soundEngine.playExplosion()
                    outcome = ChapterOutcome.CHAPTER_11_DIED
                }
            }
            12 -> {
                if (!ch12InBlackRoom) {
                    // Chase in LVL ! corridor
                    val dz = playerZ - monsterZ
                    val dx = playerX - monsterX
                    val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                    val monsterSpeed = 5.6f
                    monsterX += (dx / dist) * monsterSpeed * dt
                    monsterZ += (dz / dist) * monsterSpeed * dt
                    if (dist < 1.15f) {
                        soundEngine.stopAllLoops()
                        soundEngine.playMonsterRoar()
                        outcome = ChapterOutcome.CHAPTER_12_CAUGHT
                    } else if (playerZ < -45.8f) {
                        // Entered Black Room!
                        ch12InBlackRoom = true
                        monsterVisible = false
                        playerX = 0f; playerZ = 2.5f; playerYaw = 0f
                        doorOpenProgress = 1f
                        soundEngine.playDoorSlide()
                    }
                } else {
                    when (ch12ElevStage) {
                        0 -> {
                            // Waiting in Black Room to press Roof Elevator button
                        }
                        1 -> {
                            // Climbing LVL-0 -> LVL-9
                            doorOpenProgress = (doorOpenProgress - dt * 1.8f).coerceAtLeast(0f)
                            ch12ElevTimer += dt
                            if (ch12ElevTimer >= 0.45f) {
                                ch12ElevTimer = 0f
                                if (ch12Level < 9) {
                                    ch12Level++
                                    soundEngine.playElevatorDing(high = true)
                                } else {
                                    // At LVL-9: Power cuts out! Elevator stops!
                                    ch12ElevStage = 2
                                    ch12ElevTimer = 0f
                                    soundEngine.stopElevatorRumble()
                                    soundEngine.playBsodGlitch()
                                }
                            }
                        }
                        2 -> {
                            // Power dead at LVL-9 for 2.3s, then music drops & elevator falls back to 0!
                            ch12ElevTimer += dt
                            if (ch12ElevTimer >= 2.3f) {
                                ch12ElevStage = 3
                                ch12ElevTimer = 0f
                                soundEngine.setMusicPitchMultiplier(0.74f)
                                soundEngine.startElevatorRumble()
                            }
                        }
                        3 -> {
                            // Song drops a little more, display resets LVL-9 down to 0
                            ch12ElevTimer += dt
                            if (ch12ElevTimer >= 0.36f) {
                                ch12ElevTimer = 0f
                                if (ch12Level > 0) {
                                    ch12Level--
                                    soundEngine.setMusicPitchMultiplier(0.62f + ch12Level * 0.015f)
                                } else {
                                    ch12ElevStage = 4
                                    soundEngine.stopAllLoops()
                                    soundEngine.playElevatorCrash()
                                    outcome = ChapterOutcome.CHAPTER_12_ROOF_CINEMATIC
                                }
                            }
                        }
                    }
                }
            }
            13 -> {
                when (ch13Stage) {
                    0 -> if (chapterTime >= 2.4f) {
                        ch13Stage = 1
                        ch13Timer = 3.2f
                        soundEngine.startNuclearSiren()
                        soundEngine.speak(
                            "${s.ch13SelfDestructVoice} ${s.ch13ThreeSecondsLeft}",
                            pitch = 0.82f,
                            rate = 1.0f
                        )
                    }
                    1 -> {
                        ch13Timer = (ch13Timer - dt).coerceAtLeast(0f)
                        if (ch13Timer <= 0f) {
                            ch13Stage = 2
                            soundEngine.stopAllLoops()
                            soundEngine.playExplosion()
                            outcome = ChapterOutcome.CHAPTER_13_GAME_END
                        }
                    }
                }
            }
        }
    }

    private fun handleInteract(id: String) {
        when (id) {
            "ch1_evac_btn" -> {
                if (ch1Stage == 4) {
                    ch1Stage = 5
                    soundEngine.playButtonClick()
                    soundEngine.playDoorSlide()
                }
            }
            "ch1_inner_btn" -> {
                if (ch1Stage == 5 && playerZ < -9.0f) {
                    ch1Stage = 6
                    ch1ElevLevel = 10
                    ch1ElevTimer = 0f
                    soundEngine.playButtonClick()
                    soundEngine.playDoorSlide()
                    soundEngine.stopNuclearSiren()
                    soundEngine.startElevatorRumble()
                }
            }
            "ch2_generator" -> pushPowerDown()
            "ch4_relay" -> {
                if (!ch4RelayDone) {
                    ch4RelayDone = true
                    soundEngine.playButtonClick()
                    soundEngine.playDoorSlide()
                }
            }
            "ch4_board" -> {
                if (ch4RelayDone) {
                    soundEngine.playDoorSlide()
                    outcome = ChapterOutcome.CHAPTER_COMPLETE
                }
            }
            "ch5_valve1" -> if (!ch5V1Done) {
                ch5V1Done = true; ch5Valves++; soundEngine.playButtonClick()
                if (ch5Valves >= 2) soundEngine.playDoorSlide()
            }
            "ch5_valve2" -> if (!ch5V2Done) {
                ch5V2Done = true; ch5Valves++; soundEngine.playButtonClick()
                if (ch5Valves >= 2) soundEngine.playDoorSlide()
            }
            "ch5_hatch" -> if (ch5Valves >= 2) {
                soundEngine.playDoorSlide()
                outcome = ChapterOutcome.CHAPTER_COMPLETE
            }
            "ch6_keycard" -> if (!ch6HasKeycard) {
                ch6HasKeycard = true; soundEngine.playButtonClick(); soundEngine.playDoorSlide()
            }
            "ch6_airlock" -> if (ch6HasKeycard) {
                soundEngine.playDoorSlide()
                outcome = ChapterOutcome.CHAPTER_COMPLETE
            }
            "ch7_breaker1" -> if (!ch7B1Done) {
                ch7B1Done = true; ch7Breakers++; soundEngine.playButtonClick()
                if (ch7Breakers >= 2) soundEngine.playDoorSlide()
            }
            "ch7_breaker2" -> if (!ch7B2Done) {
                ch7B2Done = true; ch7Breakers++; soundEngine.playButtonClick()
                if (ch7Breakers >= 2) soundEngine.playDoorSlide()
            }
            "ch7_exit" -> if (ch7Breakers >= 2) {
                soundEngine.playDoorSlide()
                outcome = ChapterOutcome.CHAPTER_COMPLETE
            }
            "ch8_override" -> if (!ch8OverrideDone) {
                ch8OverrideDone = true; soundEngine.playButtonClick(); soundEngine.playDoorSlide()
            }
            "ch8_lift" -> if (ch8OverrideDone) {
                soundEngine.playDoorSlide()
                outcome = ChapterOutcome.CHAPTER_COMPLETE
            }
            "ch9_lift_btn" -> if (!ch9Descending) {
                ch9Descending = true
                ch9Timer = 0f
                soundEngine.playButtonClick()
                soundEngine.startElevatorRumble()
            }
            "ch11_bsod_pc" -> if (!ch11Overriding) {
                ch11Overriding = true
                soundEngine.playBsodGlitch()
            }
            "ch12_roof_elev_btn" -> {
                if (ch12InBlackRoom && ch12ElevStage == 0 && playerZ < -9.9f) {
                    ch12ElevStage = 1
                    ch12ElevTimer = 0f
                    ch12Level = 0
                    soundEngine.playButtonClick()
                    soundEngine.playDoorSlide()
                    soundEngine.startElevatorRumble()
                }
            }
        }
    }

    private fun findNearestInteractable(): InteractableTarget? {
        var best: InteractableTarget? = null
        var bestDist = Float.MAX_VALUE
        for (item in cachedBuilt.interactables) {
            val d = hypot(item.x - playerX, item.z - playerZ)
            if (d <= item.radius && d < bestDist) {
                bestDist = d
                best = item
            }
        }
        return best
    }

    private fun rebuildGeo(force: Boolean) {
        if (force ||
            abs(doorOpenProgress - lastDoorForGeo) > 0.02f ||
            abs(secondaryProgress - lastSecForGeo) > 0.5f ||
            ch12InBlackRoom != lastBlackForGeo
        ) {
            cachedBuilt = ChapterGeometryBuilder.buildChapter(
                currentChapter,
                doorOpenProgress,
                secondaryProgress,
                ch12InBlackRoom
            )
            lastDoorForGeo = doorOpenProgress
            lastSecForGeo = secondaryProgress
            lastBlackForGeo = ch12InBlackRoom
        }
    }

    private fun updateRenderAndHud(dt: Float) {
        val s = GameStrings.get(language)
        val nearest = findNearestInteractable()

        var primaryMode = PrimaryScreenMode.NONE
        var primaryArgInt = 0
        var primaryArgFloat = 0f
        var outerDoorText = s.ch1ElevatorEmergencyOuter
        var outerDoorEmergency = false
        var innerElevText = ""
        var innerElevBlack = false
        var innerElevRed = false
        var signText = "EXIT"
        var signRed = false

        var ambR = 0.25f; var ambG = 0.25f; var ambB = 0.28f
        var fogR = 0.03f; var fogG = 0.03f; var fogB = 0.04f
        var fogDensity = 0.06f
        var redPulse = 0f
        var shake = 0f
        var wakeFade = 0f
        var flashWhite = 0f

        var obj = ""
        var sub = ""

        when (currentChapter) {
            1 -> {
                ambR = 0.36f; ambG = 0.33f; ambB = 0.30f
                fogR = 0.04f; fogG = 0.04f; fogB = 0.05f
                fogDensity = 0.04f
                outerDoorEmergency = ch1Stage >= 4
                when (ch1Stage) {
                    0 -> {
                        wakeFade = (1f - (chapterTime / 3.0f)).coerceIn(0f, 1f)
                        obj = s.ch1WakeUp
                        primaryMode = PrimaryScreenMode.CH1_BLACK
                    }
                    1 -> {
                        obj = s.ch1WatchTv
                        primaryMode = PrimaryScreenMode.CH1_HORROR_FILM
                    }
                    2 -> {
                        obj = s.ch1WatchTv
                        primaryMode = PrimaryScreenMode.CH1_GREEN_WHITE_LINES
                    }
                    3 -> {
                        obj = s.ch1WatchTv
                        primaryMode = PrimaryScreenMode.CH1_BLACK
                    }
                    4 -> {
                        obj = s.ch1ObjActivateButton
                        sub = s.ch1NuclearAlert
                        primaryMode = PrimaryScreenMode.CH1_NUCLEAR_ALERT
                        redPulse = (sin(chapterTime * 7f) * 0.5f + 0.5f)
                    }
                    5 -> {
                        obj = if (playerZ > -9.0f) s.ch1ObjGoToElevator else s.ch1ObjPressInnerButton
                        primaryMode = PrimaryScreenMode.CH1_NUCLEAR_ALERT
                        innerElevText = "LVL-10"
                        redPulse = (sin(chapterTime * 7f) * 0.5f + 0.5f) * 0.6f
                    }
                    6 -> {
                        obj = s.ch1ObjPressInnerButton
                        primaryMode = PrimaryScreenMode.CH1_NUCLEAR_ALERT
                        shake = if (ch1ElevLevel <= 4) 0.55f else 0.12f
                        if (ch1ElevLevel == 7) {
                            // Flash black 3 times at LVL-7
                            val blinkIdx = (ch1Lvl7FlashTimer / 0.22f).toInt()
                            innerElevBlack = (blinkIdx < 6 && blinkIdx % 2 == 0)
                            innerElevText = "LVL-7"
                        } else if (ch1ElevLevel == 5) {
                            // Nothing at screen, voice warns
                            innerElevBlack = true
                            sub = s.ch1Lvl5VoiceWarning
                        } else {
                            innerElevText = "LVL-$ch1ElevLevel"
                        }
                        if (ch1ElevLevel <= 5) {
                            ambR = 0.08f; ambG = 0.08f; ambB = 0.10f
                        }
                    }
                    7 -> {
                        innerElevBlack = true
                        shake = 1.0f
                    }
                }
            }
            2 -> {
                val pFrac = ch2PowerPercent / 100f
                ambR = 0.10f + pFrac * 0.28f; ambG = 0.11f + pFrac * 0.28f; ambB = 0.10f + pFrac * 0.22f
                fogDensity = 0.08f - pFrac * 0.04f
                primaryMode = PrimaryScreenMode.CH2_POWER_CONSOLE
                primaryArgInt = ch2PowerPercent
                obj = when {
                    ch2PowerPercent >= 100 -> s.ch2ObjEnterBunker
                    playerZ > -3.5f -> s.ch2ObjFindGenerator
                    else -> s.ch2ObjPushDownPower
                }
                sub = String.format(s.ch2PowerLevelFmt, ch2PowerPercent)
            }
            3 -> {
                ambR = 0.08f; ambG = 0.09f; ambB = 0.11f
                fogDensity = 0.09f
                signText = "TRAIN STATION"
                when (ch3Stage) {
                    0 -> {
                        primaryMode = PrimaryScreenMode.CH3_BUNKER_IDLE
                        obj = s.ch3ObjExploreBunker
                    }
                    1 -> {
                        primaryMode = PrimaryScreenMode.CH3_MONSTER_ALERT
                        obj = s.ch3ObjEvacuateTrain
                        redPulse = (sin(chapterTime * 9f) * 0.5f + 0.5f)
                    }
                    2 -> {
                        primaryMode = PrimaryScreenMode.CH3_BSOD
                        primaryArgInt = ((ch3StageTimer / 2.6f) * 50f).toInt().coerceIn(0, 50)
                        obj = s.ch3ObjUseFlashlight
                    }
                    3 -> {
                        primaryMode = PrimaryScreenMode.CH3_SERVER_RESTART
                        obj = s.ch3ServerRestart
                    }
                    4 -> {
                        primaryMode = PrimaryScreenMode.CH3_SERVER_ERROR_404
                        obj = s.ch3ObjEvacuateTrain
                        signRed = true
                        redPulse = (sin(chapterTime * 8f) * 0.5f + 0.5f) * 0.7f
                    }
                }
            }
            4 -> {
                ambR = 0.09f; ambG = 0.10f; ambB = 0.13f; fogDensity = 0.08f
                primaryMode = PrimaryScreenMode.CH4_TRAIN_PANEL
                primaryArgInt = if (ch4RelayDone) 100 else 0
                signText = "METRO"
                obj = if (!ch4RelayDone) s.ch4ObjStartTrain else s.ch4ObjBoardTrain
            }
            5 -> {
                ambR = 0.10f; ambG = 0.12f; ambB = 0.10f; fogDensity = 0.08f
                primaryMode = PrimaryScreenMode.CH5_VALVE_PANEL
                primaryArgInt = ch5Valves * 50
                signText = "HATCH"
                obj = if (ch5Valves < 2) String.format(s.ch5ObjValves, ch5Valves) else s.ch5ObjExitHatch
            }
            6 -> {
                ambR = 0.08f; ambG = 0.14f; ambB = 0.22f
                fogR = 0.02f; fogG = 0.05f; fogB = 0.09f; fogDensity = 0.08f
                primaryMode = PrimaryScreenMode.CH6_CRYO_TERMINAL
                primaryArgInt = if (ch6HasKeycard) 100 else 0
                signText = "AIRLOCK"
                obj = if (!ch6HasKeycard) s.ch6ObjKeycard else s.ch6ObjAirlock
            }
            7 -> {
                ambR = 0.22f; ambG = 0.10f; ambB = 0.06f
                fogR = 0.08f; fogG = 0.02f; fogB = 0.01f; fogDensity = 0.06f
                primaryMode = PrimaryScreenMode.CH7_REACTOR_CONSOLE
                primaryArgInt = ch7Breakers * 50
                signText = "SECTOR 8"
                obj = if (ch7Breakers < 2) String.format(s.ch7ObjBreakers, ch7Breakers) else s.ch7ObjCrossBridge
            }
            8 -> {
                ambR = 0.10f; ambG = 0.11f; ambB = 0.13f; fogDensity = 0.07f
                primaryMode = PrimaryScreenMode.CH8_CCTV_WALL
                primaryArgInt = if (ch8OverrideDone) 100 else 0
                signText = "LIFT"
                obj = if (!ch8OverrideDone) s.ch8ObjOverride else s.ch8ObjEnterLift
            }
            9 -> {
                ambR = 0.12f; ambG = 0.10f; ambB = 0.10f; fogDensity = 0.08f
                innerElevText = "B-${ch9Level}"
                innerElevRed = ch9Descending
                shake = if (ch9Descending) (0.25f + ch9Timer * 0.18f) else 0f
                redPulse = if (ch9Descending) (sin(chapterTime * 10f) * 0.5f + 0.5f) else 0f
                obj = if (!ch9Descending) s.ch9ObjActivateLift else s.ch9LiftDescending
                if (ch9Timer > 3.5f) sub = s.ch9LiftCrash
            }
            10 -> {
                ambR = 0.18f; ambG = 0.05f; ambB = 0.07f
                fogR = 0.04f; fogG = 0.01f; fogB = 0.02f; fogDensity = 0.05f
                if (ch10Stage == 0) {
                    primaryMode = PrimaryScreenMode.CH10_CINEMA_MOVIE
                    primaryArgFloat = (ch10Timer / 4.2f).coerceIn(0f, 1f)
                    obj = s.ch10ObjWatchScreen
                } else {
                    primaryMode = PrimaryScreenMode.CH10_CINEMA_KERNEL_PANIC
                    obj = s.ch10MonsterOutOfMovie
                    redPulse = 0.9f
                    shake = 0.65f
                }
            }
            11 -> {
                ambR = 0.16f; ambG = 0.14f; ambB = 0.18f
                fogR = 0.06f; fogG = 0.02f; fogB = 0.02f; fogDensity = 0.06f
                primaryMode = PrimaryScreenMode.CH11_BSOD_COMPUTER
                val secLeft = kotlin.math.ceil(ch11Timer).toInt().coerceIn(0, 3)
                primaryArgInt = secLeft
                shake = 0.85f
                redPulse = (sin(chapterTime * 12f) * 0.5f + 0.5f)
                obj = s.ch11ObjOverrideComputer
                sub = "${s.ch11ThreeMinNeeded} (${String.format(s.ch11ThreeSecLeftFmt, secLeft)})"
            }
            12 -> {
                if (!ch12InBlackRoom) {
                    ambR = 0.30f; ambG = 0.06f; ambB = 0.06f
                    fogR = 0.14f; fogG = 0.01f; fogB = 0.01f; fogDensity = 0.055f
                    redPulse = (sin(chapterTime * 11f) * 0.5f + 0.5f) * 0.9f
                    signText = "EXIT"
                    signRed = false
                    obj = s.ch12ObjRunForLife
                    sub = s.ch12ShiftToRun
                } else {
                    ambR = 0.02f; ambG = 0.02f; ambB = 0.03f
                    fogR = 0f; fogG = 0f; fogB = 0f; fogDensity = 0.12f
                    signText = "EXIT (LVL-0→R)"
                    signRed = false
                    when (ch12ElevStage) {
                        0 -> {
                            innerElevText = "LVL-0→R"
                            obj = s.ch12ObjBlackRoomElevator
                        }
                        1 -> {
                            innerElevText = if (ch12Level >= 9) "LVL-9" else "LVL-$ch12Level"
                            obj = s.ch12ObjGoToRoof
                            shake = 0.15f
                        }
                        2 -> {
                            innerElevText = "NO POWER"
                            innerElevRed = true
                            obj = s.ch12PowerLostLvl9
                        }
                        3 -> {
                            innerElevText = "LVL-$ch12Level"
                            innerElevRed = true
                            shake = 0.72f
                            obj = s.ch12MusicDropping
                        }
                    }
                }
            }
            13 -> {
                ambR = 0.28f; ambG = 0.18f; ambB = 0.14f
                fogR = 0.14f; fogG = 0.07f; fogB = 0.05f; fogDensity = 0.05f
                if (ch13Stage == 0) {
                    obj = s.ch13ObjExploreRuins
                } else {
                    redPulse = (sin(chapterTime * 12f) * 0.5f + 0.5f)
                    shake = 0.45f
                    obj = s.ch13SelfDestructVoice
                    sub = s.ch13ThreeSecondsLeft
                    if (ch13Timer < 0.25f) {
                        flashWhite = (1f - ch13Timer / 0.25f).coerceIn(0f, 1f)
                    }
                }
            }
        }

        screenSnapshot = ScreenTextureSnapshot(
            primaryMode = primaryMode,
            primaryArgInt = primaryArgInt,
            primaryArgFloat = primaryArgFloat,
            outerDoorText = outerDoorText,
            outerDoorEmergency = outerDoorEmergency,
            innerElevatorText = innerElevText,
            innerElevatorBlack = innerElevBlack,
            innerElevatorRed = innerElevRed,
            signText = signText,
            signRed = signRed
        )

        renderState = SceneRenderState(
            camX = playerX,
            camY = 1.65f,
            camZ = playerZ,
            yawDeg = playerYaw,
            pitchDeg = playerPitch,
            flashlightOn = flashlightOn && currentChapter >= 3,
            ambientR = ambR,
            ambientG = ambG,
            ambientB = ambB,
            fogR = fogR,
            fogG = fogG,
            fogB = fogB,
            fogDensity = fogDensity,
            redAlertPulse = redPulse,
            shakeIntensity = shake,
            boxes = cachedBuilt.boxes,
            monsterVisible = monsterVisible,
            monsterX = monsterX,
            monsterY = 0f,
            monsterZ = monsterZ,
            monsterScale = monsterScale
        )

        val monsterDist = if (monsterVisible) hypot(monsterX - playerX, monsterZ - playerZ) else 999f
        _hudState.value = GameHudState(
            chapter = currentChapter,
            objectiveText = obj,
            subStatusText = sub,
            wakeUpFadeAlpha = wakeFade,
            screenShakeIntensity = shake,
            redAlertIntensity = redPulse,
            flashWhiteAlpha = flashWhite,
            flashlightOn = flashlightOn,
            flashlightAvailable = currentChapter >= 3,
            powerPushAvailable = currentChapter == 2 && playerZ < -2.6f && ch2PowerPercent < 100,
            powerLevelPercent = ch2PowerPercent,
            canInteract = nearest != null,
            interactHint = nearest?.label ?: "",
            sprintActive = controlInput.sprinting,
            monsterDistance = monsterDist,
            showMonsterAlertBanner = currentChapter == 3 && ch3Stage == 1,
            showBsodOverlay = currentChapter == 3 && ch3Stage == 2,
            bsodPercent = if (currentChapter == 3 && ch3Stage == 2) primaryArgInt else 0,
            showServerRestart = currentChapter == 3 && ch3Stage == 3,
            showServerError404 = currentChapter == 3 && ch3Stage == 4,
            showSelfDestructBanner = currentChapter == 13 && ch13Stage == 1,
            selfDestructCountdown = kotlin.math.ceil(ch13Timer).toInt().coerceIn(0, 3),
            elevatorDisplayText = innerElevText,
            outcome = outcome,
            isPaused = isPaused,
            ch11CountdownSec = kotlin.math.ceil(ch11Timer).toInt().coerceIn(0, 3)
        )
    }
}
