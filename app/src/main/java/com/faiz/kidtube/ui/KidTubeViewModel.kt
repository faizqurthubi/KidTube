package com.faiz.kidtube.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.faiz.kidtube.data.LikesStore
import com.faiz.kidtube.data.PlaylistManager
import com.faiz.kidtube.data.VideoItem
import com.faiz.kidtube.data.VideoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class KidTubeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VideoRepository(application)
    private val store = LikesStore(application)

    private val _videos = MutableStateFlow<List<VideoItem>>(emptyList())
    val videos: StateFlow<List<VideoItem>> = _videos.asStateFlow()

    private val _playlist = MutableStateFlow<PlaylistManager?>(null)
    val playlist: StateFlow<PlaylistManager?> = _playlist.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _likedIds = MutableStateFlow<Set<String>>(emptySet())
    val likedIds: StateFlow<Set<String>> = _likedIds.asStateFlow()

    private val _bookmarkedIds = MutableStateFlow<Set<String>>(emptySet())
    val bookmarkedIds: StateFlow<Set<String>> = _bookmarkedIds.asStateFlow()

    private val _reactions = MutableStateFlow<Set<String>>(emptySet())
    val reactions: StateFlow<Set<String>> = _reactions.asStateFlow()

    private val _safUri = MutableStateFlow<Uri?>(null)
    val safUri: StateFlow<Uri?> = _safUri.asStateFlow()

    /** Folder default untuk ditampilkan di empty state. */
    val defaultFolderPath: String
        get() = repository.defaultMoviesDir().absolutePath

    init {
        viewModelScope.launch {
            try {
                _safUri.value = store.safTreeUri.first()
                _likedIds.value = store.likedIds.first()
                _bookmarkedIds.value = store.bookmarkedIds.first()
                _reactions.value = store.reactions.first()
                scan()
            } catch (_: Throwable) {
                // DataStore / scan gagal saat loading: jangan force close,
                // tampilkan saja layar kosong.
                _isLoading.value = false
            }
        }
        // Ikuti perubahan like/bookmark/reaksi selamanya (dipakai UI).
        viewModelScope.launch { store.likedIds.collect { _likedIds.value = it } }
        viewModelScope.launch { store.bookmarkedIds.collect { _bookmarkedIds.value = it } }
        viewModelScope.launch { store.reactions.collect { _reactions.value = it } }
    }

    /** Scan ulang setiap app dibuka — lihat VideoRepository.scanAll. */
    fun scan() {
        viewModelScope.launch {
            _isLoading.value = true
            val list = try {
                // Scan di IO: query ContentResolver (SAF) di Main bisa ANR
                // saat loading kalau folder berisi banyak file.
                withContext(Dispatchers.IO) { repository.scanAll(_safUri.value) }
            } catch (_: Throwable) {
                emptyList()
            }
            _videos.value = list
            _playlist.value = if (list.isEmpty()) null else PlaylistManager(list)
            _isLoading.value = false
        }
    }

    fun onSafFolderChosen(uri: Uri) {
        repository.takePersistablePermission(uri)
        viewModelScope.launch {
            store.saveSafTreeUri(uri)
            _safUri.value = uri
            scan()
        }
    }

    fun clearSafFolder() {
        viewModelScope.launch {
            store.clearSafTreeUri()
            _safUri.value = null
            scan()
        }
    }

    fun toggleLike(videoId: String) {
        viewModelScope.launch { store.toggleLike(videoId) }
    }

    fun setLiked(videoId: String, liked: Boolean) {
        viewModelScope.launch { store.setLiked(videoId, liked) }
    }

    fun toggleBookmark(videoId: String) {
        viewModelScope.launch { store.toggleBookmark(videoId) }
    }

    fun setReaction(videoId: String, emoji: String) {
        viewModelScope.launch { store.setReaction(videoId, emoji) }
    }

    fun reactionFor(videoId: String): String? =
        store.reactionFor(videoId, _reactions.value)
}
