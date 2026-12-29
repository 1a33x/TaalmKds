package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.KidsAudioManager
import com.example.data.catalog.WordsAndNumbersCatalog
import com.example.data.model.FlashcardCategory
import com.example.data.model.FlashcardItem
import com.example.ui.HayaUiState
import com.example.ui.components.AudioSpeakButton
import com.example.ui.components.StarCounterPill
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDark
import com.example.ui.theme.HoneyGoldLight
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunOrange

@Composable
fun FlashcardsScreen(
    uiState: HayaUiState,
    initialCategoryId: String?,
    audio: KidsAudioManager,
    onMarkLearned: (FlashcardItem, FlashcardCategory) -> Unit
) {
    var selectedCategoryId by remember(initialCategoryId) { mutableStateOf(initialCategoryId) }
    val selectedCategory = WordsAndNumbersCatalog.allCategories.find { it.id == selectedCategoryId }

    if (selectedCategory == null) {
        CategoryPickerView(
            uiState = uiState,
            onSelectCategory = { cat ->
                audio.playPop()
                audio.speakArabic(cat.titleAr)
                selectedCategoryId = cat.id
            }
        )
    } else {
        BackHandler {
            selectedCategoryId = null
        }
        FlashcardDeckView(
            category = selectedCategory,
            learnedIds = uiState.learnedIds,
            totalStars = uiState.settings.totalEarnedStars,
            audio = audio,
            onBack = { selectedCategoryId = null },
            onMarkLearned = { item -> onMarkLearned(item, selectedCategory) }
        )
    }
}

