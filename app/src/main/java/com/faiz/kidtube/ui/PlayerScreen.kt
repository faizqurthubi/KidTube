package com.faiz.kidtube.ui

import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.faiz.kidtube.data.CrashLog
import com.faiz.kidtube.data.PlaylistManager
import com.faiz.kidtube.player.PlayerHolder
import com.faiz.kidtube.ui.components.ScrubBar
import com.faiz.kidtube.ui.theme.KidPink
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun PlayerScreen(viewModel: KidTubeViewModel) {
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val playlist by viewModel.playlist.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val safUri by viewModel.safUri.collectAsStateWithLifecycle()

    val safLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) viewModel.onSafFolderChosen(uri)
    }

    // Laporan crash terakhir (kalau ada): tampilkan supaya penyebab
    // force close bisa di-screenshot atau disalin dan dikirim ke developer.
    val context = LocalContext.current
    var crashReport by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { crashReport = CrashLog.readLast(context) }
    if (crashReport != null) {
        val report = crashReport ?: ""
        val clipboardManager = LocalClipboardManager.current
        Dialog(onDismissRequest = { crashReport = null }) {
            Surface(
                shape = MaterialTheme.shapes.large,
                tonalElevation = 6.dp
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        text = "Laporan crash terakhir",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(text = report, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { crashReport = null }) { Text("Tutup") }
                        TextButton(onClick = {
                            clipboardManager.setText(AnnotatedString(report))
                            Toast.makeText(context, "Laporan crash disalin", Toast.LENGTH_SHORT).show()
                        }) { Text("Salin") }
                        TextButton(onClick = { CrashLog.clear(context); crashReport = null }) {
                            Text("Hapus laporan")
                        }
                    }
                }
            }
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = KidPink)
        }
        return
    }

    val currentPlaylist = playlist
    if (videos.isEmpty() || currentPlaylist == null) {
        EmptyStateScreen(
            defaultFolderPath = viewModel.defaultFolderPath,
            safChosen = safUri != null,
            onPickFolder = { safLauncher.launch(null) },
            onRescan = { viewModel.scan() }
        )
        return
    }

    PlayerContent(viewModel = viewModel, playlist = currentPlaylist)
}

