package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.KidsAudioManager
import com.example.data.catalog.StoriesAndRewardsCatalog
import com.example.data.model.StoryItem
import com.example.ui.HayaUiState
import com.example.ui.components.BundledArtwork
import com.example.ui.components.StarCounterPill
import com.example.ui.components.ToyPrimaryButton
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDark
import com.example.ui.theme.HoneyGoldLight
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunOrange

private enum class StoryLangMode { BOTH, AR, EN }

@Composable
fun StoriesScreen(
    uiState: HayaUiState,
    audio: KidsAudioManager,
    onSavePage: (storyId: String, pageIndex: Int) -> Unit,
    onCompleteStory: (StoryItem) -> Unit
) {
    var activeStory by remember { mutableStateOf<StoryItem?>(null) }

    val story = activeStory
    if (story == null) {
        StoryLibraryView(
            uiState = uiState,
            onOpenStory = {
                audio.playPop()
                activeStory = it
            }
        )
    } else {
        BackHandler {
            audio.stopSpeaking()
            activeStory = null
        }
        StoryReaderView(
            story = story,
            audio = audio,
            onBack = {
                audio.stopSpeaking()
                activeStory = null
            },
            onPageChanged = { onSavePage(story.id, it) },
            onFinish = {
                onCompleteStory(story)
                activeStory = null
            }
        )
    }
}

