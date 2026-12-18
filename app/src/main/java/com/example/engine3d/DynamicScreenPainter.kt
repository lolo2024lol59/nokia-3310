package com.example.engine3d

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import kotlin.math.sin

class DynamicScreenPainter {

    private val primaryBitmap = Bitmap.createBitmap(512, 256, Bitmap.Config.ARGB_8888)
    private val outerDoorBitmap = Bitmap.createBitmap(512, 128, Bitmap.Config.ARGB_8888)
    private val innerElevBitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
    private val signBitmap = Bitmap.createBitmap(256, 128, Bitmap.Config.ARGB_8888)

    private val primaryCanvas = Canvas(primaryBitmap)
    private val outerCanvas = Canvas(outerDoorBitmap)
    private val innerCanvas = Canvas(innerElevBitmap)
    private val signCanvas = Canvas(signBitmap)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun drawPrimaryScreen(snapshot: ScreenTextureSnapshot, timeSec: Float): Bitmap {
        val c = primaryCanvas
        val w = primaryBitmap.width.toFloat()
        val h = primaryBitmap.height.toFloat()
        c.drawColor(Color.BLACK)

        when (snapshot.primaryMode) {
            PrimaryScreenMode.NONE -> {
                c.drawColor(Color.rgb(10, 12, 16))
            }
            PrimaryScreenMode.CH1_HORROR_FILM -> {
                // Flickering horror movie scene: dark hallway + shadowy figure + blood-red title
                val flick = if (((timeSec * 12).toInt() % 3) == 0) 28 else 14
                c.drawColor(Color.rgb(flick + 15, 6, 8))
                paint.color = Color.rgb(150, 20, 25)
                c.drawRect(0f, 0f, w, 24f, paint)
                c.drawRect(0f, h - 24f, w, h, paint)
                // Silhouette figure in movie
                paint.color = Color.BLACK
                c.drawCircle(w * 0.5f, h * 0.42f, 34f, paint)
                c.drawRect(w * 0.42f, h * 0.5f, w * 0.58f, h * 0.9f, paint)
                // Glowing eyes on TV horror movie
                paint.color = Color.RED
                c.drawCircle(w * 0.47f, h * 0.40f, 5f, paint)
                c.drawCircle(w * 0.53f, h * 0.40f, 5f, paint)
                drawCenteredText(c, "THE BASEMENT TAPE", w / 2f, h * 0.16f, 22f, Color.rgb(230, 60, 60), true)
            }
            PrimaryScreenMode.CH1_GREEN_WHITE_LINES -> {
                // Green and white horizontal glitch lines
                c.drawColor(Color.rgb(4, 22, 8))
                val lineHeight = 12f
                var y = ((timeSec * 180f) % 24f) - 24f
                var idx = 0
                while (y < h) {
                    paint.color = if (idx % 2 == 0) Color.rgb(45, 255, 95) else Color.WHITE
                    c.drawRect(0f, y, w, y + lineHeight * 0.65f, paint)
                    y += lineHeight
                    idx++
                }
            }
            PrimaryScreenMode.CH1_BLACK -> {
                c.drawColor(Color.BLACK)
            }
            PrimaryScreenMode.CH1_NUCLEAR_ALERT -> {
                val pulse = (sin(timeSec * 8f) > 0f)
                c.drawColor(if (pulse) Color.rgb(175, 12, 18) else Color.rgb(45, 5, 8))
                drawCenteredText(c, "⚠ NUCLEAR ALERT ⚠", w / 2f, h * 0.38f, 36f, Color.YELLOW, true)
                drawCenteredText(c, "EVACUATE TO EMERGENCY ELEVATOR", w / 2f, h * 0.66f, 20f, Color.WHITE, true)
            }
            PrimaryScreenMode.CH2_POWER_CONSOLE -> {
                val pct = snapshot.primaryArgInt.coerceIn(0, 100)
                c.drawColor(Color.rgb(12, 20, 16))
                drawCenteredText(c, "BUNKER POWER LEVEL", w / 2f, 44f, 24f, Color.rgb(160, 230, 180), true)
                paint.color = Color.rgb(35, 45, 40)
                c.drawRect(48f, 82f, w - 48f, 152f, paint)
                paint.color = if (pct >= 100) Color.rgb(34, 215, 95) else Color.rgb(245, 158, 11)
                c.drawRect(52f, 86f, 52f + (w - 104f) * (pct / 100f), 148f, paint)
                drawCenteredText(c, "$pct%", w / 2f, 210f, 42f, Color.WHITE, true)
            }
            PrimaryScreenMode.CH3_BUNKER_IDLE -> {
                c.drawColor(Color.rgb(8, 22, 18))
                drawCenteredText(c, "BunkOS v4.2 // ONLINE", w / 2f, h * 0.45f, 26f, Color.rgb(50, 220, 120), true)
                drawCenteredText(c, "SECTOR 3 MONITORING...", w / 2f, h * 0.66f, 18f, Color.rgb(140, 200, 170), false)
            }
            PrimaryScreenMode.CH3_MONSTER_ALERT -> {
                val flash = sin(timeSec * 10f) > 0f
                c.drawColor(if (flash) Color.rgb(140, 10, 15) else Color.rgb(70, 5, 10))
                drawCenteredText(c, "MONSTER ALERT", w / 2f, 52f, 36f, Color.YELLOW, true)
                drawCenteredText(c, "Monster detected nearby the bunker", w / 2f, 118f, 21f, Color.WHITE, false)
                drawCenteredText(c, "EVACUATE THE BUNKER NOW", w / 2f, 172f, 22f, Color.rgb(255, 220, 120), true)
                drawCenteredText(c, "WITH THE TRAIN STATION !", w / 2f, 206f, 22f, Color.rgb(255, 220, 120), true)
            }
            PrimaryScreenMode.CH3_BSOD -> {
                c.drawColor(Color.rgb(10, 77, 166))
                drawLeftText(c, ":(  BunkOS CRITICAL ERROR", 32f, 56f, 26f, Color.WHITE, true)
                drawLeftText(c, "Collecting crash dump...", 32f, 110f, 20f, Color.rgb(210, 230, 255), false)
                drawLeftText(c, "${snapshot.primaryArgInt}% complete", 32f, 170f, 34f, Color.WHITE, true)
            }
            PrimaryScreenMode.CH3_SERVER_RESTART -> {
                c.drawColor(Color.BLACK)
                drawCenteredText(c, "Server restart...", w / 2f, h * 0.52f, 30f, Color.rgb(200, 210, 220), false)
            }
            PrimaryScreenMode.CH3_SERVER_ERROR_404 -> {
                c.drawColor(Color.rgb(18, 6, 8))
                drawCenteredText(c, "SERVER ERROR 404", w / 2f, 44f, 28f, Color.rgb(255, 75, 85), true)
                drawCenteredText(c, "---------------", w / 2f, 76f, 20f, Color.GRAY, false)
                drawCenteredText(c, "CANNOT CONTINUE OPERATIONS, SERVER DAMAGED !", w / 2f, 128f, 17f, Color.WHITE, true)
                drawCenteredText(c, "---------------", w / 2f, 168f, 20f, Color.GRAY, false)
                drawCenteredText(c, "BunkOS Kernel panic", w / 2f, 218f, 26f, Color.rgb(255, 190, 60), true)
            }
            PrimaryScreenMode.CH4_TRAIN_PANEL,
            PrimaryScreenMode.CH5_VALVE_PANEL,
            PrimaryScreenMode.CH6_CRYO_TERMINAL,
            PrimaryScreenMode.CH7_REACTOR_CONSOLE,
            PrimaryScreenMode.CH8_CCTV_WALL -> {
                c.drawColor(Color.rgb(10, 24, 34))
                val title = when (snapshot.primaryMode) {
                    PrimaryScreenMode.CH4_TRAIN_PANEL -> "METRO RELAY"
                    PrimaryScreenMode.CH5_VALVE_PANEL -> "STEAM PRESSURE"
                    PrimaryScreenMode.CH6_CRYO_TERMINAL -> "CRYO KEYCARD"
                    PrimaryScreenMode.CH7_REACTOR_CONSOLE -> "REACTOR COOLANT"
                    else -> "CCTV ARCHIVE"
                }
                drawCenteredText(c, title, w / 2f, 82f, 32f, Color.CYAN, true)
                drawCenteredText(c, "STATUS: ${snapshot.primaryArgInt}%", w / 2f, 164f, 34f, Color.WHITE, true)
            }
            PrimaryScreenMode.CH10_CINEMA_MOVIE -> {
                val approach = snapshot.primaryArgFloat.coerceIn(0f, 1f)
                c.drawColor(Color.rgb(18, 10, 14))
                // Monster silhouette growing larger as it approaches the cinema screen!
                val radius = 24f + approach * 105f
                paint.color = Color.rgb(15, 4, 6)
                c.drawCircle(w / 2f, h * 0.48f, radius, paint)
                paint.color = Color.RED
                val eyeOffset = radius * 0.34f
                val eyeSize = 4f + approach * 14f
                c.drawCircle(w / 2f - eyeOffset, h * 0.44f, eyeSize, paint)
                c.drawCircle(w / 2f + eyeOffset, h * 0.44f, eyeSize, paint)
                drawCenteredText(c, "IT IS COMING CLOSER", w / 2f, h - 22f, 20f, Color.rgb(255, 110, 110), true)
            }
            PrimaryScreenMode.CH10_CINEMA_KERNEL_PANIC -> {
                c.drawColor(Color.rgb(28, 0, 6))
                drawCenteredText(c, "KERNEL PANIC", w / 2f, 86f, 44f, Color.RED, true)
                drawCenteredText(c, "CINEMA RENDERER BREACH // ENTITY ESCAPED", w / 2f, 165f, 18f, Color.WHITE, true)
            }
            PrimaryScreenMode.CH11_BSOD_COMPUTER -> {
                val glitch = ((timeSec * 20).toInt() % 4 == 0)
                c.drawColor(if (glitch) Color.rgb(150, 20, 30) else Color.rgb(10, 77, 166))
                drawLeftText(c, "BunkOS BSOD // OVERRIDE", 28f, 52f, 26f, Color.WHITE, true)
                drawLeftText(c, "TIME REQUIRED: 03:00 MIN", 28f, 116f, 26f, Color.YELLOW, true)
                drawLeftText(c, "COLLAPSE IN: ${snapshot.primaryArgInt} SEC", 28f, 184f, 34f, Color.rgb(255, 120, 120), true)
            }
        }
        return primaryBitmap
    }