@Composable
private fun PlayerContent(
    viewModel: KidTubeViewModel,
    playlist: PlaylistManager,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val likedIds by viewModel.likedIds.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsStateWithLifecycle()
    val reactions by viewModel.reactions.collectAsStateWithLifecycle()

    // Pager infinite: mulai dari tengah, selaras awal ronde.
    val pagerState = rememberPagerState(
        initialPage = playlist.startIndex(),
        pageCount = { playlist.pageCount() }
    )
    val currentPage = pagerState.currentPage
    val currentVideo = playlist.videoForGlobalIndex(currentPage)
    val nextVideo = playlist.videoForGlobalIndex(currentPage + 1)

    // State playback — milik halaman aktif.
    var isPlaying by remember { mutableStateOf(true) }
    var userPaused by remember { mutableStateOf(false) }
    var popTrigger by remember { mutableLongStateOf(0L) }
    var progress by remember { mutableFloatStateOf(0f) }
    var showEmojiSheet by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var skipRequest by remember { mutableLongStateOf(0L) }

    // Satu PlayerHolder untuk seluruh layar (1 instance ExoPlayer).
    // onUnplayable -> minta skip ke video berikutnya.
    val holder = remember {
        PlayerHolder(context) { skipRequest++ }
    }
    DisposableEffect(holder) {
        onDispose { holder.release() }
    }

    // Ganti video saat halaman aktif berubah (play + prefetch next).
    LaunchedEffect(currentVideo?.id) {
        val video = currentVideo ?: return@LaunchedEffect
        holder.play(video.uri, nextVideo?.uri)
        isPlaying = true
        userPaused = false
        progress = 0f
    }

    // File korup / tidak bisa diputar -> skip ke berikutnya.
    LaunchedEffect(skipRequest) {
        if (skipRequest == 0L) return@LaunchedEffect
        val target = (currentPage + 1).coerceAtMost(playlist.pageCount() - 1)
        toastMessage = "Video ini rusak, loncat ke berikutnya ya! 🙈"
        try {
            pagerState.animateScrollToPage(target)
        } catch (_: Exception) {
            // Pager sedang di-swipe manual — abaikan, user sudah pindah.
        }
    }

    // Toast lokal hilang sendiri setelah 2 detik.
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2000)
            toastMessage = null
        }
    }

    // Pause saat app ke background, resume saat kembali (kecuali user sengaja pause).
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    holder.pause()
                    isPlaying = false
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (!userPaused) {
                        holder.resume()
                        isPlaying = true
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Poll posisi player -> progress bar (200ms, cukup halus tanpa boros CPU).
    LaunchedEffect(currentVideo?.id, isPlaying) {
        while (true) {
            val duration = holder.player.duration
            val position = holder.player.currentPosition
            progress = if (duration > 0) {
                (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            // Sinkronkan isPlaying dengan state player yang sebenarnya.
            val actuallyPlaying = holder.player.isPlaying
            if (actuallyPlaying != isPlaying && holder.player.playbackState == Player.STATE_READY) {
                isPlaying = actuallyPlaying
            }
            delay(200)
        }
    }

    // Jaga isPlaying tetap sinkron saat user swipe cepat.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress }.collect { scrolling ->
            if (!scrolling) {
                // Setelah swipe selesai, pastikan video aktif jalan.
                if (!userPaused) {
                    holder.resume()
                    isPlaying = true
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // --- Lapisan video: SATU PlayerView di belakang pager ---
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = holder.player
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // --- Pager vertikal TikTok-style (overlay transparan) ---
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val video = playlist.videoForGlobalIndex(page)
            if (video == null) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black))
            } else {
                val pageOffset =
                    (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = pageOffset.absoluteValue
                // Transisi playful: sedikit scale + fade antar video.
                val scale = (1f - 0.07f * absOffset).coerceIn(0.9f, 1f)
                val alpha = (1f - 0.28f * absOffset).coerceIn(0.6f, 1f)
                val isActivePage = page == currentPage

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                ) {
                    VideoPage(
                        video = video,
                        isActive = isActivePage,
                        isPlaying = if (isActivePage) isPlaying else false,
                        popTrigger = if (isActivePage) popTrigger else 0L,
                        isLiked = video.id in likedIds,
                        isBookmarked = video.id in bookmarkedIds,
                        reactionEmoji = viewModel.reactionFor(video.id),
                        onTogglePlayPause = {
                            if (isPlaying) {
                                holder.pause()
                                userPaused = true
                                isPlaying = false
                            } else {
                                holder.resume()
                                userPaused = false
                                isPlaying = true
                            }
                            popTrigger = System.nanoTime()
                        },
                        onDoubleTapLike = {
                            viewModel.setLiked(video.id, true)
                        },
                        onLikeClick = {
                            viewModel.toggleLike(video.id)
                        },
                        onBookmarkClick = {
                            viewModel.toggleBookmark(video.id)
                            toastMessage = if (video.id in bookmarkedIds) {
                                "Dihapus dari simpanan"
                            } else {
                                "Disimpan! ⭐"
                            }
                        },
                        onCommentClick = { showEmojiSheet = true },
                        onShareClick = {
                            // HANYA animasi — tanpa Intent keluar, tanpa link.
                            toastMessage = "Berhasil dibagikan! 🎉 (hanya di dalam app)"
                        }
                    )
                }
            }
        }

        // --- Progress bar scrub di paling bawah ---
        ScrubBar(
            progress = progress,
            onSeek = { fraction -> holder.seekToFraction(fraction) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        )

        // --- Toast lokal (bukan Toast Android — tampil di dalam app) ---
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
        ) {
            toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.75f), androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = msg,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // --- Bottom sheet emoji ---
        if (showEmojiSheet && currentVideo != null) {
            EmojiSheet(
                selectedEmoji = viewModel.reactionFor(currentVideo.id),
                onEmojiSelected = { emoji ->
                    viewModel.setReaction(currentVideo.id, emoji)
                    toastMessage = "Reaksimu: $emoji"
                },
                onDismiss = { showEmojiSheet = false }
            )
        }
    }
}