@Composable
private fun StoryLibraryView(
    uiState: HayaUiState,
    onOpenStory: (StoryItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "القصص الصوتية 📖",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "اقرأ واستمع لقصص هادفة بالعربية والإنجليزية",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StarCounterPill(stars = uiState.settings.totalEarnedStars)
            }
        }

        items(StoriesAndRewardsCatalog.stories, key = { it.id }) { story ->
            val progress = uiState.storyProgressMap[story.id]
            val completed = progress?.completed == true

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 5.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, story.accentColor.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .clickable { onOpenStory(story) }
                    .testTag("story_card_${story.id}")
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    ) {
                        BundledArtwork(
                            resId = story.coverRes,
                            contentDescription = story.titleAr,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                    )
                                )
                        )

                        if (completed) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MeadowGreen,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("مكتملة", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "⏱ ${story.durationLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF1E293B),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = story.emoji, fontSize = 28.sp)
                            Column {
                                Text(
                                    text = story.titleAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = story.titleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = story.summaryAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = CircleShape,
                            color = story.accentColor,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "تشغيل القصة",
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
}

@Composable
private fun StoryReaderView(
    story: StoryItem,
    audio: KidsAudioManager,
    onBack: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onFinish: () -> Unit
) {
    var pageIndex by remember(story.id) { mutableIntStateOf(0) }
    var langMode by remember { mutableStateOf(StoryLangMode.BOTH) }
    var autoRead by remember { mutableStateOf(false) }
    val isSpeaking by audio.isSpeaking.collectAsState()

    val page = story.pages[pageIndex]
    val isLastPage = pageIndex == story.pages.lastIndex

    DisposableEffect(Unit) {
        onDispose { audio.stopSpeaking() }
    }

    LaunchedEffect(pageIndex, autoRead) {
        onPageChanged(pageIndex)
        if (autoRead) {
            if (langMode == StoryLangMode.EN) {
                audio.speakEnglish(page.textEn) {
                    if (autoRead && pageIndex < story.pages.lastIndex) {
                        pageIndex++
                    }
                }
            } else {
                audio.speakArabic(page.textAr) {
                    if (autoRead && pageIndex < story.pages.lastIndex) {
                        pageIndex++
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(page.bgTint.copy(alpha = 0.35f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    text = story.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = "صفحة ${pageIndex + 1} من ${story.pages.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = {
                    if (isSpeaking) {
                        autoRead = false
                        audio.stopSpeaking()
                    } else {
                        autoRead = true
                    }
                }
            ) {
                Icon(
                    imageVector = if (autoRead) Icons.Rounded.Stop else Icons.Rounded.AutoStories,
                    contentDescription = "قراءة تلقائية",
                    tint = if (autoRead) SunOrange else SkyBlue
                )
            }
        }

        // Language toggle row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    LangToggleChip("الاثنان", langMode == StoryLangMode.BOTH, story.accentColor) {
                        langMode = StoryLangMode.BOTH
                    }
                    LangToggleChip("عربي", langMode == StoryLangMode.AR, SunOrange) {
                        langMode = StoryLangMode.AR
                    }
                    LangToggleChip("English", langMode == StoryLangMode.EN, SkyBlue) {
                        langMode = StoryLangMode.EN
                    }
                }
            }
        }

        // Story Page Content
        AnimatedContent(
            targetState = pageIndex,
            transitionSpec = {
                (slideInHorizontally { if (targetState > initialState) it / 2 else -it / 2 } + fadeIn())
                    .togetherWith(slideOutHorizontally { if (targetState > initialState) -it / 2 else it / 2 } + fadeOut())
            },
            modifier = Modifier.weight(1f),
            label = "story_page"
        ) { idx ->
            val current = story.pages[idx]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .border(3.dp, Color.White, RoundedCornerShape(28.dp))
                ) {
                    Box {
                        BundledArtwork(
                            resId = current.imageRes,
                            contentDescription = story.titleAr,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.92f),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = current.emoji, fontSize = 26.sp)
                            }
                        }
                    }
                }

                // Text Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, story.accentColor.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (langMode != StoryLangMode.EN) {
                            Text(
                                text = current.textAr,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 30.sp
                            )
                        }
                        if (langMode != StoryLangMode.AR) {
                            Text(
                                text = current.textEn,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SkyBlue,
                                lineHeight = 25.sp
                            )
                        }

                        // Listen buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SunOrange,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { audio.speakArabic(current.textAr) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("اقرأ بالعربية", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SkyBlue,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { audio.speakEnglish(current.textEn) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Read EN", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Moral lesson card on last page
                if (idx == story.pages.lastIndex) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = HoneyGoldLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, HoneyGold, RoundedCornerShape(22.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(28.dp))
                            Column {
                                Text("ماذا تعلمنا من القصة؟", style = MaterialTheme.typography.labelLarge, color = HoneyGoldDark)
                                Text(story.moralAr, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF452F00), textAlign = TextAlign.Start)
                            }
                        }
                    }
                }
            }
        }

        // Page Dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            story.pages.indices.forEach { i ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(if (i == pageIndex) 24.dp else 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (i == pageIndex) story.accentColor else story.accentColor.copy(alpha = 0.25f))
                )
            }
        }

        // Bottom Prev / Next or Finish
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(52.dp)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .clip(CircleShape)
                    .clickable(enabled = pageIndex > 0) {
                        autoRead = false
                        audio.stopSpeaking()
                        audio.playPop()
                        if (pageIndex > 0) pageIndex--
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "الصفحة السابقة",
                        tint = if (pageIndex > 0) MaterialTheme.colorScheme.onSurface else Color.Gray.copy(alpha = 0.4f)
                    )
                }
            }

            if (isLastPage) {
                ToyPrimaryButton(
                    text = "أنهيت القصة! (+25 ⭐)",
                    colorStart = MeadowGreen,
                    colorEnd = Color(0xFF1EA861),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("finish_story_button"),
                    height = 54.dp,
                    onClick = {
                        autoRead = false
                        audio.stopSpeaking()
                        onFinish()
                    }
                )
            } else {
                ToyPrimaryButton(
                    text = "الصفحة التالية",
                    colorStart = story.accentColor,
                    colorEnd = story.accentColor.copy(alpha = 0.85f),
                    modifier = Modifier.weight(1f),
                    height = 54.dp,
                    onClick = {
                        autoRead = false
                        audio.stopSpeaking()
                        audio.playPop()
                        pageIndex++
                    }
                )
            }

            if (!isLastPage) {
                Surface(
                    shape = CircleShape,
                    color = story.accentColor.copy(alpha = 0.16f),
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .clickable {
                            autoRead = false
                            audio.stopSpeaking()
                            audio.playPop()
                            pageIndex++
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "التالي",
                            tint = story.accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LangToggleChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent else Color.Transparent,
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
