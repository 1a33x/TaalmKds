package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.StoriesAndRewardsCatalog
import com.example.data.catalog.WordsAndNumbersCatalog
import com.example.data.model.BadgeDefinition
import com.example.ui.HayaUiState
import com.example.ui.WeeklyDayStat
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleLight
import com.example.ui.theme.CandyPink
import com.example.ui.theme.CandyPinkLight
import com.example.ui.theme.ErrorCoral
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
import com.example.ui.theme.TealSpark

@Composable
fun RewardsAndParentScreen(
    uiState: HayaUiState,
    onBuySticker: (stickerId: String, cost: Int, nameAr: String) -> Unit,
    onUpdateChildName: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectShakerPersona: (com.example.audio.ShakerVoicePersona) -> Unit,
    onPreviewVoice: () -> Unit,
    isGeneratingVoice: Boolean,
    voiceError: String?,
    offlinePackState: com.example.audio.OfflinePackState,
    onRefreshOfflinePack: () -> Unit,
    onDownloadOfflinePack: () -> Unit,
    onCancelOfflinePack: () -> Unit,
    onDeleteOfflinePack: () -> Unit,
    onUpdateEdgeProxyUrl: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onReplayIntro: () -> Unit,
    onResetProgress: () -> Unit,
    onBuildSummaryText: () -> String
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Parent Report, 1 = Badges, 2 = Stickers & Settings
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "المكافآت وتقدم الطفل",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "لوحة الوالدين، التقارير الأسبوعية والشارات",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StarCounterPill(stars = uiState.settings.totalEarnedStars)
        }

        // Playful 3-way Segmented Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HubTabChip("التقارير 📊", selectedTab == 0, SunOrange, Modifier.weight(1f)) { selectedTab = 0 }
            HubTabChip("الشارات 🏅", selectedTab == 1, BerryPurple, Modifier.weight(1f)) { selectedTab = 1 }
            HubTabChip("الملصقات ⚙️", selectedTab == 2, SkyBlue, Modifier.weight(1f)) { selectedTab = 2 }
        }

        Spacer(Modifier.height(8.dp))

        when (selectedTab) {
            0 -> ParentReportTab(
                uiState = uiState,
                onShareReport = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "تقرير تقدم الطفل - هيا يا صغيري")
                        putExtra(Intent.EXTRA_TEXT, onBuildSummaryText())
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة تقرير الطفل"))
                }
            )
            1 -> BadgesTab(uiState = uiState)
            else -> StickersAndSettingsTab(
                uiState = uiState,
                onBuySticker = onBuySticker,
                onUpdateChildName = onUpdateChildName,
                onToggleSound = onToggleSound,
                onSelectShakerPersona = onSelectShakerPersona,
                onPreviewVoice = onPreviewVoice,
                isGeneratingVoice = isGeneratingVoice,
                voiceError = voiceError,
                offlinePackState = offlinePackState,
                onRefreshOfflinePack = onRefreshOfflinePack,
                onDownloadOfflinePack = onDownloadOfflinePack,
                onCancelOfflinePack = onCancelOfflinePack,
                onDeleteOfflinePack = onDeleteOfflinePack,
                onUpdateEdgeProxyUrl = onUpdateEdgeProxyUrl,
                onToggleDarkMode = onToggleDarkMode,
                onReplayIntro = onReplayIntro,
                onResetProgress = onResetProgress
            )
        }
    }
}

