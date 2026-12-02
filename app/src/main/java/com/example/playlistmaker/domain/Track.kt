package com.example.playlistmaker.domain

import java.util.Locale

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val artworkUrl: String? = null,
    val favorite: Boolean = false,
) {
    val duration: String
        get() = String.format(Locale.ROOT, "%02d:%02d", durationSeconds / 60, durationSeconds % 60)
}

interface NetworkClient {
    suspend fun search(query: String): List<Track>
}

interface TracksRepository {
    suspend fun searchTracks(query: String): List<Track>
}
