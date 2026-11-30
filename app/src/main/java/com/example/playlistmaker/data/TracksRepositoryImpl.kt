package com.example.playlistmaker.data

import com.example.playlistmaker.domain.NetworkClient
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.TracksRepository
import kotlinx.coroutines.delay

class Storage : NetworkClient {
    private val tracks = listOf(
        Track(1, "Группа крови", "Кино", 283),
        Track(2, "Звезда по имени Солнце", "Кино", 225),
        Track(3, "Smells Like Teen Spirit", "Nirvana", 301),
        Track(4, "На заре", "Альянс", 350),
    )

    override suspend fun search(query: String): List<Track> {
        delay(350)
        return tracks.filter {
            it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
        }
    }
}

class TracksRepositoryImpl(private val client: NetworkClient) : TracksRepository {
    override suspend fun searchTracks(query: String): List<Track> = client.search(query)
}
