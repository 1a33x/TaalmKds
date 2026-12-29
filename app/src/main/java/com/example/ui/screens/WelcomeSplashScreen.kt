package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.KidsAudioManager
import com.example.ui.components.BundledArtwork
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CandyPink
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldLight
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SunOrange
import com.example.ui.theme.SunOrangeDark
import com.example.ui.theme.SunOrangeLight
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen animated welcome entrance displayed EVERY time the app opens.
 * Cute cartoon characters (Leo & Boo) bounce, wave, sparkle, and greet the child with voice!
 */
@Composable
fun WelcomeSplashScreen(
    childName: String,
    audio: KidsAudioManager,
    onStartClick: () -> Unit
) {
    var stage by remember { mutableIntStateOf(0) }
    var tapBounce by remember { mutableStateOf(false) }

    val greetings = remember(childName) {
        listOf(
            "مرحباً يا $childName! هيا نتعلم ونمرح معاً!",
            "أهلاً بك يا بطل! أنا ليو وصديقتي بو مستعدان للمغامرة!",
            "Hello little hero! Let's learn Arabic and English together!"
        )
    }
    var greetingIndex by remember { mutableIntStateOf(0) }

    // Staggered cheerful entrance sequence
    LaunchedEffect(Unit) {
        delay(120)
        stage = 1
        delay(320)
        stage = 2
        delay(350)
        stage = 3
        delay(420)
        // Speak a warm greeting matching the selected persona and offline cache key
        val welcomeGreeting = when (audio.selectedPersona) {
            com.example.audio.ShakerVoicePersona.SHAKIR ->
                "مرحباً يا $childName. أنا شاكر، أهلاً بك في تطبيق هيا يا صغيري. هيا نتعلم معاً بهدوء ومرح."
            com.example.audio.ShakerVoicePersona.HAMED ->
                "مرحباً يا $childName. أنا حامد، أهلاً بك في تطبيق هيا يا صغيري. هيا نتعلم معاً بهدوء ومرح."
        }
        audio.speakArabic(welcomeGreeting)
    }

    LaunchedEffect(tapBounce) {
        if (tapBounce) {
            delay(350)
            tapBounce = false
        }
    }

    val infinite = rememberInfiniteTransition(label = "welcome_motion")
    val mascotFloatY by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val mascotTilt by infinite.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )
    val starOrbit by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )
    val btnPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "btnPulse"
    )
    val badgeWave by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SkyBlueLight,
                        Color(0xFFFFF8E8),
                        SunOrangeLight
                    )
                )
            )
            .systemBarsPadding()
    ) {
        // Orbiting colorful sparkles & bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = listOf(HoneyGold, CandyPink, SkyBlue, MeadowGreen, SunOrange, BerryPurple)
            for (i in 0..11) {
                val angle = starOrbit + i * (6.28318f / 12f)
                val rx = size.width * (0.34f + (i % 3) * 0.08f)
                val ry = size.height * (0.28f + (i % 2) * 0.14f)
                val cx = size.width / 2f + cos(angle) * rx
                val cy = size.height * 0.43f + sin(angle) * ry
                drawCircle(
                    color = colors[i % colors.size].copy(alpha = 0.25f),
                    radius = (10 + (i % 4) * 5).toFloat(),
                    center = Offset(cx, cy)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top playful brand ribbon
            AnimatedVisibility(
                visible = stage >= 1,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn()
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 4.dp,
                    modifier = Modifier.border(2.dp, HoneyGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SunOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = SunOrangeDark
                        )
                        Text(
                            text = "👋",
                            fontSize = 20.sp,
                            modifier = Modifier.rotate(badgeWave)
                        )
                    }
                }
            }

            // Center animated mascot duo card (interactive tap!)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedVisibility(
                    visible = stage >= 1,
                    enter = scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn()
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = mascotFloatY.dp)
                            .graphicsLayer {
                                rotationZ = mascotTilt
                                val extraScale = if (tapBounce) 1.09f else 1f
                                scaleX = extraScale
                                scaleY = extraScale
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                tapBounce = true
                                greetingIndex = (greetingIndex + 1) % greetings.size
                                audio.playPop()
                                val line = greetings[greetingIndex]
                                if (greetingIndex == 2) {
                                    audio.speakEnglish(line)
                                } else {
                                    audio.speakArabic(line)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Radiant soft halo
                        Box(
                            modifier = Modifier
                                .size(280.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            HoneyGold.copy(alpha = 0.45f),
                                            Color.White.copy(alpha = 0.0f)
                                        )
                                    )
                                )
                        )

                        Surface(
                            shape = RoundedCornerShape(36.dp),
                            shadowElevation = 12.dp,
                            color = Color.White,
                            modifier = Modifier
                                .size(256.dp)
                                .border(4.dp, Color.White, RoundedCornerShape(36.dp))
                        ) {
                            BundledArtwork(
                                resId = R.drawable.img_welcome_mascot,
                                contentDescription = stringResource(R.string.cd_mascot_welcome),
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Cute tap-to-talk badge floating on corner
                        Surface(
                            shape = CircleShape,
                            color = SkyBlue,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-6).dp, y = (-6).dp)
                                .size(54.dp)
                                .border(3.dp, Color.White, CircleShape)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_listen_arabic),
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                // Speech bubble greeting
                AnimatedVisibility(
                    visible = stage >= 2,
                    enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White.copy(alpha = 0.95f),
                            shadowElevation = 4.dp,
                            modifier = Modifier.border(2.dp, SkyBlue.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "أهلاً يا $childName!",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = SunOrangeDark,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.welcome_subtitle),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "المس ليو وبو لتسمع تحيتهما ✨",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SkyBlue,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Bilingual teaser pills
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniFeaturePill("أ ب ت", SunOrange)
                            MiniFeaturePill("A B C", SkyBlue)
                            MiniFeaturePill("١ ٢ ٣", MeadowGreen)
                            MiniFeaturePill("⭐", HoneyGold)
                        }
                    }
                }
            }

            // Bottom Start Adventure CTA + Creator Credit ("صنع بواسطة 1a33x")
            AnimatedVisibility(
                visible = stage >= 3,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        shadowElevation = 8.dp,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .scale(btnPulse)
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SunOrange, Color(0xFFFFA02E))
                                )
                            )
                            .border(2.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(30.dp))
                            .clickable(onClick = onStartClick)
                            .testTag("welcome_start_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = stringResource(R.string.welcome_start_btn),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = stringResource(R.string.made_by_credit),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniFeaturePill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        modifier = Modifier.border(1.5.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (color == HoneyGold) Color(0xFF9C6D00) else color,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}
