package com.example.playlistmaker.ui

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.LibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(private val repository: LibraryRepository) : ViewModel() {
    val playlists = repository.playlists().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val favorites = repository.favorites().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val _error = MutableStateFlow(false)
    val error = _error.asStateFlow()

    fun playlistTracks(id: Long) = repository.tracksInPlaylist(id)
    fun track(id: Long) = repository.track(id)

    fun createPlaylist(name: String, description: String, onSaved: () -> Unit) {
        if (name.isBlank()) return
        change {
            repository.createPlaylist(name.trim(), description.trim())
            onSaved()
        }
    }

    fun addToPlaylist(playlistId: Long, trackId: Long) = change {
        repository.addToPlaylist(playlistId, trackId)
    }

    fun toggleFavorite(id: Long) = change { repository.toggleFavorite(id) }
    fun removeFavorite(id: Long) = change { repository.removeFavorite(id) }
    fun deletePlaylist(id: Long, onDeleted: () -> Unit = {}) = change {
        repository.deletePlaylist(id)
        onDeleted()
    }

    fun dismissError() { _error.value = false }

    private fun change(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (_: SQLiteException) {
                _error.value = true
            }
        }
    }
}
