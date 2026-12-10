package com.faiz.kidtube.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import com.faiz.kidtube.ui.theme.KidRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

// ---------------------------------------------------------------------------
// Play / Pause pop — ikon di tengah dalam lingkaran gelap (ala TikTok).
// DULU: Icon polos + graphicsLayer shadowElevation -> bayangan kotak
// persegi panjang di sekeliling segitiga ("kotoran hasil crop", terlihat
// jelas di atas video terang). Sekarang: scrim lingkaran + ikon putih,
// tanpa shadowElevation sama sekali.
// ---------------------------------------------------------------------------
@Composable
fun PlayPausePop(
    isPlaying: Boolean,
    trigger: Long, // berubah setiap tap -> animasi jalan ulang
    modifier: Modifier = Modifier,
) {
    // trigger == 0 artinya belum pernah di-tap: jangan tampilkan apa-apa.
    if (trigger == 0L) return
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        scale.snapTo(0.7f)
        alpha.snapTo(0f)
        launch {
            scale.animateTo(
                1.05f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            scale.animateTo(1f, animationSpec = tween(100))
        }
        launch { alpha.animateTo(1f, animationSpec = tween(100)) }
        delay(380)
        launch { alpha.animateTo(0f, animationSpec = tween(200)) }
    }

    Box(
        modifier = modifier
            .size(96.dp)
            .scale(scale.value)
            .alpha(alpha.value),
        contentAlignment = Alignment.Center
    ) {
        // Lingkaran gelap di belakang ikon — bukan bayangan kotak.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
        )
        Icon(
            imageVector = if (isPlaying) Icons.Filled.PlayArrow else Icons.Filled.Pause,
            contentDescription = if (isPlaying) "Play" else "Pause",
            tint = Color.White,
            modifier = Modifier.size(56.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// Heart burst — hati besar di titik double-tap, membesar lalu mengecil + fade.
// ---------------------------------------------------------------------------
data class HeartBurst(
    val id: Long,
    val offset: Offset,
)

@Composable
fun BoxScope.HeartBurstOverlay(bursts: List<HeartBurst>) {
    val density = LocalDensity.current
    bursts.forEach { burst ->
        val scale = remember(burst.id) { Animatable(0.3f) }
        val alpha = remember(burst.id) { Animatable(0f) }
        val rise = remember(burst.id) { Animatable(0f) }
        LaunchedEffect(burst.id) {
            launch {
                scale.animateTo(
                    1.35f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                scale.animateTo(1f, animationSpec = tween(140))
            }
            launch { alpha.animateTo(1f, animationSpec = tween(100)) }
            launch { rise.animateTo(-90f, animationSpec = tween(750, easing = FastOutSlowInEasing)) }
            delay(650)
            launch { alpha.animateTo(0f, animationSpec = tween(250)) }
        }
        with(density) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = KidRed,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (burst.offset.x - 55.dp.toPx()).roundToInt(),
                            (burst.offset.y - 55.dp.toPx() + rise.value.dp.toPx()).roundToInt()
                        )
                    }
                    .size(110.dp)
                    .scale(scale.value)
                    .alpha(alpha.value)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Confetti emoji — bintang / hati / balon melayang ke atas lalu hilang.
// ---------------------------------------------------------------------------
data class ConfettiParticle(
    val id: Long,
    val emoji: String,
    val startX: Float, // px, relatif terhadap lebar layar — dipakai pemanggil via offset
    val driftX: Float,
    val sizeSp: Float,
)

@Composable
fun BoxScope.ConfettiOverlay(
    particles: List<ConfettiParticle>,
    anchor: Offset, // titik awal (px) — biasanya posisi tombol like
) {
    particles.forEach { p ->
        val rise = remember(p.id) { Animatable(0f) }
        val alpha = remember(p.id) { Animatable(1f) }
        val rotation = remember(p.id) { Animatable(0f) }
        val targetRise = remember(p.id) { -260f - Random(p.id).nextFloat() * 180f }
        LaunchedEffect(p.id) {
            launch { rise.animateTo(targetRise, animationSpec = tween(900, easing = FastOutSlowInEasing)) }
            launch { rotation.animateTo(Random(p.id).nextFloat() * 120f - 60f, animationSpec = tween(900)) }
            delay(620)
            launch { alpha.animateTo(0f, animationSpec = tween(280)) }
        }
        Text(
            text = p.emoji,
            fontSize = p.sizeSp.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .offset {
                    IntOffset(
                        (anchor.x + p.startX + p.driftX * (-rise.value / 300f)).roundToInt(),
                        (anchor.y + rise.value).roundToInt()
                    )
                }
                .rotate(rotation.value)
                .alpha(alpha.value)
        )
    }
}

/** Bangkitkan 12 partikel confetti acak di sekitar satu titik. */
fun makeConfetti(anchorId: Long): List<ConfettiParticle> {
    val emojis = listOf("⭐", "❤️", "🎈", "💖", "✨", "🌟", "💜", "🎉")
    val rnd = Random(anchorId)
    return (0 until 12).map { i ->
        ConfettiParticle(
            id = anchorId + i,
            emoji = emojis[rnd.nextInt(emojis.size)],
            startX = (rnd.nextFloat() - 0.5f) * 160f,
            driftX = (rnd.nextFloat() - 0.5f) * 120f,
            sizeSp = 22f + rnd.nextFloat() * 18f,
        )
    }
}

// ---------------------------------------------------------------------------
// Small helper: teks emoji besar yang bisa dipakai di avatar / disc.
// ---------------------------------------------------------------------------
@Composable
fun BigEmoji(text: String, sizeSp: Float = 28f) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    Text(
        text = text,
        fontSize = sizeSp.sp,
        modifier = Modifier.alpha(if (visible) 1f else 0f)
    )
}
