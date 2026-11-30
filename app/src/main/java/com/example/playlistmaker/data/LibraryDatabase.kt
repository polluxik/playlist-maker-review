package com.example.playlistmaker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val artworkUrl: String?,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"],
    foreignKeys = [
        ForeignKey(entity = PlaylistEntity::class, parentColumns = ["id"],
            childColumns = ["playlistId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = TrackEntity::class, parentColumns = ["id"],
            childColumns = ["trackId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("trackId")],
)
data class PlaylistTrackEntity(val playlistId: Long, val trackId: Long)

@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(entity = TrackEntity::class, parentColumns = ["id"],
            childColumns = ["trackId"], onDelete = ForeignKey.CASCADE),
    ],
)
data class FavoriteEntity(@PrimaryKey val trackId: Long)

@Dao
interface TrackDao {
    @Upsert
    suspend fun store(tracks: List<TrackEntity>)

    @Query("SELECT * FROM tracks WHERE id = :id")
    fun track(id: Long): Flow<TrackEntity?>

    @Query("SELECT tracks.* FROM favorites JOIN tracks ON tracks.id = favorites.trackId ORDER BY tracks.title")
    fun favorites(): Flow<List<TrackEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE trackId = :id)")
    suspend fun isFavorite(id: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun favorite(entry: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE trackId = :id")
    suspend fun unfavorite(id: Long)
}

@Dao
interface PlaylistDao {
    @Query("SELECT p.*, (SELECT COUNT(*) FROM playlist_tracks WHERE playlistId = p.id) AS trackCount FROM playlists p ORDER BY p.id DESC")
    fun playlists(): Flow<List<com.example.playlistmaker.domain.Playlist>>

    @Query("SELECT tracks.* FROM playlist_tracks JOIN tracks ON tracks.id = playlist_tracks.trackId WHERE playlistId = :id ORDER BY tracks.title")
    fun tracks(id: Long): Flow<List<TrackEntity>>

    @Insert
    suspend fun create(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addTrack(entry: PlaylistTrackEntity)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun delete(id: Long)
}

@Database(
    entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tracks(): TrackDao
    abstract fun playlists(): PlaylistDao
}
