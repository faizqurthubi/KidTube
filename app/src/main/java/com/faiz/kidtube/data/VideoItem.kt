package com.faiz.kidtube.data

import android.net.Uri

/**
 * Satu video lokal. [id] stabil (URI string) — dipakai sebagai kunci
 * like / bookmark / reaksi di DataStore, supaya tetap nyambung walau
 * urutan shuffle berubah.
 */
data class VideoItem(
    val id: String,          // uri.toString()
    val uri: Uri,
    val fileName: String,    // "Lagu Anak - Balonku.mp4"
    val displayName: String, // "Lagu Anak - Balonku" (tanpa ekstensi)
    val caption: String,     // caption ramah anak, diturunkan dari nama file
) {
    companion object {
        fun fromFileName(fileName: String, uri: Uri): VideoItem {
            val base = fileName.substringBeforeLast(".", fileName)
            val pretty = base
                .replace('_', ' ')
                .replace('-', ' ')
                .replace(Regex("\\s+"), " ")
                .trim()
                .replaceFirstChar { it.uppercaseChar() }
            val caption = when {
                pretty.isBlank() -> "Video seru untukmu! 🎈"
                else -> "Yuk nonton \"$pretty\"! 🎬✨"
            }
            return VideoItem(
                id = uri.toString(),
                uri = uri,
                fileName = fileName,
                displayName = pretty.ifBlank { fileName },
                caption = caption,
            )
        }
    }
}
