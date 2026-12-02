package com.example.playlistmaker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.database.sqlite.SQLiteException
import com.example.playlistmaker.domain.SearchHistory
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.TracksRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface SearchState {
    data object Initial : SearchState
    data object Searching : SearchState
    data class Success(val tracks: List<Track>) : SearchState
    data class Fail(val query: String) : SearchState
}

class SearchViewModel(
    private val repository: TracksRepository,
    private val history: SearchHistory,
) : ViewModel() {
    val queries = history.queries
    private val _state = MutableStateFlow<SearchState>(SearchState.Initial)
    val state = _state.asStateFlow()
    private var request: Job? = null

    fun search(input: String) {
        val query = input.trim()
        if (query.isEmpty()) return
        request?.cancel()
        request = viewModelScope.launch {
            _state.value = SearchState.Searching
            _state.value = try {
                try {
                    history.record(query)
                } catch (_: IOException) {
                    // Search remains available if the history file cannot be written.
                }
                SearchState.Success(withContext(Dispatchers.IO) { repository.searchTracks(query) })
            } catch (_: IOException) {
                SearchState.Fail(query)
            } catch (_: SQLiteException) {
                SearchState.Fail(query)
            }
        }
    }

    fun retry() {
        val failed = _state.value as? SearchState.Fail ?: return
        search(failed.query)
    }

    fun clear() {
        request?.cancel()
        _state.value = SearchState.Initial
    }
}
