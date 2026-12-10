package com.faiz.kidtube.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kidtube_prefs")

/**
 * Penyimpanan lokal 100% offline (DataStore Preferences).
 * - Like & bookmark: set ID video.
 * - Reaksi emoji per video: "videoId|emoji".
 * - Folder SAF pilihan orang tua: string URI.
 * Tidak ada input teks, tidak ada data yang keluar dari HP.
 */
class LikesStore(private val context: Context) {

    companion object {
        private val LIKED_KEY = stringSetPreferencesKey("liked_video_ids")
        private val BOOKMARKED_KEY = stringSetPreferencesKey("bookmarked_video_ids")
        private val REACTIONS_KEY = stringSetPreferencesKey("emoji_reactions") // "id|emoji"
        private val SAF_URI_KEY = stringPreferencesKey("saf_tree_uri")
    }

    val likedIds: Flow<Set<String>> =
        context.dataStore.data.map { it[LIKED_KEY] ?: emptySet() }

    val bookmarkedIds: Flow<Set<String>> =
        context.dataStore.data.map { it[BOOKMARKED_KEY] ?: emptySet() }

    val reactions: Flow<Set<String>> =
        context.dataStore.data.map { it[REACTIONS_KEY] ?: emptySet() }

    val safTreeUri: Flow<Uri?> =
        context.dataStore.data.map { prefs ->
            prefs[SAF_URI_KEY]?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
        }

    suspend fun isLiked(videoId: String): Boolean =
        context.dataStore.data.first()[LIKED_KEY]?.contains(videoId) == true

    suspend fun isBookmarked(videoId: String): Boolean =
        context.dataStore.data.first()[BOOKMARKED_KEY]?.contains(videoId) == true

    suspend fun toggleLike(videoId: String): Boolean {
        var nowLiked = false
        context.dataStore.edit { prefs ->
            val current = prefs[LIKED_KEY] ?: emptySet()
            nowLiked = videoId !in current
            prefs[LIKED_KEY] = if (nowLiked) current + videoId else current - videoId
        }
        return nowLiked
    }

    suspend fun setLiked(videoId: String, liked: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[LIKED_KEY] ?: emptySet()
            prefs[LIKED_KEY] = if (liked) current + videoId else current - videoId
        }
    }

    suspend fun toggleBookmark(videoId: String): Boolean {
        var nowSaved = false
        context.dataStore.edit { prefs ->
            val current = prefs[BOOKMARKED_KEY] ?: emptySet()
            nowSaved = videoId !in current
            prefs[BOOKMARKED_KEY] = if (nowSaved) current + videoId else current - videoId
        }
        return nowSaved
    }

    /** Reaksi emoji: satu emoji aktif per video (tap emoji lain = ganti). */
    suspend fun setReaction(videoId: String, emoji: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[REACTIONS_KEY] ?: emptySet())
                .filterNot { it.startsWith("$videoId|") }
                .toSet()
            prefs[REACTIONS_KEY] = current + "$videoId|$emoji"
        }
    }

    fun reactionFor(videoId: String, allReactions: Set<String>): String? =
        allReactions.firstOrNull { it.startsWith("$videoId|") }
            ?.substringAfter("|")

    suspend fun saveSafTreeUri(uri: Uri?) {
        context.dataStore.edit { prefs ->
            if (uri == null) prefs.remove(SAF_URI_KEY)
            else prefs[SAF_URI_KEY] = uri.toString()
        }
    }

    suspend fun clearSafTreeUri() = saveSafTreeUri(null)
}