@Composable
private fun HubTabChip(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

// ====================================================
// TAB 1: PARENT WEEKLY REPORT & MASTERED CONTENT
// ====================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParentReportTab(
    uiState: HayaUiState,
    onShareReport: () -> Unit
) {
    var selectedDayIndex by remember { mutableIntStateOf(6) } // Default to Today
    val selectedDay = uiState.weeklyStats.getOrNull(selectedDayIndex)
    val totalWordCards = WordsAndNumbersCatalog.allItems.count { it.id.startsWith("ani_") || it.id.startsWith("fr_") || it.id.startsWith("col_") || it.id.startsWith("sh_") || it.id.startsWith("veh_") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Overview Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(SkyBlue, BerryPurple)),
                        RoundedCornerShape(28.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "تقرير بطلنا: ${uiState.settings.childName}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${uiState.level.emoji} ${uiState.level.titleAr} • المستوى ${uiState.level.level}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onShareReport)
                                .testTag("share_report_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Share, contentDescription = "مشاركة التقرير", tint = Color.White)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BannerKpi("النقاط", "${uiState.settings.totalEarnedStars} ⭐", Modifier.weight(1f))
                        BannerKpi("السلسلة", "${uiState.settings.streakDays} يوم", Modifier.weight(1f))
                        BannerKpi("الدقة", "${uiState.accuracyPercent}%", Modifier.weight(1f))
                    }
                }
            }
        }

        // Weekly Bar Chart Card
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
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
                        Text(
                            text = "التقرير الأسبوعي للنشاط 📈",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(shape = RoundedCornerShape(50), color = MeadowGreenLight) {
                            Text(
                                text = "${uiState.weeklyActiveDays}/7 أيام نشطة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MeadowGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    WeeklyBarChart(
                        days = uiState.weeklyStats,
                        selectedIndex = selectedDayIndex,
                        onSelectDay = { selectedDayIndex = it }
                    )

                    if (selectedDay != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                DayDetailMini("اليوم", selectedDay.dayShortAr)
                                DayDetailMini("نجوم", "${selectedDay.starsEarned} ⭐")
                                DayDetailMini("بطاقات", "${selectedDay.itemsLearned}")
                                DayDetailMini("قصص", "${selectedDay.storiesRead}")
                                DayDetailMini("ألعاب", "${selectedDay.gamesPlayed}")
                            }
                        }
                    }

                    // Weekly totals row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WeeklyTotalChip("نجوم الأسبوع", "${uiState.weeklyTotalStars}", HoneyGoldLight, HoneyGoldDark, Modifier.weight(1f))
                        WeeklyTotalChip("بطاقات متقنة", "${uiState.weeklyTotalItems}", SunOrangeLight, SunOrangeDark, Modifier.weight(1f))
                        WeeklyTotalChip("ألعاب منجزة", "${uiState.weeklyTotalGames}", BerryPurpleLight, BerryPurple, Modifier.weight(1f))
                    }
                }
            }
        }

        // Category Mastery Progress Breakdown
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "تفصيل المهارات المتعلمة 📚",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    MasteryProgressRow("الحروف العربية", uiState.snapshot.learnedArabicLetters, 28, SunOrange)
                    MasteryProgressRow("الحروف الإنجليزية", uiState.snapshot.learnedEnglishLetters, 26, SkyBlue)
                    MasteryProgressRow("الأرقام والعد", uiState.snapshot.learnedNumbers, 12, MeadowGreen)
                    MasteryProgressRow("الكلمات والمفردات", uiState.snapshot.learnedWords, totalWordCards, BerryPurple)
                    MasteryProgressRow("القصص الصوتية", uiState.snapshot.completedStories, StoriesAndRewardsCatalog.stories.size, CandyPink)
                }
            }
        }

        // Learned Letters & Words Chips for Parents
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "الحروف والكلمات التي أتقنها طفلك ✨",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (uiState.learnedItems.isEmpty()) {
                        Text(
                            text = "لم يتم إتقان بطاقات بعد. شجّع طفلك على فتح قسم البطاقات التعليمية والضغط على (تعلّمتها! ⭐) لتظهر هنا فوراً!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.learnedItems.take(24).forEach { learned ->
                                val chipColor = when (learned.itemType) {
                                    "arabic_letter" -> SunOrangeLight
                                    "english_letter" -> SkyBlueLight
                                    "number" -> MeadowGreenLight
                                    else -> BerryPurpleLight
                                }
                                Surface(shape = RoundedCornerShape(50), color = chipColor) {
                                    Text(
                                        text = "${learned.labelAr} • ${learned.labelEn}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF1E293B),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyBarChart(
    days: List<WeeklyDayStat>,
    selectedIndex: Int,
    onSelectDay: (Int) -> Unit
) {
    val maxStars = maxOf(10, days.maxOfOrNull { it.starsEarned } ?: 10)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 4.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barCount = days.size.coerceAtLeast(1)
                val slotWidth = size.width / barCount
                val barWidth = (slotWidth * 0.56f).coerceAtMost(38f)

                // Soft baseline
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    start = Offset(0f, size.height - 2f),
                    end = Offset(size.width, size.height - 2f),
                    strokeWidth = 2f
                )

                days.forEachIndexed { idx, stat ->
                    val ratio = (stat.starsEarned.toFloat() / maxStars).coerceIn(0f, 1f)
                    val barHeight = maxOf(10f, ratio * (size.height - 16f))
                    val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val top = size.height - barHeight
                    val color = when {
                        idx == selectedIndex -> SunOrange
                        stat.starsEarned > 0 -> SkyBlue
                        else -> Color(0xFFE2E8F0)
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                }
            }
        }

        // Clickable weekday labels under bars
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            days.forEachIndexed { idx, stat ->
                val isSelected = idx == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) SunOrangeLight else Color.Transparent)
                        .clickable { onSelectDay(idx) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stat.dayShortAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) SunOrangeDark else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                    Text(
                        text = "${stat.starsEarned}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (stat.starsEarned > 0) SkyBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerKpi(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.88f))
    }
}

