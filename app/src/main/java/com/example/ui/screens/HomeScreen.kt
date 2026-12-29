package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.StoriesAndRewardsCatalog
import com.example.data.catalog.WordsAndNumbersCatalog
import com.example.ui.HayaUiState
import com.example.ui.components.BundledArtwork
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleLight
import com.example.ui.theme.CandyPink
import com.example.ui.theme.CandyPinkLight
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDark
import com.example.ui.theme.HoneyGoldLight
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunOrangeDark
import com.example.ui.theme.SunOrangeLight

@Composable
fun HomeScreen(
    uiState: HayaUiState,
    onOpenFlashcards: (categoryId: String?) -> Unit,
    onOpenStories: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenRewardsAndReports: () -> Unit,
    onReplayIntro: () -> Unit,
    onSpeakGreeting: () -> Unit
) {
    val level = uiState.level
    val levelSpan = (level.nextLevelStars - level.minStars).coerceAtLeast(1)
    val levelProgress = ((uiState.settings.totalEarnedStars - level.minStars).toFloat() / levelSpan)
        .coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row: Avatar + Child Greeting + Replay Intro + Stars
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SunOrangeLight,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .size(54.dp)
                            .border(2.5.dp, SunOrange, CircleShape)
                            .clickable(onClick = onSpeakGreeting)
                    ) {
                        BundledArtwork(
                            resId = R.drawable.ic_mascot_foreground,
                            contentDescription = stringResource(R.string.cd_mascot_welcome),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column {
                        Text(
                            text = "مرحباً، ${uiState.settings.childName}!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${level.emoji} ${level.titleAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SunOrangeDark
                            )
                            Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = SunOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${uiState.settings.streakDays} يوم",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onReplayIntro,
                        modifier = Modifier.testTag("replay_intro_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircleOutline,
                            contentDescription = stringResource(R.string.cd_replay_intro),
                            tint = SkyBlue,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    StarCounterPill(
                        stars = uiState.settings.totalEarnedStars,
                        onClick = onOpenRewardsAndReports
                    )
                }
            }
        }

        // Hero Banner Card with generated storybook landscape & level bar
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSpeakGreeting)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    BundledArtwork(
                        resId = R.drawable.img_home_banner,
                        contentDescription = stringResource(R.string.cd_home_banner),
                        modifier = Modifier.fillMaxSize()
                    )
                    // Soft bottom gradient for crisp text contrast
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.12f),
                                        Color(0xFF1A2842).copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_listen_arabic),
                                tint = SunOrange,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "هيا نكتشف العربية والإنجليزية اليوم!",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = HoneyGold,
                                trackColor = Color.White.copy(alpha = 0.35f),
                                strokeCap = StrokeCap.Round
                            )
                            Text(
                                text = "المستوى ${level.level}",
                                style = MaterialTheme.typography.labelLarge,
                                color = HoneyGoldLight
                            )
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Text(
                text = "اختر مغامرتك التعليمية 🌟",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Big Colorful 2x2 Adventure Hub Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AdventureCard(
                        titleAr = "البطاقات التعليمية",
                        subtitleAr = "حروف وأرقام وكلمات ناطقة",
                        emoji = "🃏",
                        icon = Icons.Rounded.Style,
                        accent = SunOrange,
                        bgColor = SunOrangeLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_card_flashcards"),
                        onClick = { onOpenFlashcards(null) }
                    )
                    AdventureCard(
                        titleAr = "القصص الصوتية",
                        subtitleAr = "${StoriesAndRewardsCatalog.stories.size} قصص مصورة تفاعلية",
                        emoji = "📖",
                        icon = Icons.Rounded.AutoStories,
                        accent = SkyBlue,
                        bgColor = SkyBlueLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_card_stories"),
                        onClick = onOpenStories
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AdventureCard(
                        titleAr = "الألعاب الذكية",
                        subtitleAr = "٥ ألعاب لتنمية العقل",
                        emoji = "🎮",
                        icon = Icons.Rounded.Extension,
                        accent = BerryPurple,
                        bgColor = BerryPurpleLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_card_games"),
                        onClick = onOpenGames
                    )
                    AdventureCard(
                        titleAr = "المكافآت والتقارير",
                        subtitleAr = "تقدم الطفل والأسبوعي",
                        emoji = "🏆",
                        icon = Icons.Rounded.Assessment,
                        accent = MeadowGreen,
                        bgColor = MeadowGreenLight,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_card_reports"),
                        onClick = onOpenRewardsAndReports
                    )
                }
            }
        }

        // Quick Learning Categories Carousel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ابدأ بسرعة 🚀",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "الكل",
                    style = MaterialTheme.typography.labelLarge,
                    color = SunOrange,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenFlashcards(null) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(WordsAndNumbersCatalog.allCategories, key = { it.id }) { cat ->
                    val learnedCount = cat.items.count { it.id in uiState.learnedIds }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cat.containerColor,
                        modifier = Modifier
                            .width(126.dp)
                            .border(1.5.dp, cat.accentColor.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onOpenFlashcards(cat.id) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = cat.emoji, fontSize = 30.sp)
                            Text(
                                text = cat.titleAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.8f)
                            ) {
                                Text(
                                    text = "$learnedCount/${cat.items.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cat.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Progress Snapshot for Parents
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .clickable(onClick = onOpenRewardsAndReports)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = HoneyGoldDark,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "ملخص إنجازات بطلنا",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "التقرير الكامل ←",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyBlue
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatTile("عربي", "${uiState.snapshot.learnedArabicLetters}/28", SunOrangeLight, SunOrangeDark, Modifier.weight(1f))
                        MiniStatTile("English", "${uiState.snapshot.learnedEnglishLetters}/26", SkyBlueLight, SkyBlue, Modifier.weight(1f))
                        MiniStatTile("كلمات", "${uiState.snapshot.learnedWords + uiState.snapshot.learnedNumbers}", MeadowGreenLight, MeadowGreen, Modifier.weight(1f))
                        MiniStatTile("قصص", "${uiState.snapshot.completedStories}/${StoriesAndRewardsCatalog.stories.size}", CandyPinkLight, CandyPink, Modifier.weight(1f))
                    }
                }
            }
        }

        // Creator Attribution Footer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${stringResource(R.string.app_name)} • ${stringResource(R.string.made_by_credit)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdventureCard(
    titleAr: String,
    subtitleAr: String,
    emoji: String,
    icon: ImageVector,
    accent: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = bgColor,
        shadowElevation = 2.dp,
        modifier = modifier
            .height(152.dp)
            .border(2.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = emoji, fontSize = 24.sp)
                    }
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent.copy(alpha = 0.8f),
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1E293B),
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF475569),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF334155),
            maxLines = 1
        )
    }
}
