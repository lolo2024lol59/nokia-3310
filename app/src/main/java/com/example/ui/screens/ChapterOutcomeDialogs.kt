package com.example.ui.screens

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ChapterOutcome
import com.example.data.GameHudState
import com.example.data.GameLanguage
import com.example.data.GameStrings
import com.example.ui.theme.BunkerAmber
import com.example.ui.theme.BunkerCrimson
import com.example.ui.theme.BunkerCrimsonGlow
import com.example.ui.theme.BunkerOutline
import com.example.ui.theme.BunkerPhosphorGreen
import com.example.ui.theme.BunkerSurface

@Composable
fun ChapterOutcomeOverlay(
    hud: GameHudState,
    language: GameLanguage,
    onContinueToNext: (Int) -> Unit,
    onRetry: () -> Unit,
    onReturnHome: () -> Unit,
    onResume: () -> Unit
) {
    val s = GameStrings.get(language)

    if (hud.isPaused && hud.outcome == ChapterOutcome.NONE) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC05070A)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = BunkerSurface),
                border = BorderStroke(1.dp, BunkerOutline),
                modifier = Modifier.padding(24.dp).widthIn(max = 380.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = GameStrings.chapterTitle(language, hud.chapter),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onResume,
                        colors = ButtonDefaults.buttonColors(containerColor = BunkerCrimson),
                        modifier = Modifier.fillMaxWidth().testTag("pause_resume_button")
                    ) {
                        Text(s.resume)
                    }
                    OutlinedButton(
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth().testTag("pause_retry_button")
                    ) {
                        Text(s.retryChapter)
                    }
                    OutlinedButton(
                        onClick = onReturnHome,
                        modifier = Modifier.fillMaxWidth().testTag("pause_home_button")
                    ) {
                        Text(s.returnHome)
                    }
                }
            }
        }
        return
    }

    if (hud.outcome == ChapterOutcome.NONE) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE8040507)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = BunkerSurface),
            border = BorderStroke(1.5.dp, BunkerCrimsonGlow),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (hud.outcome) {
                    ChapterOutcome.CHAPTER_1_COMPLETE -> {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = BunkerAmber,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = s.ch1EndMessage,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.ch1NextUpdateLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "13/12/26",
                                style = MaterialTheme.typography.labelLarge,
                                color = BunkerPhosphorGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.ch1CreationDateLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "12/12/26",
                                style = MaterialTheme.typography.labelLarge,
                                color = BunkerAmber
                            )
                        }
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = { onContinueToNext(2) },
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerCrimson),
                            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("continue_to_chapter_2_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.ch1ContinueToCh2,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    ChapterOutcome.CHAPTER_COMPLETE -> {
                        val next = (hud.chapter + 1).coerceAtMost(13)
                        Text(
                            text = GameStrings.chapterTitle(language, hud.chapter),
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            color = BunkerPhosphorGreen
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { onContinueToNext(next) },
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerCrimson),
                            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                            modifier = Modifier.fillMaxWidth().testTag("next_chapter_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${s.nextChapter} ($next)", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    ChapterOutcome.CHAPTER_10_DIED -> {
                        Text(
                            text = s.ch10YouDied,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            color = BunkerCrimsonGlow
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = s.ch10MonsterOutOfMovie,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { onContinueToNext(11) },
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerCrimson),
                            modifier = Modifier.fillMaxWidth().testTag("continue_to_chapter_11_button")
                        ) {
                            Text("${s.nextChapter} (11)")
                        }
                    }

                    ChapterOutcome.CHAPTER_11_DIED -> {
                        Text(
                            text = s.ch11CinemaDestroyed,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            color = BunkerCrimsonGlow
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = s.ch11ThreeMinNeeded,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = BunkerAmber
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { onContinueToNext(12) },
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerCrimson),
                            modifier = Modifier.fillMaxWidth().testTag("continue_to_chapter_12_button")
                        ) {
                            Text("${s.nextChapter} (12)")
                        }
                    }

                    ChapterOutcome.CHAPTER_12_CAUGHT -> {
                        Text(
                            text = s.ch12ShiftToRun,
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            color = BunkerCrimsonGlow
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerCrimson),
                            modifier = Modifier.fillMaxWidth().testTag("retry_lvl_run_button")
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.retryChapter)
                        }
                    }

                    ChapterOutcome.CHAPTER_12_ROOF_CINEMATIC -> {
                        Text(
                            text = s.ch12RoofCinematicTitle,
                            style = MaterialTheme.typography.displayLarge,
                            textAlign = TextAlign.Center,
                            color = BunkerAmber
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = s.ch12RoofCinematicDesc,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = { onContinueToNext(13) },
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerCrimson),
                            modifier = Modifier.fillMaxWidth().testTag("enter_chapter_13_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.ch12ProceedToCh13)
                        }
                    }

                    ChapterOutcome.CHAPTER_13_GAME_END -> {
                        Text(
                            text = s.ch13EndingTitle,
                            style = MaterialTheme.typography.displayLarge,
                            textAlign = TextAlign.Center,
                            color = BunkerCrimsonGlow
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = s.ch13EndingSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = onReturnHome,
                            colors = ButtonDefaults.buttonColors(containerColor = BunkerCrimson),
                            modifier = Modifier.fillMaxWidth().testTag("end_home_button")
                        ) {
                            Icon(Icons.Default.Home, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.ch13PlayAgain)
                        }
                    }

                    ChapterOutcome.NONE -> Unit
                }

                if (hud.outcome != ChapterOutcome.CHAPTER_13_GAME_END) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onReturnHome,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.returnHome)
                    }
                }
            }
        }
    }
}
