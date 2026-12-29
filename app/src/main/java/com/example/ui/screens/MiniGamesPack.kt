package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.KidsAudioManager
import com.example.data.catalog.WordsAndNumbersCatalog
import com.example.data.model.FlashcardItem
import com.example.ui.components.AudioSpeakButton
import com.example.ui.components.ToyPrimaryButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CandyPink
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDark
import com.example.ui.theme.HoneyGoldLight
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunOrange
import kotlinx.coroutines.delay

@Composable
private fun GameTopBar(
    title: String,
    subtitle: String,
    accent: Color,
    onBack: () -> Unit,
    onRestart: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = accent)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onRestart) {
            Icon(Icons.Rounded.Refresh, contentDescription = "إعادة اللعب", tint = accent)
        }
    }
}

@Composable
private fun GameVictoryCard(
    score: Int,
    correct: Int,
    total: Int,
    starsEarned: Int,
    accent: Color,
    onPlayAgain: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(3.dp, HoneyGold, RoundedCornerShape(32.dp))
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("🏆", fontSize = 68.sp)
                Text(
                    text = "أحسنت يا بطل!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = accent
                )
                Text(
                    text = "أجبت على $correct من أصل $total بشكل صحيح",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = HoneyGoldLight
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyGoldDark, modifier = Modifier.size(28.dp))
                        Text(
                            text = "+$starsEarned نجمة • $score نقطة",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF6B4800)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                ToyPrimaryButton(
                    text = "العب مرة أخرى 🔄",
                    colorStart = accent,
                    colorEnd = accent.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onPlayAgain
                )
                ToyPrimaryButton(
                    text = "العودة للألعاب",
                    colorStart = SkyBlue,
                    colorEnd = Color(0xFF1D88D6),
                    modifier = Modifier.fillMaxWidth(),
                    height = 50.dp,
                    onClick = onBack
                )
            }
        }
    }
}