@Composable
private fun DayDetailMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WeeklyTotalChip(label: String, value: String, bg: Color, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF334155), maxLines = 1)
    }
}

@Composable
private fun MasteryProgressRow(label: String, done: Int, total: Int, color: Color) {
    val safeTotal = total.coerceAtLeast(1)
    val ratio = (done.toFloat() / safeTotal).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("$done / $total", style = MaterialTheme.typography.labelLarge, color = color)
        }
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = color.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round
        )
    }
}

// ====================================================
// TAB 2: ACHIEVEMENT BADGES
// ====================================================
@Composable
private fun BadgesTab(uiState: HayaUiState) {
    val unlockedCount = StoriesAndRewardsCatalog.badges.count {
        it.progressProvider(uiState.snapshot) >= it.target
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = HoneyGoldLight,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, HoneyGold, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🏅", fontSize = 38.sp)
                    Column {
                        Text(
                            text = "فتحت $unlockedCount من ${StoriesAndRewardsCatalog.badges.size} شارات إنجاز!",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF6B4800),
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "استمر في التعلم واللعب لفتح جميع الأوسمة اللامعة!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF8A5E00)
                        )
                    }
                }
            }
        }

        items(StoriesAndRewardsCatalog.badges.size) { idx ->
            val badge: BadgeDefinition = StoriesAndRewardsCatalog.badges[idx]
            val current = badge.progressProvider(uiState.snapshot).coerceAtMost(badge.target)
            val unlocked = current >= badge.target
            val progress = current.toFloat() / badge.target.coerceAtLeast(1)

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shadowElevation = if (unlocked) 4.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (unlocked) 2.5.dp else 1.dp,
                        color = if (unlocked) badge.accentColor else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (unlocked) badge.accentColor.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.16f),
                        modifier = Modifier.size(58.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = badge.emoji,
                                fontSize = 28.sp,
                                color = if (unlocked) badge.accentColor else Color.Gray
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(badge.titleAr, style = MaterialTheme.typography.titleMedium)
                            if (unlocked) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "مفتوحة", tint = MeadowGreen, modifier = Modifier.size(22.dp))
                            } else {
                                Text("$current/${badge.target}", style = MaterialTheme.typography.labelLarge, color = badge.accentColor)
                            }
                        }
                        Text(badge.descAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (unlocked) MeadowGreen else badge.accentColor,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

// ====================================================
// TAB 3: STICKER SHOP & PARENT SETTINGS
// ====================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StickersAndSettingsTab(
    uiState: HayaUiState,
    onBuySticker: (String, Int, String) -> Unit,
    onUpdateChildName: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectShakerPersona: (com.example.audio.ShakerVoicePersona) -> Unit,
    onPreviewVoice: () -> Unit,
    isGeneratingVoice: Boolean,
    voiceError: String?,
    offlinePackState: com.example.audio.OfflinePackState,
    onRefreshOfflinePack: () -> Unit,
    onDownloadOfflinePack: () -> Unit,
    onCancelOfflinePack: () -> Unit,
    onDeleteOfflinePack: () -> Unit,
    onUpdateEdgeProxyUrl: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onReplayIntro: () -> Unit,
    onResetProgress: () -> Unit
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showProxyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Spendable Stars Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = HoneyGoldLight,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, HoneyGold, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("متجر الملصقات الممتعة 🎁", style = MaterialTheme.typography.titleLarge, color = Color(0xFF6B4800))
                        Text("النجوم المتاحة للشراء (لا تنقص من مستواك!)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8A5E00))
                    }
                    Surface(shape = RoundedCornerShape(50), color = Color.White) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(18.dp))
                            Text("${uiState.settings.availableStars}", style = MaterialTheme.typography.titleMedium, color = Color(0xFF6B4800))
                        }
                    }
                }
            }
        }

        // Stickers Grid
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 2
            ) {
                StoriesAndRewardsCatalog.stickers.forEach { stk ->
                    val owned = stk.id in uiState.unlockedStickerIds
                    val canAfford = uiState.settings.availableStars >= stk.costStars
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (owned) stk.accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = 2.dp,
                                color = if (owned) stk.accentColor else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(enabled = !owned && canAfford) {
                                onBuySticker(stk.id, stk.costStars, stk.nameAr)
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(stk.emoji, fontSize = 42.sp)
                            Text(stk.nameAr, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            if (owned) {
                                Surface(shape = RoundedCornerShape(50), color = MeadowGreen) {
                                    Text("مملوك ✓", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            } else {
                                Surface(shape = RoundedCornerShape(50), color = if (canAfford) HoneyGoldLight else MaterialTheme.colorScheme.surfaceVariant) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (canAfford) Icons.Rounded.Star else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (canAfford) HoneyGoldDark else Color.Gray,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text("${stk.costStars}", style = MaterialTheme.typography.labelSmall, color = if (canAfford) Color(0xFF6B4800) else Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Settings Section for Parents
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("إعدادات التطبيق والوالدين ⚙️", style = MaterialTheme.typography.titleLarge)

                    // Child name edit
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showNameDialog = true }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("اسم الطفل", style = MaterialTheme.typography.titleMedium)
                            Text(uiState.settings.childName, style = MaterialTheme.typography.bodySmall, color = SunOrange)
                        }
                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل الاسم", tint = SkyBlue)
                    }

                    // Sound switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = SunOrange)
                            Text("الأصوات والنطق التفاعلي", style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(checked = uiState.settings.soundEnabled, onCheckedChange = onToggleSound)
                    }

                    // Microsoft Edge Neural TTS Voice Selector (Shakir & Hamed, MP3 Offline Pack)
                    val activePersona = com.example.audio.ShakerVoicePersona.entries
                        .find { it.voiceId == uiState.settings.shakerVoiceId }
                        ?: com.example.audio.ShakerVoicePersona.SHAKIR
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SkyBlueLight.copy(alpha = 0.72f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, SkyBlue.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "أصوات Microsoft Edge (MP3) 🎙️",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF0F3D66)
                                    )
                                    Text(
                                        text = "بدون حد يومي (10 طلبات) • تخزين محلي بدون نت",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF2B5B84)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SkyBlue,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable(enabled = !isGeneratingVoice, onClick = onPreviewVoice)
                                        .testTag("preview_shaker_voice_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isGeneratingVoice) {
                                            androidx.compose.material3.CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = "تجربة الصوت", tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                        val previewLabel = if (activePersona == com.example.audio.ShakerVoicePersona.HAMED) "جرّب حامد" else "جرّب شاكر"
                                        Text(
                                            text = if (isGeneratingVoice) "جارٍ التحضير" else previewLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            com.example.audio.ShakerVoicePersona.entries.forEach { persona ->
                                val selected = activePersona == persona
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) SkyBlue else SkyBlue.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSelectShakerPersona(persona) }
                                        .testTag("voice_persona_${persona.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(persona.titleAr, style = MaterialTheme.typography.labelLarge, color = Color(0xFF0F3D66))
                                            Text(persona.subtitleAr, style = MaterialTheme.typography.labelSmall, color = Color(0xFF335C81))
                                        }
                                        if (selected) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "مُفعّل", tint = MeadowGreen, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                }
                            }

                            if (!voiceError.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ErrorCoral.copy(alpha = 0.14f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = voiceError,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF991B1B),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            // Offline Voice Pack Downloader
                            androidx.compose.runtime.LaunchedEffect(uiState.settings.shakerVoiceId) {
                                onRefreshOfflinePack()
                            }
                            val sizeMb = offlinePackState.sizeBytes / (1024f * 1024f)
                            val formattedSize = String.format(java.util.Locale.US, "%.1f MB", sizeMb)

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.5.dp,
                                        color = if (offlinePackState.isFullyDownloaded) MeadowGreen else SunOrange.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (offlinePackState.isFullyDownloaded) "حزمة الصوت جاهزة بدون نت ✓" else "تحميل حزمة الصوت بدون نت 📥",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (offlinePackState.isFullyDownloaded) MeadowGreen else Color(0xFF1E293B)
                                            )
                                            Text(
                                                text = "${offlinePackState.downloadedCount} / ${offlinePackState.totalCount} مقطع • $formattedSize",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF475569)
                                            )
                                        }
                                        if (offlinePackState.downloadedCount > 0 && !offlinePackState.isDownloading) {
                                            TextButton(
                                                onClick = onDeleteOfflinePack,
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("حذف", style = MaterialTheme.typography.labelSmall, color = ErrorCoral)
                                            }
                                        }
                                    }

                                    if (offlinePackState.isDownloading || offlinePackState.downloadedCount > 0) {
                                        LinearProgressIndicator(
                                            progress = { offlinePackState.progress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = if (offlinePackState.isFullyDownloaded) MeadowGreen else SunOrange,
                                            trackColor = SunOrangeLight,
                                            strokeCap = StrokeCap.Round
                                        )
                                    }

                                    if (offlinePackState.currentLabel.isNotBlank()) {
                                        Text(
                                            text = offlinePackState.currentLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SkyBlue,
                                            maxLines = 1
                                        )
                                    }

                                    if (!offlinePackState.completedMessage.isNullOrBlank()) {
                                        Text(
                                            text = offlinePackState.completedMessage,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MeadowGreen
                                        )
                                    }

                                    if (!offlinePackState.errorMessage.isNullOrBlank()) {
                                        Text(
                                            text = offlinePackState.errorMessage,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF991B1B)
                                        )
                                    }

                                    if (offlinePackState.isDownloading) {
                                        Button(
                                            onClick = onCancelOfflinePack,
                                            colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("cancel_voice_pack_button")
                                        ) {
                                            Text("إيقاف التحميل مؤقتاً", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                        }
                                    } else if (!offlinePackState.isFullyDownloaded) {
                                        Button(
                                            onClick = onDownloadOfflinePack,
                                            colors = ButtonDefaults.buttonColors(containerColor = SunOrange),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("download_voice_pack_button")
                                        ) {
                                            Text(
                                                text = if (offlinePackState.downloadedCount > 0) "إكمال تحميل حزمة MP3" else "تحميل حزمة الصوت للاستخدام بدون نت",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            // Optional custom edge-tts HTTP proxy API endpoint
                            val hasProxy = uiState.settings.edgeProxyUrl.isNotBlank()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showProxyDialog = true }
                                    .testTag("configure_edge_proxy_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (hasProxy) "API وسيط (edge-tts): مُفعّل ✓" else "إعداد API وسيط (edge-tts) — اختياري",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF0F3D66),
                                        maxLines = 1
                                    )
                                    Icon(Icons.Rounded.Edit, contentDescription = "تعديل رابط الخادم الوسيط", tint = SkyBlue, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Dark mode toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = BerryPurple)
                            Text("الوضع الليلي الهادئ", style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(checked = uiState.settings.darkMode, onCheckedChange = onToggleDarkMode)
                    }

                    // Replay welcome animation
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SkyBlueLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onReplayIntro)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, tint = SkyBlue)
                            Spacer(Modifier.width(8.dp))
                            Text("إعادة عرض دخولية الشخصيات الكرتونية", style = MaterialTheme.typography.labelLarge, color = SkyBlue)
                        }
                    }

                    // Reset progress safely
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ErrorCoral.copy(alpha = 0.1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { showResetDialog = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ErrorCoral)
                            Spacer(Modifier.width(6.dp))
                            Text("إعادة ضبط التقدم", style = MaterialTheme.typography.labelLarge, color = ErrorCoral)
                        }
                    }
                }
            }
        }

        // About & Creator Credit Card ("صنع بواسطة 1a33x")
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = TealSpark.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = TealSpark, modifier = Modifier.size(28.dp))
                    Column {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(stringResource(R.string.made_by_credit), style = MaterialTheme.typography.labelLarge, color = TealSpark)
                    }
                }
            }
        }
    }

    if (showNameDialog) {
        var tempName by remember(uiState.settings.childName) { mutableStateOf(uiState.settings.childName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("اسم بطلنا الصغير") },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    singleLine = true,
                    label = { Text("اكتب اسم الطفل") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateChildName(tempName)
                    showNameDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("تأكيد إعادة الضبط") },
            text = { Text("هل أنت متأكد من مسح جميع النقاط والتقارير وإعادة البدء من الصفر؟") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral),
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) { Text("نعم، أعد الضبط") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showProxyDialog) {
        var tempUrl by remember(uiState.settings.edgeProxyUrl) { mutableStateOf(uiState.settings.edgeProxyUrl) }
        AlertDialog(
            onDismissRequest = { showProxyDialog = false },
            title = { Text("رابط API وسيط لـ edge-tts") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اختياري: اتركه فارغاً للاتصال المباشر. إذا ظهر خطأ 403، أدخل رابط خادم edge-tts الوسيط (يدعم GET مثل ?text=&voice= أو القالب {text} و {voice} أو POST المتوافق مع OpenAI مثل /v1/audio/speech).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = tempUrl,
                        onValueChange = { tempUrl = it },
                        singleLine = true,
                        label = { Text("https://your-edge-tts-api/tts") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edge_proxy_url_input")
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateEdgeProxyUrl(tempUrl.trim())
                    showProxyDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (tempUrl.isNotBlank()) {
                        TextButton(onClick = {
                            onUpdateEdgeProxyUrl("")
                            showProxyDialog = false
                        }) { Text("مسح", color = ErrorCoral) }
                    }
                    TextButton(onClick = { showProxyDialog = false }) { Text("إلغاء") }
                }
            }
        )
    }
}
