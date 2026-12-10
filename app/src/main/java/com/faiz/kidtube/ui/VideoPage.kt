package com.faiz.kidtube.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faiz.kidtube.data.VideoItem
import com.faiz.kidtube.ui.components.HeartBurst
import com.faiz.kidtube.ui.components.HeartBurstOverlay
import com.faiz.kidtube.ui.components.PlayPausePop
import kotlinx.coroutines.delay

/**
 * Satu halaman video (overlay di atas PlayerView yang shared).
 * Video-nya sendiri dirender PlayerView di belakang pager — halaman ini
 * transparan, berisi: tap gestures, tombol kanan, nama + caption bawah.
 *
 * - Tap sekali = pause/play (+ ikon pop besar).
 * - Double tap = like + hati meledak di titik sentuh + confetti.
 * - Tombol kanan hanya aktif saat halaman ini yang aktif.
 */
@Composable
fun VideoPage(
    video: VideoItem,
    isActive: Boolean,
    isPlaying: Boolean,
    popTrigger: Long,
    isLiked: Boolean,
    isBookmarked: Boolean,
    reactionEmoji: String?,
    onTogglePlayPause: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onLikeClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bursts = remember { mutableStateListOf<HeartBurst>() }

    // Bersihkan burst lama supaya tidak menumpuk.
    LaunchedEffect(bursts.size) {
        if (bursts.isNotEmpty()) {
            delay(1000)
            if (bursts.isNotEmpty()) bursts.removeAt(0)
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(video.id) {
                    detectTapGestures(
                        onTap = {
                            if (isActive) onTogglePlayPause()
                        },
                        onDoubleTap = { offset ->
                            if (!isActive) return@detectTapGestures
                            // SATU efek per gesture (ala TikTok): hati besar di
                            // titik sentuh. DULU ditambah hujan confetti emoji
                            // di atasnya — itu yang terasa AI slop.
                            bursts.add(HeartBurst(id = System.nanoTime(), offset = offset))
                            onDoubleTapLike()
                        }
                    )
                }
        ) {
            // Gradasi bawah supaya teks terbaca di atas video terang.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.55f)
                            )
                        )
                    )
            )

            // --- Kolom kanan ---
            RightActions(
                displayName = video.displayName,
                isLiked = isLiked,
                isBookmarked = isBookmarked,
                reactionEmoji = reactionEmoji,
                isPlaying = isPlaying && isActive,
                onLikeClick = {
                    if (!isActive) return@RightActions
                    onLikeClick()
                },
                onCommentClick = { if (isActive) onCommentClick() },
                onBookmarkClick = { if (isActive) onBookmarkClick() },
                onShareClick = { if (isActive) onShareClick() },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp, bottom = 120.dp)
            )

            // --- Nama + caption bawah ---
            // Bayangan teks supaya tetap terbaca walau video di belakangnya terang.
            val captionShadow = Shadow(
                color = Color.Black.copy(alpha = 0.6f),
                offset = Offset(0f, 2f),
                blurRadius = 6f
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.78f)
                    .padding(start = 16.dp, end = 8.dp, bottom = 44.dp)
            ) {
                Text(
                    text = "🎬 ${video.displayName}",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(shadow = captionShadow)
                )
                Text(
                    text = video.caption,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                    style = TextStyle(shadow = captionShadow)
                )
                if (reactionEmoji != null) {
                    Text(
                        text = "Reaksimu: $reactionEmoji",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp),
                        style = TextStyle(shadow = captionShadow)
                    )
                }
            }

            // --- Ikon play/pause pop di tengah ---
            if (isActive) {
                PlayPausePop(
                    isPlaying = isPlaying,
                    trigger = popTrigger,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // --- Ledakan hati ---
            HeartBurstOverlay(bursts = bursts.toList())
        }
    }
}
