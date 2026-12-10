package com.faiz.kidtube.data

import kotlin.random.Random

/**
 * Urutan shuffle per ronde + pemetaan index pager infinite -> video.
 *
 * Aturan:
 *  - Setiap ronde = satu shuffle penuh dari semua video.
 *  - Ronde baru diacak ulang; video pertama ronde baru TIDAK BOLEH sama
 *    dengan video terakhir ronde sebelumnya (tukar dengan posisi ke-2
 *    kalau kebetulan sama — deterministik, tanpa reshuffle berulang).
 *  - Pager infinite: pageCount sangat besar, mulai dari tengah.
 *    globalIndex -> ronde = index / size, offset = index % size.
 *
 * Cache per ronde supaya scroll bolak-balik tidak mengubah urutan.
 */
class PlaylistManager(videos: List<VideoItem>) {

    private val items: List<VideoItem> = videos.toList()
    val size: Int get() = items.size
    val isEmpty: Boolean get() = items.isEmpty()

    private val rounds = mutableMapOf<Int, List<VideoItem>>()

    /** Daftar acak untuk satu ronde (cache). */
    fun round(roundIndex: Int): List<VideoItem> {
        if (items.isEmpty()) return emptyList()
        if (items.size == 1) return items
        rounds[roundIndex]?.let { return it }
        // Hitung MAJU dari ronde tercache terdekat (atau ronde 0) sampai
        // roundIndex — TANPA rekursi. Versi lama memanggil round(n-1)
        // dari dalam round(n), dan pager mulai dari tengah Int.MAX_VALUE
        // sehingga kedalaman rekursinya puluhan juta frame:
        // StackOverflowError di thread main (crash 2026-12-10 14:12 WIB).
        val from = rounds.keys.filter { it < roundIndex }.maxOrNull() ?: 0
        if (!rounds.containsKey(from)) {
            rounds[from] = rawRound(from, null)
        }
        for (r in (from + 1)..roundIndex) {
            rounds[r] = rawRound(r, rounds[r - 1]?.lastOrNull())
        }
        return rounds[roundIndex]!!
    }

    /** Satu ronde mentah: shuffle + syarat batas ronde (pertama ronde ini
     *  tidak boleh sama dengan terakhir ronde sebelumnya; kalau sama,
     *  tukar posisi 0 dengan posisi 1). */
    private fun rawRound(roundIndex: Int, prevLast: VideoItem?): List<VideoItem> {
        val shuffled = items.shuffled(Random(System.nanoTime() + roundIndex * 31L))
        if (roundIndex <= 0 || prevLast == null || shuffled.first() != prevLast) {
            return shuffled
        }
        // Tukar posisi 0 dengan posisi 1 (keduanya ada karena size >= 2).
        val fixed = shuffled.toMutableList()
        val tmp = fixed[0]
        fixed[0] = fixed[1]
        fixed[1] = tmp
        return fixed
    }

    /** Video untuk index global pager (bisa negatif? tidak — pager mulai >= 0). */
    fun videoForGlobalIndex(globalIndex: Int): VideoItem? {
        if (items.isEmpty()) return null
        val roundIndex = Math.floorDiv(globalIndex, items.size)
        val offset = Math.floorMod(globalIndex, items.size)
        return round(roundIndex)[offset]
    }

    /** Index tengah pager yang selaras dengan awal ronde (offset 0). */
    fun startIndex(): Int {
        if (items.isEmpty()) return 0
        // Tengah dari pageCount (10.000), BUKAN tengah Int.MAX_VALUE:
        // itu membuat nomor ronde puluhan juta dan round() lama meledak
        // lewat rekursi (StackOverflowError, crash 2026-12-10).
        val middle = pageCount() / 2
        // Bulatkan ke bawah ke kelipatan size supaya offset = 0 (awal ronde).
        return (middle / items.size) * items.size
    }

    /** Jumlah halaman pager: sangat besar tapi bukan Int.MAX_VALUE penuh
     *  (VerticalPager butuh pageCount finite; 10.000 cukup untuk
     *  berjam-jam nonton tanpa mentok — anak tidak akan sampai ujung). */
    fun pageCount(): Int = if (items.isEmpty()) 0 else 10_000
}
