package com.faiz.kidtube.data

import kotlin.math.floorDiv
import kotlin.math.mod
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
        return rounds.getOrPut(roundIndex) {
            val shuffled = items.shuffled(Random(System.nanoTime() + roundIndex * 31L))
            if (roundIndex <= 0) return@getOrPut shuffled
            // Syarat batas ronde: pertama ronde ini != terakhir ronde sebelumnya.
            val prevLast = round(roundIndex - 1).lastOrNull()
            if (prevLast != null && shuffled.first() == prevLast) {
                // Tukar posisi 0 dengan posisi 1 (keduanya ada karena size >= 2).
                val fixed = shuffled.toMutableList()
                val tmp = fixed[0]
                fixed[0] = fixed[1]
                fixed[1] = tmp
                fixed
            } else {
                shuffled
            }
        }
    }

    /** Video untuk index global pager (bisa negatif? tidak — pager mulai >= 0). */
    fun videoForGlobalIndex(globalIndex: Int): VideoItem? {
        if (items.isEmpty()) return null
        val roundIndex = globalIndex.floorDiv(items.size)
        val offset = globalIndex.mod(items.size)
        return round(roundIndex)[offset]
    }

    /** Index tengah pager yang selaras dengan awal ronde (offset 0). */
    fun startIndex(): Int {
        if (items.isEmpty()) return 0
        val middle = Int.MAX_VALUE / 2
        // Bulatkan ke bawah ke kelipatan size supaya offset = 0 (awal ronde 0).
        return (middle / items.size) * items.size
    }

    /** Jumlah halaman pager: sangat besar tapi bukan Int.MAX_VALUE penuh
     *  (VerticalPager butuh pageCount finite; 10.000 cukup untuk
     *  berjam-jam nonton tanpa mentok — anak tidak akan sampai ujung). */
    fun pageCount(): Int = if (items.isEmpty()) 0 else 10_000
}
