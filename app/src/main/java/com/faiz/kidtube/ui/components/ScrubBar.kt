package com.faiz.kidtube.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.faiz.kidtube.ui.theme.KidPink
import com.faiz.kidtube.ui.theme.KidYellow
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Progress bar tipis di paling bawah, BISA di-scrub.
 * Area sentuh 48dp (minimum Android, aturan ui-ux-pro-max), garis visual
 * hanya 5dp. Tap tetap tembus ke pager di bawahnya (hanya drag horizontal
 * yang ditangkap), jadi play/pause dan swipe tidak terganggu.
 * Drag horizontal -> [onSeek] dengan fraction 0..1.
 *
 * Progress di-poll SENDIRI dari [player] (200ms) — dulu progress di-poll
 * di level layar dan setiap tick me-recompose SELURUH layar termasuk pager,
 * sehingga scroll terasa tersendat. Sekarang tick hanya me-recompose bar ini.
 */
@Composable
fun ScrubBar(
    player: Player,
    videoId: String?,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    var dragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    var progress by remember { mutableFloatStateOf(0f) }

    // Reset saat ganti video; lalu poll posisi player 5x/detik.
    LaunchedEffect(videoId) { progress = 0f }
    LaunchedEffect(player) {
        while (true) {
            val duration = player.duration
            val position = player.currentPosition
            progress = if (duration > 0) {
                (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            delay(200)
        }
    }

    val shown = if (dragging) dragProgress else progress.coerceIn(0f, 1f)
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        dragging = true
                        dragProgress = progress.coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        dragging = false
                        onSeek(dragProgress)
                    },
                    onDragCancel = { dragging = false },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val fraction = (dragProgress + dragAmount / widthPx)
                            .coerceIn(0f, 1f)
                        dragProgress = fraction
                        onSeek(fraction)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(Color.White.copy(alpha = 0.35f), CircleShape)
        )
        // Progress terisi
        Box(
            modifier = Modifier
                .fillMaxWidth(shown)
                .height(5.dp)
                .background(KidPink, CircleShape)
                .align(Alignment.CenterStart)
        )
        // Dot kuning di ujung (lebih besar saat drag)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset {
                    val dotPx = with(density) { (if (dragging) 18.dp else 12.dp).toPx() }
                    IntOffset(((widthPx - dotPx) * shown).roundToInt(), 0)
                }
                .size(if (dragging) 18.dp else 12.dp)
                .clip(CircleShape)
                .background(KidYellow)
        )
    }
}
