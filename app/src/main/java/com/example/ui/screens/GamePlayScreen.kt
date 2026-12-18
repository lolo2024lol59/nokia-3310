package com.example.ui.screens

import android.opengl.GLSurfaceView
import android.os.Build
import android.view.MotionEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.ChapterOutcome
import com.example.data.GameHudState
import com.example.data.GameStrings
import com.example.data.PlayerControlInput
import com.example.data.UserPreferences
import com.example.engine3d.BunkerGlRenderer
import com.example.ui.AdaptiveMetrics
import com.example.ui.theme.BunkerAmber
import com.example.ui.theme.BunkerBsodBlue
import com.example.ui.theme.BunkerCrimson
import com.example.ui.theme.BunkerCrimsonGlow
import com.example.ui.theme.BunkerOutline
import com.example.ui.theme.BunkerPhosphorGreen
import com.example.ui.theme.BunkerSurface
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GamePlayScreen(
    prefs: UserPreferences,
    hud: GameHudState,
    glRenderer: BunkerGlRenderer,
    showTouchControls: Boolean,
    onUpdateInput: (PlayerControlInput) -> Unit,
    onAddLookDelta: (Float, Float) -> Unit,
    onToggleFlashlight: () -> Unit,
    onPushPowerDown: () -> Unit,
    onInteract: () -> Unit,
    onTogglePause: () -> Unit,
    onContinueToChapter: (Int) -> Unit,
    onRetryChapter: () -> Unit,
    onReturnHome: () -> Unit
) {
    BackHandler {
        if (hud.outcome == ChapterOutcome.NONE) {
            onTogglePause()
        } else {
            onReturnHome()
        }
    }

    val s = GameStrings.get(prefs.language)
    val focusRequester = remember { FocusRequester() }
    var glSurfaceViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }

    // Keyboard, Mouse & Touch input state
    var pressedKeys by remember { mutableStateOf(setOf<Key>()) }
    var shiftHeld by remember { mutableStateOf(false) }
    var touchSprintHeld by remember { mutableStateOf(false) }
    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }
    var lastMousePos by remember { mutableStateOf<Offset?>(null) }

    // Release pointer capture when paused or chapter ends
    LaunchedEffect(hud.isPaused, hud.outcome) {
        if ((hud.isPaused || hud.outcome != ChapterOutcome.NONE) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { glSurfaceViewRef?.releasePointerCapture() }
        }
    }

    // Sync combined keyboard + touch state to 3D engine
    LaunchedEffect(pressedKeys, shiftHeld, touchSprintHeld, joyX, joyY) {
        var kx = 0f
        var ky = 0f
        if (Key.W in pressedKeys || Key.DirectionUp in pressedKeys) ky += 1f
        if (Key.S in pressedKeys || Key.DirectionDown in pressedKeys) ky -= 1f
        if (Key.A in pressedKeys || Key.DirectionLeft in pressedKeys) kx -= 1f
        if (Key.D in pressedKeys || Key.DirectionRight in pressedKeys) kx += 1f

        var kYaw = 0f
        if (Key.Q in pressedKeys) kYaw -= 1.8f
        if (Key.E in pressedKeys && !hud.canInteract) kYaw += 1.8f

        onUpdateInput(
            PlayerControlInput(
                moveX = (kx + joyX).coerceIn(-1f, 1f),
                moveY = (ky + joyY).coerceIn(-1f, 1f),
                lookDeltaYaw = kYaw,
                lookDeltaPitch = 0f,
                sprinting = shiftHeld || touchSprintHeld
            )
        )
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                shiftHeld = event.isShiftPressed
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.F -> {
                            onToggleFlashlight(); true
                        }
                        Key.DirectionDown -> {
                            if (hud.powerPushAvailable) {
                                onPushPowerDown()
                            } else {
                                pressedKeys = pressedKeys + event.key
                            }
                            true
                        }
                        Key.Enter, Key.Spacebar -> {
                            onInteract(); true
                        }
                        Key.E -> {
                            if (hud.canInteract) {
                                onInteract()
                            } else {
                                pressedKeys = pressedKeys + event.key
                            }
                            true
                        }
                        Key.Escape, Key.P -> {
                            onTogglePause(); true
                        }
                        Key.W, Key.A, Key.S, Key.D,
                        Key.DirectionUp, Key.DirectionLeft, Key.DirectionRight, Key.Q -> {
                            pressedKeys = pressedKeys + event.key
                            true
                        }
                        else -> false
                    }
                } else if (event.type == KeyEventType.KeyUp) {
                    pressedKeys = pressedKeys - event.key
                    true
                } else {
                    false
                }
            }
    ) {
        val metrics = AdaptiveMetrics.calculate(maxWidth, maxHeight, prefs.autoScale)
        val uiScale = metrics.uiScale

        // 1. Real-time 3D OpenGL ES Viewport with captured Mouse Pointer support (API 26+)
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setRenderer(glRenderer)
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    isFocusable = true
                    isFocusableInTouchMode = true
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        setOnCapturedPointerListener { _, event ->
                            if (event.action == MotionEvent.ACTION_MOVE) {
                                val dx = event.x
                                val dy = event.y
                                onAddLookDelta(dx * 0.16f, -dy * 0.12f)
                            } else if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                                when (event.buttonState) {
                                    MotionEvent.BUTTON_SECONDARY -> onToggleFlashlight()
                                    else -> {
                                        if (hud.powerPushAvailable) onPushPowerDown()
                                        onInteract()
                                    }
                                }
                            }
                            true
                        }
                    }
                    glSurfaceViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        DisposableEffect(Unit) {
            onDispose {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    runCatching { glSurfaceViewRef?.releasePointerCapture() }
                }
                glSurfaceViewRef?.onPause()
            }
        }

        // 2. Unified Mouse (Hover/Click/Drag) & Touch-Drag Look Surface
        if (hud.outcome == ChapterOutcome.NONE && !hud.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // Mouse hover look + Left/Right click actions
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val first = event.changes.firstOrNull() ?: continue
                                if (first.type == PointerType.Mouse) {
                                    when (event.type) {
                                        PointerEventType.Move -> {
                                            val prev = lastMousePos
                                            if (prev != null) {
                                                val dx = first.position.x - prev.x
                                                val dy = first.position.y - prev.y
                                                onAddLookDelta(dx * 0.22f, -dy * 0.16f)
                                            }
                                            lastMousePos = first.position
                                        }
                                        PointerEventType.Exit -> {
                                            lastMousePos = null
                                        }
                                        PointerEventType.Press -> {
                                            if (event.buttons.isSecondaryPressed) {
                                                onToggleFlashlight()
                                            } else if (event.buttons.isPrimaryPressed) {
                                                if (hud.powerPushAvailable) {
                                                    onPushPowerDown()
                                                }
                                                onInteract()
                                                if (!showTouchControls && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                    runCatching { glSurfaceViewRef?.requestPointerCapture() }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // Touch or Mouse-drag look fallback
                    .pointerInput(showTouchControls) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onAddLookDelta(dragAmount.x * 0.24f, -dragAmount.y * 0.18f)
                        }
                    }
            )
        }

        // 3. Atmospheric Screen Overlays
        if (hud.wakeUpFadeAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = hud.wakeUpFadeAlpha))
            )
        }
        if (hud.redAlertIntensity > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BunkerCrimson.copy(alpha = hud.redAlertIntensity * 0.22f))
            )
        }
        if (hud.flashWhiteAlpha > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = hud.flashWhiteAlpha))
            )
        }

        // 4. Center Crosshair Reticle
        if (hud.outcome == ChapterOutcome.NONE && !hud.isPaused) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size((8 * uiScale).dp)
                    .background(
                        color = if (hud.canInteract) BunkerAmber else Color.White.copy(alpha = 0.65f),
                        shape = CircleShape
                    )
            )
        }

        // 5. Top HUD Bar & Chapter Alerts (Auto-scaled for Vertical / Horizontal)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(
                    horizontal = (if (metrics.isLandscape) 18f * uiScale else 12f * uiScale).dp,
                    vertical = (if (metrics.isCompactHeight) 6f else 10f * uiScale).dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = BunkerSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BunkerOutline),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = if (metrics.isLandscape) 480.dp else 540.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = (12 * uiScale).dp,
                            vertical = (7 * uiScale).dp
                        )
                    ) {
                        Text(
                            text = GameStrings.chapterTitle(prefs.language, hud.chapter),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = (12 * uiScale).sp),
                            color = BunkerCrimsonGlow
                        )
                        if (hud.objectiveText.isNotEmpty()) {
                            Text(
                                text = hud.objectiveText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = (13.5f * uiScale).sp),
                                color = Color.White
                            )
                        }
                        if (hud.subStatusText.isNotEmpty()) {
                            Text(
                                text = hud.subStatusText,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = (11 * uiScale).sp),
                                color = BunkerAmber
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hud.elevatorDisplayText.isNotEmpty()) {
                        Surface(
                            color = Color(0xDD0B1610),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BunkerPhosphorGreen)
                        ) {
                            Text(
                                text = hud.elevatorDisplayText,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = (13 * uiScale).sp),
                                color = BunkerPhosphorGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Surface(
                        color = BunkerSurface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BunkerOutline)
                    ) {
                        IconButton(
                            onClick = onTogglePause,
                            modifier = Modifier.testTag("hud_pause_button")
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = "Pause", tint = Color.White)
                        }
                    }
                }
            }

            // Chapter 3 Exact Terminal Overlays
            if (hud.showMonsterAlertBanner) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xE86E0810),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, Color.Yellow),
                    modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding((12 * uiScale).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(s.ch3MonsterAlertHeader, style = MaterialTheme.typography.titleLarge.copy(fontSize = (17 * uiScale).sp), color = Color.Yellow)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(s.ch3MonsterAlertBody1, style = MaterialTheme.typography.bodyMedium.copy(fontSize = (13 * uiScale).sp), color = Color.White)
                        Text(
                            s.ch3MonsterAlertBody2,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = (12 * uiScale).sp),
                            color = Color.Yellow,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (hud.showBsodOverlay) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = BunkerBsodBlue.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding((14 * uiScale).dp)) {
                        Text(":( ${s.ch3BsodHeader}", style = MaterialTheme.typography.titleLarge.copy(fontSize = (17 * uiScale).sp), color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${hud.bsodPercent}%", style = MaterialTheme.typography.headlineMedium.copy(fontSize = (22 * uiScale).sp), color = Color.White)
                    }
                }
            }

            if (hud.showServerRestart) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(color = Color.Black.copy(alpha = 0.92f), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = s.ch3ServerRestart,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = (17 * uiScale).sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    )
                }
            }

            if (hud.showServerError404) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xEE110608),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, BunkerCrimsonGlow),
                    modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding((12 * uiScale).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(s.ch3ServerErrorTitle, style = MaterialTheme.typography.titleLarge.copy(fontSize = (17 * uiScale).sp), color = BunkerCrimsonGlow)
                        Text("---------------", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(
                            s.ch3ServerErrorBody,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = (12 * uiScale).sp),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text("---------------", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(s.ch3KernelPanic, style = MaterialTheme.typography.titleMedium.copy(fontSize = (15 * uiScale).sp), color = BunkerAmber)
                    }
                }
            }

            if (hud.showSelfDestructBanner) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color(0xF08B0A14),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, Color.Yellow),
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding((14 * uiScale).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = s.ch13SelfDestructVoice,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = (15 * uiScale).sp),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${s.ch13ThreeSecondsLeft} (${hud.selfDestructCountdown})",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = (22 * uiScale).sp),
                            color = Color.Yellow
                        )
                    }
                }
            }
        }

        // 6. Mobile Touch Controls Overlay (ONLY when touchscreen detected or enabled in Settings)
        if (showTouchControls && hud.outcome == ChapterOutcome.NONE && !hud.isPaused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = (16 * uiScale).dp, vertical = (14 * uiScale).dp)
            ) {
                VirtualJoystick(
                    scale = uiScale,
                    onVectorChanged = { x, y ->
                        joyX = x
                        joyY = y
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .testTag("mobile_joystick")
                )

                Column(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy((8 * uiScale).dp)
                ) {
                    if (hud.canInteract) {
                        Button(
                            onClick = onInteract,
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerAmber, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height((48 * uiScale).coerceAtLeast(48f).dp)
                                .testTag("mobile_interact_button")
                        ) {
                            Icon(Icons.Default.TouchApp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = hud.interactHint.ifEmpty { s.interactPrompt },
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = (12 * uiScale).sp)
                            )
                        }
                    }

                    if (hud.powerPushAvailable) {
                        Button(
                            onClick = onPushPowerDown,
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerPhosphorGreen, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height((50 * uiScale).coerceAtLeast(48f).dp)
                                .testTag("mobile_power_down_button")
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.downPushLabel, style = MaterialTheme.typography.labelLarge.copy(fontSize = (12 * uiScale).sp))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy((8 * uiScale).dp)) {
                        if (hud.flashlightAvailable) {
                            Button(
                                onClick = onToggleFlashlight,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (hud.flashlightOn) BunkerAmber else BunkerSurface,
                                    contentColor = if (hud.flashlightOn) Color.Black else Color.White
                                ),
                                border = BorderStroke(1.dp, BunkerOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height((50 * uiScale).coerceAtLeast(48f).dp)
                                    .testTag("mobile_flashlight_button")
                            ) {
                                Icon(
                                    imageVector = if (hud.flashlightOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                                    contentDescription = s.flashlightLabel
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("F", style = MaterialTheme.typography.labelLarge.copy(fontSize = (13 * uiScale).sp))
                            }
                        }

                        Surface(
                            color = if (touchSprintHeld) BunkerCrimson else BunkerSurface.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (hud.chapter == 12) BunkerCrimsonGlow else BunkerOutline
                            ),
                            modifier = Modifier
                                .height((50 * uiScale).coerceAtLeast(48f).dp)
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        touchSprintHeld = true
                                        waitForUpOrCancellation()
                                        touchSprintHeld = false
                                    }
                                }
                                .testTag("mobile_sprint_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = (14 * uiScale).dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsRun,
                                    contentDescription = s.sprintLabel,
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.sprintLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = (12 * uiScale).sp),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        } else if (hud.outcome == ChapterOutcome.NONE && !hud.isPaused) {
            // Keyboard & Mouse bottom status bar (auto-scaled for Portrait & Landscape)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 16.dp, end = 16.dp, bottom = (12 * uiScale).dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (hud.canInteract) {
                        Surface(color = BunkerAmber, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "${s.interactPrompt}: ${hud.interactHint}",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = (12 * uiScale).sp),
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                    if (hud.powerPushAvailable) {
                        Surface(color = BunkerPhosphorGreen, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = s.downPushLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = (12 * uiScale).sp),
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Surface(color = Color(0xAA07090C), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = s.moveHintKeyboard,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = (10.5f * uiScale).sp),
                        color = Color.LightGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // 7. Pause & Chapter Outcome Dialogs
        ChapterOutcomeOverlay(
            hud = hud,
            language = prefs.language,
            onContinueToNext = onContinueToChapter,
            onRetry = onRetryChapter,
            onReturnHome = onReturnHome,
            onResume = onTogglePause
        )
    }
}

@Composable
private fun VirtualJoystick(
    scale: Float,
    onVectorChanged: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerSize = (116 * scale).coerceAtLeast(88f).dp
    val knobSize = (46 * scale).coerceAtLeast(36f).dp
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .size(outerSize)
            .background(Color(0x5512161D), CircleShape)
            .border(1.5.dp, Color(0x885C687A), CircleShape)
            .pointerInput(scale) {
                val maxRadius = size.width * 0.36f
                detectDragGestures(
                    onDragEnd = {
                        offsetX = 0f; offsetY = 0f
                        onVectorChanged(0f, 0f)
                    },
                    onDragCancel = {
                        offsetX = 0f; offsetY = 0f
                        onVectorChanged(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val nx = offsetX + dragAmount.x
                    val ny = offsetY + dragAmount.y
                    val dist = hypot(nx, ny)
                    if (dist > maxRadius && dist > 0.001f) {
                        offsetX = (nx / dist) * maxRadius
                        offsetY = (ny / dist) * maxRadius
                    } else {
                        offsetX = nx
                        offsetY = ny
                    }
                    onVectorChanged(
                        (offsetX / maxRadius).coerceIn(-1f, 1f),
                        (-offsetY / maxRadius).coerceIn(-1f, 1f)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .size(knobSize)
                .background(BunkerCrimson.copy(alpha = 0.85f), CircleShape)
                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
        )
    }
}