    fun drawOuterDoorScreen(snapshot: ScreenTextureSnapshot, timeSec: Float): Bitmap {
        val c = outerCanvas
        val w = outerDoorBitmap.width.toFloat()
        val h = outerDoorBitmap.height.toFloat()
        val pulse = snapshot.outerDoorEmergency && sin(timeSec * 7f) > 0f
        c.drawColor(if (pulse) Color.rgb(185, 15, 20) else Color.rgb(30, 8, 10))
        val text = snapshot.outerDoorText.ifEmpty { "⚠️Emergency⚠️" }
        drawCenteredText(c, text, w / 2f, h * 0.62f, 42f, Color.YELLOW, true)
        return outerDoorBitmap
    }

    fun drawInnerElevatorScreen(snapshot: ScreenTextureSnapshot): Bitmap {
        val c = innerCanvas
        val w = innerElevBitmap.width.toFloat()
        val h = innerElevBitmap.height.toFloat()
        if (snapshot.innerElevatorBlack) {
            c.drawColor(Color.BLACK)
            return innerElevBitmap
        }
        c.drawColor(if (snapshot.innerElevatorRed) Color.rgb(75, 5, 10) else Color.rgb(8, 22, 16))
        val txt = snapshot.innerElevatorText.ifEmpty { "LVL-10" }
        val color = if (snapshot.innerElevatorRed) Color.rgb(255, 90, 90) else Color.rgb(65, 255, 145)
        drawCenteredText(c, txt, w / 2f, h * 0.58f, 48f, color, true)
        return innerElevBitmap
    }

    fun drawSignScreen(snapshot: ScreenTextureSnapshot): Bitmap {
        val c = signCanvas
        val w = signBitmap.width.toFloat()
        val h = signBitmap.height.toFloat()
        c.drawColor(if (snapshot.signRed) Color.rgb(170, 12, 18) else Color.rgb(12, 65, 28))
        val txt = snapshot.signText.ifEmpty { "EXIT" }
        drawCenteredText(c, txt, w / 2f, h * 0.62f, 40f, Color.WHITE, true)
        return signBitmap
    }

    private fun drawCenteredText(
        c: Canvas,
        text: String,
        cx: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean
    ) {
        paint.color = color
        paint.textSize = size
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = if (bold) Typeface.MONOSPACE else Typeface.SANS_SERIF
        paint.isFakeBoldText = bold
        c.drawText(text, cx, y, paint)
    }

    private fun drawLeftText(
        c: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean
    ) {
        paint.color = color
        paint.textSize = size
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.MONOSPACE
        paint.isFakeBoldText = bold
        c.drawText(text, x, y, paint)
    }
}
