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
import com.faiz.kidtube.ui.theme.KidPink
import com.faiz.kidtube.ui.theme.KidYellow
import kotlin.math.roundToInt

/**
 * Progress bar tipis di paling bawah, BISA di-scrub.
 * Area sentuh 28dp (mudah diraih jari anak), garis visual hanya 5dp.
 * Drag horizontal -> [onSeek] dengan fraction 0..1.
 */
@Composable
fun ScrubBar(
    progress: Float, // 0..1
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    var dragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    val shown = if (dragging) dragProgress else progress.coerceIn(0f, 1f)
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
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
