package com.faiz.kidtube.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.faiz.kidtube.ui.components.BouncyButton
import com.faiz.kidtube.ui.theme.KidBlue
import com.faiz.kidtube.ui.theme.KidPink
import com.faiz.kidtube.ui.theme.KidPurple
import com.faiz.kidtube.ui.theme.KidRed
import com.faiz.kidtube.ui.theme.KidYellow
import kotlinx.coroutines.launch

/**
 * Kolom kanan ala TikTok — semua tombol 64dp, bouncy, dengan label kecil.
 *
 * - Avatar: huruf pertama nama video + tombol "+" (tap = animasi centang).
 * - Like: hati; kalau sudah like, merah penuh + pop.
 * - Komentar: buka bottom sheet emoji (tanpa teks).
 * - Simpan: bookmark lokal (DataStore).
 * - Share: HANYA animasi + toast lokal — tanpa Intent keluar.
 * - Piringan musik: berputar terus selama video play, diam saat pause.
 */
@Composable
fun RightActions(
    displayName: String,
    isLiked: Boolean,
    isBookmarked: Boolean,
    reactionEmoji: String?,
    isPlaying: Boolean,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Pop hati saat like berubah — SATU spring, tanpa snapTo: snap mendadak
    // dari 1.0 ke 0.7 itulah yang membuat tombol terasa "patah" / tidak seamless.
    // Warna ikut dianimasikan (putih -> merah) supaya transisi ikon halus.
    val likeScale = remember { Animatable(1f) }
    val likeTint by animateColorAsState(
        targetValue = if (isLiked) KidRed else Color.White,
        animationSpec = tween(180),
        label = "like_tint"
    )
    LaunchedEffect(isLiked) {
        if (isLiked) {
            launch {
                likeScale.animateTo(
                    1.3f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                likeScale.animateTo(
                    1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    // Bayangan teks supaya label tetap terbaca di atas video terang.
    val railLabelStyle = TextStyle(
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.6f),
            offset = Offset(0f, 2f),
            blurRadius = 6f
        )
    )

    // Piringan musik: putar manual dengan Animatable supaya bisa pause.
    val discRotation = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            discRotation.animateTo(
                discRotation.value + 360f,
                animationSpec = tween(durationMillis = 4000, easing = LinearEasing)
            )
        }
    }

    var followed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // --- Avatar + tombol + ---
        Box(contentAlignment = Alignment.BottomCenter) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(KidPurple),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "🎬",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            BouncyButton(
                onClick = { followed = !followed },
                contentDescription = if (followed) "Sudah ikuti" else "Ikuti",
                // Area sentuh 48dp (minimum Android) — visualnya tetap 22dp.
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (followed) KidYellow else KidPink),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (followed) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // --- Like ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BouncyButton(onClick = onLikeClick, contentDescription = "Suka") {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    tint = likeTint,
                    modifier = Modifier
                        .size(36.dp)
                        .scale(likeScale.value)
                )
            }
            Text(
                text = "Suka",
                style = railLabelStyle
            )
        }

        // --- Komentar (emoji) ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BouncyButton(onClick = onCommentClick, contentDescription = "Reaksi") {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Comment,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                    if (reactionEmoji != null) {
                        Text(
                            text = reactionEmoji,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }
            Text(
                text = reactionEmoji ?: "Reaksi",
                style = railLabelStyle
            )
        }

        // --- Simpan / Bookmark ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BouncyButton(onClick = onBookmarkClick, contentDescription = "Simpan") {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = null,
                    tint = if (isBookmarked) KidYellow else Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(
                text = if (isBookmarked) "Tersimpan" else "Simpan",
                style = railLabelStyle
            )
        }

        // --- Share (animasi saja, tanpa Intent keluar) ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BouncyButton(onClick = onShareClick, contentDescription = "Bagikan") {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(
                text = "Bagikan",
                style = railLabelStyle
            )
        }

        // --- Piringan musik berputar ---
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
                .rotate(discRotation.value),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(KidBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = "Musik",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
