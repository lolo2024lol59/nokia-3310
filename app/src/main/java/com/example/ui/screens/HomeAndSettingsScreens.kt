package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameLanguage
import com.example.data.GameStrings
import com.example.data.TouchControlsMode
import com.example.data.UserPreferences
import com.example.ui.theme.BunkerCrimson
import com.example.ui.theme.BunkerCrimsonGlow
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.BunkerOutline
import com.example.ui.theme.BunkerPhosphorGreen
import com.example.ui.theme.BunkerSurface
import com.example.ui.theme.BunkerSurfaceVariant
import com.example.ui.theme.BunkerTextSecondary

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    touchDetected: Boolean,
    onStartChapter1: () -> Unit,
    onContinueChapter: () -> Unit,
    onOpenChapters: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val s = GameStrings.get(prefs.language)

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(BunkerObsidian)) {
        val metrics = com.example.ui.AdaptiveMetrics.calculate(maxWidth, maxHeight, prefs.autoScale)
        val scale = metrics.uiScale

        // Hero Bunker Corridor Art
        Image(
            painter = painterResource(id = R.drawable.img_bunker_home_bg_1797530220216),
            contentDescription = s.gameTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Atmospheric Vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xCC07090C),
                            Color(0x8807090C),
                            Color(0xEA07090C)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(
                    horizontal = (if (metrics.isLandscape) 28f * scale else 20f * scale).dp,
                    vertical = (if (metrics.isCompactHeight) 10f else 18f * scale).dp
                ),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Status Row
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 920.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = BunkerSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BunkerOutline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = if (touchDetected) BunkerPhosphorGreen else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (touchDetected) s.touchDetectedBadge else s.keyboardModeBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    color = BunkerSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BunkerOutline)
                ) {
                    Text(
                        text = prefs.language.nativeName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Adaptive Main Content: Side-by-side in Horizontal/Landscape, Stacked in Vertical/Portrait
            if (metrics.isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .widthIn(max = 920.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = BunkerCrimsonGlow,
                            modifier = Modifier.size((40 * scale).dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = s.gameTitle,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = (36 * scale).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = s.gameSubtitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = (13 * scale).sp),
                            color = BunkerCrimsonGlow
                        )
                    }

                    HomeActionButtons(
                        s = s,
                        savedChapter = prefs.savedChapter,
                        scale = scale,
                        onStartChapter1 = onStartChapter1,
                        onContinueChapter = onContinueChapter,
                        onOpenChapters = onOpenChapters,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.weight(1f).widthIn(max = 420.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .widthIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = BunkerCrimsonGlow,
                        modifier = Modifier.size((44 * scale).dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = s.gameTitle,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = (34 * scale).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = s.gameSubtitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = (13 * scale).sp),
                        color = BunkerCrimsonGlow
                    )

                    Spacer(modifier = Modifier.height((24 * scale).dp))

                    HomeActionButtons(
                        s = s,
                        savedChapter = prefs.savedChapter,
                        scale = scale,
                        onStartChapter1 = onStartChapter1,
                        onContinueChapter = onContinueChapter,
                        onOpenChapters = onOpenChapters,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Bottom Control Hint
            Text(
                text = if (touchDetected) s.moveHintTouch else s.moveHintKeyboard,
                style = MaterialTheme.typography.labelSmall,
                color = BunkerTextSecondary
            )
        }
    }
}

@Composable
private fun HomeActionButtons(
    s: com.example.data.LocalizedStrings,
    savedChapter: Int,
    scale: Float,
    onStartChapter1: () -> Unit,
    onContinueChapter: () -> Unit,
    onOpenChapters: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Button(
            onClick = onStartChapter1,
            colors = ButtonDefaults.buttonColors(
                containerColor = BunkerCrimson,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(vertical = (14 * scale).dp, horizontal = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("start_chapter_1_button")
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = s.startChapter1,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = (17 * scale).sp),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height((10 * scale).dp))

        Button(
            onClick = onContinueChapter,
            colors = ButtonDefaults.buttonColors(
                containerColor = BunkerSurfaceVariant.copy(alpha = 0.92f),
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, BunkerCrimsonGlow.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(vertical = (13 * scale).dp, horizontal = 18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("continue_chapter_button")
        ) {
            Icon(Icons.Default.Replay, contentDescription = null, tint = BunkerCrimsonGlow)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = String.format(s.continueChapterFmt, savedChapter),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = (16 * scale).sp)
            )
        }

        Spacer(modifier = Modifier.height((10 * scale).dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onOpenChapters,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BunkerOutline),
                contentPadding = PaddingValues(vertical = (12 * scale).dp, horizontal = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chapters_button")
            ) {
                Icon(Icons.Default.Games, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = s.selectChapter, style = MaterialTheme.typography.titleMedium.copy(fontSize = (15 * scale).sp))
            }

            OutlinedButton(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BunkerOutline),
                contentPadding = PaddingValues(vertical = (12 * scale).dp, horizontal = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_button")
            ) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = s.settings, style = MaterialTheme.typography.titleMedium.copy(fontSize = (15 * scale).sp))
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    touchDetected: Boolean,
    onSelectLanguage: (GameLanguage) -> Unit,
    onSelectTouchMode: (TouchControlsMode) -> Unit,
    onToggleAutoScale: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = GameStrings.get(prefs.language)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BunkerObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = s.back,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = s.settings.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Languages Section (Default: English; Français, English, Deutsch)
            Card(
                colors = CardDefaults.cardColors(containerColor = BunkerSurface),
                border = BorderStroke(1.dp, BunkerOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = BunkerCrimsonGlow)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${s.settings} > ${s.languages}",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    GameLanguage.entries.forEach { lang ->
                        val selected = prefs.language == lang
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLanguage(lang) }
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                                .testTag("lang_${lang.code}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelectLanguage(lang) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) BunkerCrimsonGlow else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (selected) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = BunkerPhosphorGreen
                                )
                            }
                        }
                    }
                }
            }

            // Mobile Touch Controls Detection & Mode
            Card(
                colors = CardDefaults.cardColors(containerColor = BunkerSurface),
                border = BorderStroke(1.dp, BunkerOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = s.touchControlsLabel, style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (touchDetected) s.touchDetectedBadge else s.keyboardModeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = BunkerPhosphorGreen
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val modes = listOf(
                        TouchControlsMode.AUTO_DETECT to s.touchModeAuto,
                        TouchControlsMode.ALWAYS_ON to s.touchModeAlways,
                        TouchControlsMode.OFF to s.touchModeOff
                    )
                    modes.forEach { (mode, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectTouchMode(mode) }
                                .padding(vertical = 8.dp, horizontal = 8.dp)
                                .testTag("touch_mode_${mode.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = prefs.touchControlsMode == mode,
                                onClick = { onSelectTouchMode(mode) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            // Auto-Scale & Sound Toggles
            Card(
                colors = CardDefaults.cardColors(containerColor = BunkerSurface),
                border = BorderStroke(1.dp, BunkerOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = s.autoScaleLabel, style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = prefs.autoScale,
                            onCheckedChange = onToggleAutoScale,
                            modifier = Modifier.testTag("autoscale_switch")
                        )
                    }
                    HorizontalDivider(color = BunkerOutline, modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = s.soundLabel, style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(
                            checked = prefs.soundEnabled,
                            onCheckedChange = onToggleSound,
                            modifier = Modifier.testTag("sound_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterSelectScreen(
    prefs: UserPreferences,
    onSelectChapter: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = GameStrings.get(prefs.language)
    val chapters = (1..13).toList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BunkerObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("chapters_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = s.selectChapter.uppercase(), style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(chapters) { ch ->
                val isCurrent = ch == prefs.savedChapter
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) Color(0xFF281217) else BunkerSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isCurrent) BunkerCrimsonGlow else BunkerOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectChapter(ch) }
                        .testTag("chapter_item_$ch")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = GameStrings.chapterTitle(prefs.language, ch),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = BunkerCrimsonGlow
                        )
                    }
                }
            }
        }
    }
}
