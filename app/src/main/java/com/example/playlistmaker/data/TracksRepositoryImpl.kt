package com.example.playlistmaker.data

import com.example.playlistmaker.domain.NetworkClient
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.TracksRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class Storage : NetworkClient {
    private val tracks = listOf(
        Track(-1, "Группа крови", "Кино", 283),
        Track(-2, "Звезда по имени Солнце", "Кино", 225),
        Track(-3, "Smells Like Teen Spirit", "Nirvana", 301),
        Track(-4, "На заре", "Альянс", 350),
    )

    override suspend fun search(query: String): List<Track> {
        delay(350)
        return tracks.filter {
            it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
        }
    }
}


class ITunesClient : NetworkClient {
    override suspend fun search(query: String): List<Track> = withContext(Dispatchers.IO) {
        val term = URLEncoder.encode(query, "UTF-8")
        val connection = URL("https://itunes.apple.com/search?term=$term&entity=song&limit=40")
            .openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val results = JSONObject(body).getJSONArray("results")
            buildList {
                for (index in 0 until results.length()) {
                    val item = results.getJSONObject(index)
                    val id = item.optLong("trackId")
                    val title = item.optString("trackName")
                    if (id == 0L || title.isBlank()) continue
                    add(Track(
                        id = id,
                        title = title,
                        artist = item.optString("artistName"),
                        durationSeconds = item.optInt("trackTimeMillis").coerceAtLeast(0) / 1000,
                        artworkUrl = item.optString("artworkUrl100").takeIf { it.startsWith("https://") },
                    ))
                }
            }.distinctBy { it.id }
        } catch (error: JSONException) {
            throw IOException("Invalid search response", error)
        } finally {
            connection.disconnect()
        }
    }
}

class TracksRepositoryImpl(
    private val client: NetworkClient,
    private val sampleCatalog: NetworkClient,
    private val tracks: TrackDao,
) : TracksRepository {
    override suspend fun searchTracks(query: String): List<Track> {
        val results = try {
            client.search(query)
        } catch (error: IOException) {
            sampleCatalog.search(query).ifEmpty { throw error }
        }
        tracks.store(results.map { it.toEntity() })
        return results
    }
}