@Composable
private fun CategoryPickerView(
    uiState: HayaUiState,
    onSelectCategory: (FlashcardCategory) -> Unit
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
                        text = "البطاقات التعليمية 🃏",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "اختر قسماً وتعلّم بالصوت والصورة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StarCounterPill(stars = uiState.settings.totalEarnedStars)
            }
        }

        itemsIndexed(WordsAndNumbersCatalog.allCategories) { _, cat ->
            val learnedCount = cat.items.count { it.id in uiState.learnedIds }
            val progress = if (cat.items.isNotEmpty()) learnedCount.toFloat() / cat.items.size else 0f

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = cat.containerColor,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, cat.accentColor.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { onSelectCategory(cat) }
                    .testTag("category_${cat.id}")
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
                            Text(text = cat.emoji, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = cat.accentColor)
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.titleAr,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "$learnedCount/${cat.items.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = cat.accentColor
                            )
                        }
                        Text(
                            text = cat.titleEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF475569)
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = cat.accentColor,
                            trackColor = Color.White.copy(alpha = 0.7f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlashcardDeckView(
    category: FlashcardCategory,
    learnedIds: Set<String>,
    totalStars: Int,
    audio: KidsAudioManager,
    onBack: () -> Unit,
    onMarkLearned: (FlashcardItem) -> Unit
) {
    var currentIndex by remember(category.id) { mutableIntStateOf(0) }
    var isFlipped by remember(category.id, currentIndex) { mutableStateOf(false) }

    val item = category.items[currentIndex]
    val isLearned = item.id in learnedIds
    val rotationY by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "card_flip"
    )

    LaunchedEffect(item.id) {
        if (category.id == "cat_en_alpha") {
            audio.speakEnglish(item.speakEn)
        } else {
            audio.speakArabic(item.speakAr)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("flashcard_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = category.titleAr,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${currentIndex + 1} من ${category.items.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StarCounterPill(stars = totalStars)
        }

        // Quick-jump chip strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            itemsIndexed(category.items) { idx, card ->
                val selected = idx == currentIndex
                val mastered = card.id in learnedIds
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        selected -> category.accentColor
                        mastered -> MeadowGreen.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surface
                    },
                    modifier = Modifier
                        .size(width = 48.dp, height = 48.dp)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (mastered && !selected) MeadowGreen else category.accentColor.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            audio.playPop()
                            currentIndex = idx
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (card.countValue != null) card.countValue.toString() else card.symbol.take(2),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 3D Flip Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .graphicsLayer {
                    this.rotationY = rotationY
                    cameraDistance = 12f * density
                }
                .clickable {
                    audio.playPop()
                    isFlipped = !isFlipped
                }
                .testTag("flashcard_flip_surface"),
            contentAlignment = Alignment.Center
        ) {
            if (rotationY <= 90f) {
                // FRONT FACE
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .border(3.dp, category.accentColor.copy(alpha = 0.5f), RoundedCornerShape(34.dp))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (isLearned) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MeadowGreen.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MeadowGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("تم التعلم!", style = MaterialTheme.typography.labelMedium, color = MeadowGreen)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (item.colorSwatch != null) {
                                Box(
                                    modifier = Modifier
                                        .size(116.dp)
                                        .clip(CircleShape)
                                        .background(item.colorSwatch)
                                        .border(5.dp, Color.White, CircleShape)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            } else if (item.countValue != null) {
                                Text(
                                    text = item.symbol,
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = category.accentColor
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    repeat(item.countValue) {
                                        Text(text = item.emoji, fontSize = 28.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            } else {
                                Text(
                                    text = item.symbol,
                                    fontSize = if (item.symbol.length > 2) 54.sp else 78.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = category.accentColor
                                )
                                if (item.symbol != item.emoji) {
                                    Text(text = item.emoji, fontSize = 62.sp)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            Text(
                                text = item.titleAr,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = item.titleEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = SkyBlue,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FlipCameraAndroid,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "المس البطاقة لقلبها ورؤية المثال ✨",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                // BACK FACE (un-mirrored!)
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = category.containerColor,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { this.rotationY = 180f }
                        .border(3.dp, category.accentColor, RoundedCornerShape(34.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(text = item.emoji, fontSize = 68.sp)

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "النطق بالعربية: ${item.pronunciationAr}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SunOrange
                                )
                                Text(
                                    text = item.exampleAr,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF1E293B),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "English: ${item.pronunciationEn}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SkyBlue
                                )
                                Text(
                                    text = item.exampleEn,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF1E293B),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Text(
                            text = "المس البطاقة للعودة إلى الأمام",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        }

        // Bilingual Audio Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AudioSpeakButton(
                label = "عربي",
                accentColor = SunOrange,
                contentDescriptionText = stringResource(R.string.cd_listen_arabic),
                modifier = Modifier.weight(1f),
                onClick = { audio.speakArabic(item.speakAr) }
            )
            AudioSpeakButton(
                label = "English",
                accentColor = SkyBlue,
                contentDescriptionText = stringResource(R.string.cd_listen_english),
                modifier = Modifier.weight(1f),
                onClick = { audio.speakEnglish(item.speakEn) }
            )
            AudioSpeakButton(
                label = "معاً",
                accentColor = BerryPurple,
                contentDescriptionText = "استمع باللغتين",
                modifier = Modifier.weight(1f),
                onClick = { audio.speakBilingual(item.titleAr, item.titleEn) }
            )
        }

        // Bottom Controls: Prev / Mark Learned / Next
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(52.dp)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clip(CircleShape)
                    .clickable {
                        audio.playPop()
                        currentIndex = if (currentIndex > 0) currentIndex - 1 else category.items.lastIndex
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "السابق",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (isLearned) MeadowGreen.copy(alpha = 0.2f) else HoneyGoldLight,
                shadowElevation = if (isLearned) 0.dp else 4.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .border(2.dp, if (isLearned) MeadowGreen else HoneyGold, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onMarkLearned(item) }
                    .testTag("mark_learned_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isLearned) Icons.Rounded.CheckCircle else Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (isLearned) MeadowGreen else HoneyGoldDark,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isLearned) "بطاقة متقنة ✓" else "تعلّمتها! (+5 ⭐)",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isLearned) MeadowGreen else Color(0xFF6B4800),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = category.accentColor,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .clickable {
                        audio.playPop()
                        currentIndex = (currentIndex + 1) % category.items.size
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "التالي",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
