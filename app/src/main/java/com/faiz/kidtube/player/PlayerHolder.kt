package com.faiz.kidtube.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Satu ExoPlayer yang dipakai ulang untuk semua halaman.
 *
 * Kenapa 1 player, bukan 1 player per halaman?
 *  - Spesifikasi: maksimal 2–3 instance (halaman aktif + prefetch).
 *    Satu player yang di-reuse = 1 instance, jauh di bawah batas,
 *    tanpa jank saat pindah halaman dan tanpa bocor memori.
 *  - Prefetch halaman berikutnya dilakukan ExoPlayer sendiri lewat
 *    playlist 2 item: [current, next] — next sudah di-buffer sebelum
 *    halaman aktif pindah, tapi player tetap 1.
 *  - Looping: REPEAT_MODE_ONE, jadi video berputar sampai anak swipe.
 *
 * File korup: onPlayerError -> [onUnplayable] dipanggil, UI skip
 * ke video berikutnya (tidak stuck di layar hitam).
 */
class PlayerHolder(
    private val context: Context,
    private val onUnplayable: () -> Unit,
) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
        playWhenReady = true
        addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                // Jangan crash / stuck — beri tahu UI untuk skip.
                onUnplayable()
            }
        })
    }

    private var currentUri: Uri? = null
    private var consecutiveUnreadable = 0

    /**
     * Cek apakah [uri] benar-benar bisa dibuka untuk dibaca.
     * Dipanggil di thread pemanggil (bisa ditangkap) — JANGAN biarkan
     * ExoPlayer yang menemukan URI tak-terbaca: ContentResolver akan
     * melempar SecurityException di thread loader, bukan PlaybackException,
     * dan app force close saat loading, sebelum sempat play.
     */
    private fun isReadable(uri: Uri): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun reportUnplayable() {
        consecutiveUnreadable++
        // Pengaman: kalau banyak video beruntun tak-terbaca (izin hilang
        // setelah scan), jangan scroll tanpa henti sampai ujung pager.
        if (consecutiveUnreadable <= 5) onUnplayable()
    }

    /**
     * Siapkan [uri] sebagai item aktif + [nextUri] sebagai prefetch.
     * Kalau uri sama dengan yang sedang diputar, jangan set ulang
     * (menghindari restart video saat recomposition).
     */
    fun play(uri: Uri, nextUri: Uri?) {
        try {
            playInternal(uri, nextUri)
        } catch (_: Throwable) {
            // Apa pun yang lempar di sini (termasuk dari ExoPlayer):
            // jangan force close — minta UI skip ke video berikutnya.
            reportUnplayable()
        }
    }

    private fun playInternal(uri: Uri, nextUri: Uri?) {
        if (uri == currentUri && player.playbackState != Player.STATE_IDLE) {
            player.playWhenReady = true
            player.play()
            return
        }
        if (!isReadable(uri)) {
            reportUnplayable()
            return
        }
        consecutiveUnreadable = 0
        currentUri = uri
        val items = buildList {
            add(MediaItem.fromUri(uri))
            if (nextUri != null && nextUri != uri && isReadable(nextUri)) {
                add(MediaItem.fromUri(nextUri))
            }
        }
        try {
            player.setMediaItems(items, /* resetPosition = */ true)
            player.prepare()
        } catch (_: Exception) {
            reportUnplayable()
            return
        }
        player.playWhenReady = true
        player.play()
    }

    fun pause() {
        player.playWhenReady = false
        player.pause()
    }

    fun resume() {
        player.playWhenReady = true
        player.play()
    }

    fun seekToFraction(fraction: Float) {
        val duration = player.duration
        if (duration > 0) {
            player.seekTo((duration * fraction.coerceIn(0f, 1f)).toLong())
        }
    }

    fun release() {
        try {
            player.release()
        } catch (_: Exception) {
            // Release idempotent — abaikan.
        }
        currentUri = null
    }
}
