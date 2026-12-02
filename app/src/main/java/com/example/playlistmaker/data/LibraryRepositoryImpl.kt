package com.example.playlistmaker.data

import com.example.playlistmaker.domain.LibraryRepository
import com.example.playlistmaker.domain.Track
import kotlinx.coroutines.flow.map

internal fun TrackEntity.toTrack() = Track(id, title, artist, durationSeconds, artworkUrl, favorite)
internal fun Track.toMetadata() = TrackMetadata(id, title, artist, durationSeconds, artworkUrl)

class LibraryRepositoryImpl(private val database: AppDatabase) : LibraryRepository {
    private val playlists = database.playlists()
    private val tracks = database.tracks()

    override fun playlists() = playlists.playlists()
    override fun tracksInPlaylist(id: Long) = playlists.tracks(id).map { rows -> rows.map { it.toTrack() } }
    override fun track(id: Long) = tracks.track(id).map { it?.toTrack() }
    override fun favorites() = tracks.favorites().map { rows -> rows.map { it.toTrack() } }

    override suspend fun createPlaylist(name: String, description: String) =
        playlists.create(PlaylistEntity(name = name, description = description))

    override suspend fun addToPlaylist(playlistId: Long, trackId: Long) =
        playlists.addTrack(PlaylistTrackEntity(playlistId, trackId))

    override suspend fun toggleFavorite(trackId: Long) = tracks.toggleFavorite(trackId)

    override suspend fun removeFavorite(trackId: Long) = tracks.unfavorite(trackId)
    override suspend fun deletePlaylist(id: Long) = playlists.delete(id)
}
