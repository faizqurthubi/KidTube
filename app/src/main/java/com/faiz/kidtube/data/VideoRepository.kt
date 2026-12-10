package com.faiz.kidtube.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.documentfile.provider.DocumentFile
import java.io.File

/**
 * Scan video lokal. Dua sumber, prioritas:
 *  1. Folder SAF yang dipilih orang tua (persistable URI, tersimpan di DataStore)
 *  2. Folder khusus app: getExternalFilesDir(Environment.DIRECTORY_MOVIES)
 *     -> Android/data/com.faiz.kidtube/files/Movies — dibuat otomatis,
 *     TIDAK butuh permission apa pun.
 *
 * Dipanggil setiap app dibuka (scan ulang), jadi video yang baru
 * dicopy langsung muncul tanpa restart manual.
 */
class VideoRepository(private val context: Context) {

    companion object {
        val VIDEO_EXTENSIONS = setOf("mp4", "mkv", "webm", "3gp")
    }

    /** Folder default — dibuat otomatis kalau belum ada. */
    fun defaultMoviesDir(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
            ?: File(context.filesDir, "Movies")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** Scan folder default (File API). */
    fun scanDefaultFolder(): List<VideoItem> {
        val dir = defaultMoviesDir()
        val files = dir.listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && isVideoFile(it.name) }
            .sortedBy { it.name.lowercase() }
            .map { VideoItem.fromFileName(it.name, Uri.fromFile(it)) }
    }

    /** Scan folder SAF (DocumentFile API). */
    fun scanSafFolder(treeUri: Uri): List<VideoItem> {
        return try {
            // Pastikan permission persistable masih ada; kalau tidak, kembalikan kosong
            // supaya UI jatuh ke folder default / empty state, bukan crash.
            val persisted = context.contentResolver.persistedUriPermissions
                .any { it.uri == treeUri && it.isReadPermission }
            if (!persisted) {
                // Coba tetap baca — di beberapa device permission sudah dipegang
                // walau tidak tercatat; DocumentFile akan gagal halus kalau tidak bisa.
            }
            val root = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()
            if (!root.exists() || !root.isDirectory) return emptyList()
            val docs = root.listFiles()
            docs.filter { doc ->
                doc.isFile && doc.name != null && isVideoFile(doc.name!!) &&
                    // PENTING: file yang tidak bisa dibuka (mis. izin SAF hilang)
                    // harus dibuang di sini. Kalau URI-nya sampai ke ExoPlayer,
                    // ContentResolver melempar SecurityException di thread loader
                    // — bukan PlaybackException — dan app force close saat loading.
                    isReadable(doc.uri)
            }
                .sortedBy { it.name!!.lowercase() }
                .map { doc ->
                    VideoItem.fromFileName(doc.name!!, doc.uri)
                }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Cek apakah [uri] benar-benar bisa dibuka untuk dibaca.
     * Membuka lalu langsung menutup stream: murah, dan memicu
     * SecurityException di thread ini (yang bisa ditangkap) kalau
     * izin baca tidak ada — bukan di thread loader ExoPlayer.
     */
    private fun isReadable(uri: Uri): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Simpan permission SAF supaya tetap berlaku setelah restart. */
    fun takePersistablePermission(treeUri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
            // Permission sudah diambil / URI tidak mendukung persist — abaikan.
        }
    }

    fun isVideoFile(name: String): Boolean {
        val ext = name.substringAfterLast(".", "").lowercase()
        return ext in VIDEO_EXTENSIONS
    }

    /**
     * Scan gabungan: SAF dulu (kalau ada), lalu folder default.
     * Duplikat (nama file sama) dibuang — SAF menang.
     * Semua error ditangkap: scan TIDAK BOLEH bikin app force close —
     * paling buruk hasilnya daftar kosong (empty state).
     */
    fun scanAll(safTreeUri: Uri?): List<VideoItem> {
        return try {
            val saf = safTreeUri?.let { scanSafFolder(it) } ?: emptyList()
            val local = scanDefaultFolder()
            val seenNames = saf.map { it.fileName.lowercase() }.toSet()
            saf + local.filter { it.fileName.lowercase() !in seenNames }
        } catch (_: Throwable) {
            emptyList()
        }
    }
}
