package com.faiz.kidtube.data

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Penangkap crash global.
 *
 * Kalau app force close, Android tidak memberi tahu kenapa — dan
 * penguji di HP tidak bisa ambil logcat. Jadi handler ini menyimpan
 * stack trace ke file sebelum app mati, supaya saat app dibuka lagi
 * laporannya bisa ditampilkan di layar (untuk di-screenshot) dan
 * dibaca dari folder app.
 *
 * Dipasang sekali di MainActivity.onCreate, sebelum UI apa pun jalan.
 */
object CrashLog {
    private const val FILE_NAME = "crash-log.txt"
    private const val MAX_LINES = 400

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                save(appContext, thread, throwable)
            } catch (_: Exception) {
                // Jangan pernah crash di dalam crash handler.
            }
            // Lanjutkan ke handler bawaan supaya dialog "app berhenti"
            // tetap muncul seperti biasa.
            previous?.uncaughtException(thread, throwable)
        }
    }

    private fun save(context: Context, thread: Thread, throwable: Throwable) {
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val writer = StringWriter()
        throwable.printStackTrace(PrintWriter(writer))
        val entry = "=== CRASH $stamp | thread=${thread.name} ===\n" +
            throwable.toString() + "\n" + writer.toString() + "\n"
        // Simpan di internal + external supaya bisa dibuka dari file manager.
        for (dir in listOfNotNull(context.filesDir, context.getExternalFilesDir(null))) {
            try {
                val file = File(dir, FILE_NAME)
                val old = if (file.exists()) file.readText() else ""
                file.writeText((entry + old).lines().take(MAX_LINES).joinToString("\n"))
            } catch (_: Exception) {
            }
        }
    }

    /** Laporan crash terakhir (null kalau tidak ada). */
    fun readLast(context: Context): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) file.readText().takeIf { it.isNotBlank() } else null
        } catch (_: Exception) {
            null
        }
    }

    fun clear(context: Context) {
        try {
            File(context.filesDir, FILE_NAME).delete()
        } catch (_: Exception) {
        }
        try {
            context.getExternalFilesDir(null)?.let { File(it, FILE_NAME).delete() }
        } catch (_: Exception) {
        }
    }
}
