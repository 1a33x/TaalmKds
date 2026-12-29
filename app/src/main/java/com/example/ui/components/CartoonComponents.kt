package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.CelebrationOverlayState
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CandyPink
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.HoneyGoldDark
import com.example.ui.theme.HoneyGoldLight
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunOrange
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Loads bundled local drawable assets asynchronously via Coil with preview fallback.
 */
@Composable
fun BundledArtwork(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(id = resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

/**
 * Joyful pill showing the child's total stars with a gentle twinkle animation.
 */
@Composable
fun StarCounterPill(
    stars: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val infinite = rememberInfiniteTransition(label = "star_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = HoneyGoldLight,
        shadowElevation = 2.dp,
        modifier = modifier
            .height(48.dp)
            .border(1.5.dp, HoneyGold.copy(alpha = 0.65f), RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .semantics { contentDescription = "النقاط النجمية: $stars" }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = HoneyGoldDark,
                modifier = Modifier
                    .size(22.dp)
                    .scale(pulse)
            )
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF6B4800)
            )
        }
    }
}

/**
 * Big friendly audio speak pill button meeting 48.dp accessibility target.
 */
@Composable
fun AudioSpeakButton(
    label: String,
    accentColor: Color,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = accentColor,
        shadowElevation = 3.dp,
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

/**
 * Chunky playful button with bouncy gradient and shadow for kids.
 */
@Composable
fun ToyPrimaryButton(
    text: String,
    colorStart: Color,
    colorEnd: Color,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.horizontalGradient(listOf(colorStart, colorEnd)))
            .border(2.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Floating joyful confetti canvas + celebration toast whenever the child earns stars!
 */
@Composable
fun CelebrationOverlay(
    state: CelebrationOverlayState,
    modifier: Modifier = Modifier
) {
    val confettiProgress = remember { Animatable(0f) }
    val particles = remember(state.message, state.visible) {
        val rng = Random(System.currentTimeMillis())
        val palette = listOf(SunOrange, SkyBlue, MeadowGreen, BerryPurple, CandyPink, HoneyGold)
        List(34) {
            ConfettiPiece(
                xRatio = rng.nextFloat(),
                yStart = -0.05f - rng.nextFloat() * 0.25f,
                speed = 0.7f + rng.nextFloat() * 0.9f,
                sway = (rng.nextFloat() - 0.5f) * 0.14f,
                radius = 5f + rng.nextFloat() * 7f,
                color = palette[rng.nextInt(palette.size)]
            )
        }
    }

    LaunchedEffect(state.visible, state.message) {
        if (state.visible) {
            confettiProgress.snapTo(0f)
            confettiProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (state.visible) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = confettiProgress.value
                particles.forEach { piece ->
                    val y = (piece.yStart + p * piece.speed * 1.25f) * size.height
                    val x = (piece.xRatio + sin(p * 8f) * piece.sway) * size.width
                    drawCircle(
                        color = piece.color.copy(alpha = (1f - p * 0.75f).coerceIn(0f, 1f)),
                        radius = piece.radius,
                        center = Offset(x, y)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = state.visible,
            enter = slideInVertically(initialOffsetY = { -it }) + scaleIn(
                spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp, start = 20.dp, end = 20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                modifier = Modifier.border(2.5.dp, HoneyGold, RoundedCornerShape(28.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(HoneyGoldLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = HoneyGoldDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (state.starsAdded > 0) {
                            Text(
                                text = "+${state.starsAdded} نجمة ذهبية ⭐",
                                style = MaterialTheme.typography.labelLarge,
                                color = SunOrange,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val xRatio: Float,
    val yStart: Float,
    val speed: Float,
    val sway: Float,
    val radius: Float,
    val color: Color
)

/**
 * Floating decorative pastel sparkles/bubbles drawn cleanly on Canvas behind screens.
 */
@Composable
fun FloatingSparklesBackground(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(SunOrange, SkyBlue, HoneyGold, MeadowGreen, CandyPink)
) {
    val infinite = rememberInfiniteTransition(label = "bg_float")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val spots = listOf(
            Offset(0.12f, 0.14f) to 28f,
            Offset(0.88f, 0.12f) to 36f,
            Offset(0.08f, 0.48f) to 20f,
            Offset(0.92f, 0.56f) to 26f,
            Offset(0.2f, 0.85f) to 30f,
            Offset(0.82f, 0.88f) to 22f
        )
        spots.forEachIndexed { idx, (rel, r) ->
            val dx = cos(phase + idx * 1.1f) * 14f
            val dy = sin(phase + idx * 0.9f) * 18f
            drawCircle(
                color = colors[idx % colors.size].copy(alpha = 0.10f),
                radius = r,
                center = Offset(rel.x * size.width + dx, rel.y * size.height + dy)
            )
        }
    }
}
