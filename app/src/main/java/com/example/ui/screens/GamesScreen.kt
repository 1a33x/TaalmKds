package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.KidsAudioManager
import com.example.data.catalog.StoriesAndRewardsCatalog
import com.example.data.model.GameDefinition
import com.example.ui.HayaUiState
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.HoneyGoldDark
import com.example.ui.theme.HoneyGoldLight

@Composable
fun GamesScreen(
    uiState: HayaUiState,
    audio: KidsAudioManager,
    onGameFinished: (gameId: String, titleAr: String, score: Int, correct: Int, total: Int, stars: Int) -> Unit
) {
    var activeGame by remember { mutableStateOf<GameDefinition?>(null) }

    val game = activeGame
    if (game == null) {
        GamesHubList(
            uiState = uiState,
            onSelectGame = {
                audio.playPop()
                audio.speakArabic(it.titleAr)
                activeGame = it
            }
        )
    } else {
        BackHandler {
            audio.stopSpeaking()
            activeGame = null
        }
        val onBackToHub = {
            audio.stopSpeaking()
            activeGame = null
        }
        when (game.id) {
            "game_memory" -> MemoryMatchGame(
                audio = audio,
                onBack = onBackToHub,
                onFinish = { score, correct, total, stars ->
                    onGameFinished(game.id, game.titleAr, score, correct, total, stars)
                }
            )
            "game_sound_quiz" -> SoundQuizGame(
                audio = audio,
                onBack = onBackToHub,
                onFinish = { score, correct, total, stars ->
                    onGameFinished(game.id, game.titleAr, score, correct, total, stars)
                }
            )
            "game_counting" -> CountingGame(
                audio = audio,
                onBack = onBackToHub,
                onFinish = { score, correct, total, stars ->
                    onGameFinished(game.id, game.titleAr, score, correct, total, stars)
                }
            )
            "game_colors" -> ColorMatchGame(
                audio = audio,
                onBack = onBackToHub,
                onFinish = { score, correct, total, stars ->
                    onGameFinished(game.id, game.titleAr, score, correct, total, stars)
                }
            )
            else -> MissingLetterGame(
                audio = audio,
                onBack = onBackToHub,
                onFinish = { score, correct, total, stars ->
                    onGameFinished(game.id, game.titleAr, score, correct, total, stars)
                }
            )
        }
    }
}

@Composable
private fun GamesHubList(
    uiState: HayaUiState,
    onSelectGame: (GameDefinition) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "الألعاب التعليمية 🎮",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "العب وطوّر ذاكرتك ومهاراتك الذكية",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StarCounterPill(stars = uiState.settings.totalEarnedStars)
            }
        }

        items(StoriesAndRewardsCatalog.games, key = { it.id }) { game ->
            val record = uiState.gameScoreMap[game.id]
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = game.containerColor,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, game.accentColor.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { onSelectGame(game) }
                    .testTag("open_${game.id}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = game.emoji, fontSize = 32.sp)
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = game.titleAr,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF1E293B),
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = game.descAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (record != null && record.timesPlayed > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = HoneyGoldLight
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(14.dp))
                                        Text("أفضل: ${record.bestScore}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B4800))
                                    }
                                }
                                Text(
                                    text = "${record.timesPlayed} مرات",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = game.accentColor
                                )
                            } else {
                                Text(
                                    text = game.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = game.accentColor
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = game.accentColor,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "ابدأ اللعبة",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
