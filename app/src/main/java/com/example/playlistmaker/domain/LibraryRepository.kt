package com.example.playlistmaker.domain

import kotlinx.coroutines.flow.Flow

data class Playlist(val id: Long, val name: String, val description: String, val trackCount: Int)

interface LibraryRepository {
    fun playlists(): Flow<List<Playlist>>
    fun tracksInPlaylist(id: Long): Flow<List<Track>>
    fun track(id: Long): Flow<Track?>
    fun favorites(): Flow<List<Track>>
    suspend fun createPlaylist(name: String, description: String)
    suspend fun addToPlaylist(playlistId: Long, trackId: Long)
    suspend fun toggleFavorite(trackId: Long)
    suspend fun removeFavorite(trackId: Long)
    suspend fun deletePlaylist(id: Long)
}

interface SearchHistory {
    val queries: Flow<List<String>>
    suspend fun record(query: String)
}
