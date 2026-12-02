package com.example.playlistmaker.data

import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val artworkUrl: String?,
    @ColumnInfo(defaultValue = "0") val favorite: Boolean = false,
)

data class TrackMetadata(
    val id: Long,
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

@Dao
interface TrackDao {
    @Upsert(entity = TrackEntity::class)
    suspend fun store(tracks: List<TrackMetadata>)

    @Query("SELECT * FROM tracks WHERE id IN (:ids)")
    suspend fun findByIds(ids: List<Long>): List<TrackEntity>

    @Query("SELECT * FROM tracks WHERE id = :id")
    fun track(id: Long): Flow<TrackEntity?>

    @Query("SELECT * FROM tracks WHERE favorite = 1 ORDER BY title")
    fun favorites(): Flow<List<TrackEntity>>

    @Query("UPDATE tracks SET favorite = NOT favorite WHERE id = :id")
    suspend fun toggleFavorite(id: Long)

    @Query("UPDATE tracks SET favorite = 0 WHERE id = :id")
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
    entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tracks(): TrackDao
    abstract fun playlists(): PlaylistDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tracks ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE tracks SET favorite = 1 WHERE id IN (SELECT trackId FROM favorites)")
        db.execSQL("DROP TABLE favorites")
    }
}