// ==========================================
// 1. MEMORY MATCH GAME
// ==========================================
private data class MemoryTile(
    val id: Int,
    val pairKey: String,
    val content: String,
    val isWord: Boolean,
    val speakAr: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

@Composable
fun MemoryMatchGame(
    audio: KidsAudioManager,
    onBack: () -> Unit,
    onFinish: (score: Int, correct: Int, total: Int, stars: Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    var tiles by remember(seed) { mutableStateOf(buildMemoryDeck()) }
    var selectedIndices by remember(seed) { mutableStateOf<List<Int>>(emptyList()) }
    var moves by remember(seed) { mutableIntStateOf(0) }
    var matches by remember(seed) { mutableIntStateOf(0) }
    var finished by remember(seed) { mutableStateOf(false) }

    val totalPairs = 6

    LaunchedEffect(selectedIndices) {
        if (selectedIndices.size == 2) {
            val (a, b) = selectedIndices
            val tileA = tiles[a]
            val tileB = tiles[b]
            moves++
            delay(500)
            if (tileA.pairKey == tileB.pairKey) {
                audio.playSuccess()
                audio.speakArabic("رائع! ${tileA.speakAr}")
                tiles = tiles.mapIndexed { idx, t ->
                    if (idx == a || idx == b) t.copy(isMatched = true, isFlipped = true) else t
                }
                matches++
                if (matches == totalPairs && !finished) {
                    finished = true
                    val score = maxOf(20, 120 - (moves - totalPairs) * 8)
                    val stars = if (moves <= 10) 25 else 15
                    onFinish(score, totalPairs, totalPairs, stars)
                }
            } else {
                audio.playTryAgain()
                tiles = tiles.mapIndexed { idx, t ->
                    if (idx == a || idx == b) t.copy(isFlipped = false) else t
                }
            }
            selectedIndices = emptyList()
        }
    }

    if (finished) {
        val score = maxOf(20, 120 - (moves - totalPairs) * 8)
        val stars = if (moves <= 10) 25 else 15
        GameVictoryCard(
            score = score,
            correct = totalPairs,
            total = totalPairs,
            starsEarned = stars,
            accent = BerryPurple,
            onPlayAgain = { seed++ },
            onBack = onBack
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GameTopBar(
            title = "لعبة الذاكرة 🧠",
            subtitle = "تطابق $matches/$totalPairs • محاولات: $moves",
            accent = BerryPurple,
            onBack = onBack,
            onRestart = { seed++ }
        )

        LinearProgressIndicator(
            progress = { matches.toFloat() / totalPairs },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = BerryPurple,
            trackColor = BerryPurple.copy(alpha = 0.2f),
            strokeCap = StrokeCap.Round
        )

        Text(
            text = "اقلب بطاقتين وطابق الصورة مع اسمها بالعربية!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(tiles) { idx, tile ->
                val revealed = tile.isFlipped || tile.isMatched
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = when {
                        tile.isMatched -> MeadowGreen.copy(alpha = 0.22f)
                        revealed -> Color.White
                        else -> BerryPurple
                    },
                    shadowElevation = if (revealed) 4.dp else 6.dp,
                    modifier = Modifier
                        .aspectRatio(0.95f)
                        .border(
                            width = 2.dp,
                            color = when {
                                tile.isMatched -> MeadowGreen
                                revealed -> BerryPurple
                                else -> Color.White.copy(alpha = 0.4f)
                            },
                            shape = RoundedCornerShape(22.dp)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(enabled = !revealed && selectedIndices.size < 2) {
                            audio.playPop()
                            tiles = tiles.mapIndexed { i, t -> if (i == idx) t.copy(isFlipped = true) else t }
                            selectedIndices = selectedIndices + idx
                        }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                        if (revealed) {
                            Text(
                                text = tile.content,
                                fontSize = if (tile.isWord) 18.sp else 40.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (tile.isMatched) MeadowGreen else Color(0xFF1E293B),
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text("❓", fontSize = 30.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun buildMemoryDeck(): List<MemoryTile> {
    val pool = (WordsAndNumbersCatalog.animalsCategory.items + WordsAndNumbersCatalog.fruitsCategory.items)
        .shuffled()
        .take(6)
    var idCounter = 0
    return pool.flatMap { item ->
        listOf(
            MemoryTile(idCounter++, item.id, item.emoji, false, item.titleAr),
            MemoryTile(idCounter++, item.id, item.titleAr, true, item.titleAr)
        )
    }.shuffled()
}

// ==========================================
// 2. SOUND & PICTURE QUIZ
// ==========================================
@Composable
fun SoundQuizGame(
    audio: KidsAudioManager,
    onBack: () -> Unit,
    onFinish: (score: Int, correct: Int, total: Int, stars: Int) -> Unit
) {
    val totalRounds = 6
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(seed) {
        val pool = (WordsAndNumbersCatalog.animalsCategory.items +
            WordsAndNumbersCatalog.fruitsCategory.items +
            WordsAndNumbersCatalog.shapesAndTransportCategory.items).shuffled()
        List(totalRounds) { idx ->
            val target = pool[idx % pool.size]
            val distractors = pool.filter { it.id != target.id }.shuffled().take(3)
            Pair(target, (distractors + target).shuffled())
        }
    }

    var roundIndex by remember(seed) { mutableIntStateOf(0) }
    var correctCount by remember(seed) { mutableIntStateOf(0) }
    var selectedId by remember(seed, roundIndex) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }

    val (target, options) = rounds[roundIndex.coerceAtMost(totalRounds - 1)]

    LaunchedEffect(roundIndex, seed) {
        if (!finished) {
            delay(250)
            audio.speakBilingual("أين ${target.titleAr}؟", "Find ${target.titleEn}")
        }
    }

    if (finished) {
        val score = correctCount * 20
        val stars = maxOf(10, correctCount * 4)
        GameVictoryCard(score, correctCount, totalRounds, stars, SkyBlue, { seed++ }, onBack)
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GameTopBar("اختبار الصوت 🔊", "سؤال ${roundIndex + 1} من $totalRounds", SkyBlue, onBack) { seed++ }

        LinearProgressIndicator(
            progress = { (roundIndex + 1).toFloat() / totalRounds },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
            color = SkyBlue,
            trackColor = SkyBlue.copy(alpha = 0.2f),
            strokeCap = StrokeCap.Round
        )

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "أين هو: ${target.titleAr}؟",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Find: ${target.titleEn}",
                    style = MaterialTheme.typography.titleMedium,
                    color = SkyBlue
                )
                AudioSpeakButton(
                    label = "اسمع مرة أخرى",
                    accentColor = SkyBlue,
                    contentDescriptionText = "إعادة نطق الكلمة",
                    onClick = { audio.speakBilingual(target.titleAr, target.titleEn) }
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(options) { _, opt ->
                QuizOptionCard(
                    item = opt,
                    isSelected = selectedId == opt.id,
                    isCorrect = opt.id == target.id,
                    revealed = selectedId != null,
                    onClick = {
                        if (selectedId != null) return@QuizOptionCard
                        selectedId = opt.id
                        if (opt.id == target.id) {
                            correctCount++
                            audio.playSuccess()
                            audio.speakArabic("أحسنت!")
                        } else {
                            audio.playTryAgain()
                            audio.speakArabic("الإجابة هي ${target.titleAr}")
                        }
                    }
                )
            }
        }

        if (selectedId != null) {
            ToyPrimaryButton(
                text = if (roundIndex == totalRounds - 1) "عرض النتيجة 🏆" else "السؤال التالي ←",
                colorStart = SkyBlue,
                colorEnd = Color(0xFF1A84D4),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (roundIndex == totalRounds - 1) {
                        finished = true
                        onFinish(correctCount * 20, correctCount, totalRounds, maxOf(10, correctCount * 4))
                    } else {
                        roundIndex++
                    }
                }
            )
        }
    }
}

@Composable
private fun QuizOptionCard(
    item: FlashcardItem,
    isSelected: Boolean,
    isCorrect: Boolean,
    revealed: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        revealed && isCorrect -> MeadowGreen
        revealed && isSelected && !isCorrect -> ErrorCoral
        else -> SkyBlue.copy(alpha = 0.25f)
    }
    val bgColor = when {
        revealed && isCorrect -> MeadowGreen.copy(alpha = 0.16f)
        revealed && isSelected && !isCorrect -> ErrorCoral.copy(alpha = 0.15f)
        else -> MaterialTheme.colorScheme.surface
    }
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = bgColor,
        shadowElevation = 3.dp,
        modifier = Modifier
            .aspectRatio(1f)
            .border(3.dp, borderColor, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(item.emoji, fontSize = 52.sp)
            if (revealed) {
                Spacer(Modifier.height(6.dp))
                Text(item.titleAr, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

// ==========================================
// 3. FUN COUNTING GAME
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountingGame(
    audio: KidsAudioManager,
    onBack: () -> Unit,
    onFinish: (score: Int, correct: Int, total: Int, stars: Int) -> Unit
) {
    val totalRounds = 5
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(seed) {
        val emojis = listOf("⭐", "🍎", "🎈", "🦋", "🍓", "🌼", "🐝", "🚀")
        List(totalRounds) {
            val count = (2..9).random()
            val choices = (listOf(count) + ((1..10).filter { it != count }.shuffled().take(3))).shuffled()
            Triple(count, emojis[it % emojis.size], choices)
        }
    }

    var roundIndex by remember(seed) { mutableIntStateOf(0) }
    var correctCount by remember(seed) { mutableIntStateOf(0) }
    var selectedNum by remember(seed, roundIndex) { mutableStateOf<Int?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }

    val (count, emoji, choices) = rounds[roundIndex.coerceAtMost(totalRounds - 1)]

    LaunchedEffect(roundIndex, seed) {
        if (!finished) audio.speakArabic("كم عدد هذه الأشياء الجميلة؟")
    }

    if (finished) {
        GameVictoryCard(correctCount * 20, correctCount, totalRounds, maxOf(10, correctCount * 4), MeadowGreen, { seed++ }, onBack)
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GameTopBar("عدّ الأشياء 🔢", "تحدي ${roundIndex + 1} من $totalRounds", MeadowGreen, onBack) { seed++ }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp, MeadowGreen.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("كم عددها؟ Count them!", style = MaterialTheme.typography.titleLarge, color = MeadowGreen)
                Spacer(Modifier.height(18.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(count) {
                        Text(text = emoji, fontSize = 44.sp)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            choices.forEach { num ->
                val isSelected = selectedNum == num
                val isCorrect = num == count
                val revealed = selectedNum != null
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = when {
                        revealed && isCorrect -> MeadowGreen
                        revealed && isSelected && !isCorrect -> ErrorCoral
                        else -> MaterialTheme.colorScheme.surface
                    },
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .border(2.dp, MeadowGreen.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(enabled = !revealed) {
                            selectedNum = num
                            if (num == count) {
                                correctCount++
                                audio.playSuccess()
                                audio.speakArabic("ممتاز! الرقم $count")
                            } else {
                                audio.playTryAgain()
                                audio.speakArabic("العدد الصحيح هو $count")
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = num.toString(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (revealed && (isCorrect || isSelected)) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (selectedNum != null) {
            ToyPrimaryButton(
                text = if (roundIndex == totalRounds - 1) "إنهاء التحدي 🏆" else "التالي ←",
                colorStart = MeadowGreen,
                colorEnd = Color(0xFF1EA861),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (roundIndex == totalRounds - 1) {
                        finished = true
                        onFinish(correctCount * 20, correctCount, totalRounds, maxOf(10, correctCount * 4))
                    } else roundIndex++
                }
            )
        }
    }
}

// ==========================================
// 4. COLOR MATCH GAME
// ==========================================
@Composable
fun ColorMatchGame(
    audio: KidsAudioManager,
    onBack: () -> Unit,
    onFinish: (score: Int, correct: Int, total: Int, stars: Int) -> Unit
) {
    val totalRounds = 5
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(seed) {
        val pool = WordsAndNumbersCatalog.colorsCategory.items.shuffled()
        List(totalRounds) { i ->
            val target = pool[i % pool.size]
            val opts = (pool.filter { it.id != target.id }.shuffled().take(3) + target).shuffled()
            Pair(target, opts)
        }
    }
    var roundIndex by remember(seed) { mutableIntStateOf(0) }
    var correctCount by remember(seed) { mutableIntStateOf(0) }
    var selectedId by remember(seed, roundIndex) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }

    val (target, options) = rounds[roundIndex.coerceAtMost(totalRounds - 1)]

    LaunchedEffect(roundIndex, seed) {
        if (!finished) audio.speakBilingual("أين ${target.titleAr}؟", "Tap ${target.titleEn}")
    }

    if (finished) {
        GameVictoryCard(correctCount * 20, correctCount, totalRounds, maxOf(10, correctCount * 4), CandyPink, { seed++ }, onBack)
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GameTopBar("بطل الألوان 🎨", "لون ${roundIndex + 1} من $totalRounds", CandyPink, onBack) { seed++ }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("اختر ${target.titleAr}", style = MaterialTheme.typography.headlineMedium)
                Text(target.titleEn, style = MaterialTheme.typography.titleLarge, color = CandyPink)
                AudioSpeakButton(
                    label = "اسمع اسم اللون",
                    accentColor = CandyPink,
                    contentDescriptionText = "سماع اسم اللون",
                    onClick = { audio.speakBilingual(target.titleAr, target.titleEn) }
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(options) { _, opt ->
                val revealed = selectedId != null
                val isCorrect = opt.id == target.id
                val isSelected = selectedId == opt.id
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .aspectRatio(1f)
                        .border(
                            width = if (revealed && (isCorrect || isSelected)) 4.dp else 2.dp,
                            color = when {
                                revealed && isCorrect -> MeadowGreen
                                revealed && isSelected -> ErrorCoral
                                else -> Color.Transparent
                            },
                            shape = RoundedCornerShape(26.dp)
                        )
                        .clip(RoundedCornerShape(26.dp))
                        .clickable(enabled = !revealed) {
                            selectedId = opt.id
                            if (isCorrect) {
                                correctCount++
                                audio.playSuccess()
                                audio.speakArabic("صحيح! ${target.titleAr}")
                            } else {
                                audio.playTryAgain()
                                audio.speakArabic("هذا ليس ${target.titleAr}")
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(opt.colorSwatch ?: CandyPink)
                                .border(4.dp, Color.White, CircleShape)
                        )
                        if (revealed) {
                            Spacer(Modifier.height(6.dp))
                            Text(opt.titleEn, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        if (selectedId != null) {
            ToyPrimaryButton(
                text = if (roundIndex == totalRounds - 1) "عرض النتيجة 🏆" else "اللون التالي ←",
                colorStart = CandyPink,
                colorEnd = Color(0xFFE03D72),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (roundIndex == totalRounds - 1) {
                        finished = true
                        onFinish(correctCount * 20, correctCount, totalRounds, maxOf(10, correctCount * 4))
                    } else roundIndex++
                }
            )
        }
    }
}

// ==========================================
// 5. MISSING LETTER BUILDER
// ==========================================
private data class MissingLetterChallenge(
    val emoji: String,
    val promptWord: String,
    val fullWord: String,
    val missingChar: String,
    val choices: List<String>,
    val isEnglish: Boolean,
    val hintAr: String
)

@Composable
fun MissingLetterGame(
    audio: KidsAudioManager,
    onBack: () -> Unit,
    onFinish: (score: Int, correct: Int, total: Int, stars: Int) -> Unit
) {
    val allChallenges = remember {
        listOf(
            MissingLetterChallenge("🦁", "ـسَد", "أسد", "أ", listOf("أ", "ب", "ت", "ج"), false, "ملك الغابة"),
            MissingLetterChallenge("🍎", "A _ P L E", "APPLE", "P", listOf("P", "B", "M", "K"), true, "تفاحة"),
            MissingLetterChallenge("🌙", "ـمَر", "قمر", "ق", listOf("ق", "س", "د", "ل"), false, "ينير في الليل"),
            MissingLetterChallenge("🐱", "C _ T", "CAT", "A", listOf("A", "O", "E", "U"), true, "قطة لطيفة"),
            MissingLetterChallenge("☀️", "ـمْس", "شمس", "ش", listOf("ش", "ع", "ف", "ر"), false, "دافئة ومشرقة"),
            MissingLetterChallenge("⭐", "S T _ R", "STAR", "A", listOf("A", "I", "U", "O"), true, "نجمة لامعة")
        )
    }

    var seed by remember { mutableIntStateOf(0) }
    val challenges = remember(seed) { allChallenges.shuffled() }
    var roundIndex by remember(seed) { mutableIntStateOf(0) }
    var correctCount by remember(seed) { mutableIntStateOf(0) }
    var selectedChar by remember(seed, roundIndex) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }

    val ch = challenges[roundIndex.coerceAtMost(challenges.lastIndex)]

    LaunchedEffect(roundIndex, seed) {
        if (!finished) audio.speakArabic("اختر الحرف الناقص لكلمة ${ch.hintAr}")
    }

    if (finished) {
        GameVictoryCard(correctCount * 20, correctCount, challenges.size, maxOf(12, correctCount * 4), SunOrange, { seed++ }, onBack)
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GameTopBar("أكمل الحرف ✏️", "كلمة ${roundIndex + 1} من ${challenges.size}", SunOrange, onBack) { seed++ }

        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.5.dp, SunOrange.copy(alpha = 0.4f), RoundedCornerShape(30.dp))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(ch.emoji, fontSize = 78.sp)
                Spacer(Modifier.height(10.dp))
                Text(ch.hintAr, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (selectedChar != null) ch.fullWord else ch.promptWord,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selectedChar == ch.missingChar) MeadowGreen else SunOrange,
                    letterSpacing = if (ch.isEnglish) 4.sp else 0.sp
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ch.choices.forEach { letter ->
                val revealed = selectedChar != null
                val isCorrect = letter == ch.missingChar
                val isSelected = selectedChar == letter
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = when {
                        revealed && isCorrect -> MeadowGreen
                        revealed && isSelected && !isCorrect -> ErrorCoral
                        else -> MaterialTheme.colorScheme.surface
                    },
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(74.dp)
                        .border(2.dp, SunOrange.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(enabled = !revealed) {
                            selectedChar = letter
                            if (isCorrect) {
                                correctCount++
                                audio.playSuccess()
                                if (ch.isEnglish) audio.speakEnglish(ch.fullWord) else audio.speakArabic(ch.fullWord)
                            } else {
                                audio.playTryAgain()
                                audio.speakArabic("الحرف الصحيح هو ${ch.missingChar}")
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = letter,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (revealed && (isCorrect || isSelected)) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (selectedChar != null) {
            ToyPrimaryButton(
                text = if (roundIndex == challenges.lastIndex) "عرض النتيجة 🏆" else "الكلمة التالية ←",
                colorStart = SunOrange,
                colorEnd = Color(0xFFFF9B2E),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (roundIndex == challenges.lastIndex) {
                        finished = true
                        onFinish(correctCount * 20, correctCount, challenges.size, maxOf(12, correctCount * 4))
                    } else roundIndex++
                }
            )
        }
    }
}
