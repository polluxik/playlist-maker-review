package com.example.playlistmaker.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.playlistmaker.domain.SearchHistory
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONException

class SearchHistoryImpl(private val store: DataStore<Preferences>) : SearchHistory {
    private val key = stringPreferencesKey("recent_queries")

    override val queries = store.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { decode(it[key]) }

    override suspend fun record(query: String) {
        store.edit { data ->
            val queries = listOf(query) + decode(data[key]).filterNot { it.equals(query, ignoreCase = true) }
            data[key] = JSONArray(queries.take(10)).toString()
        }
    }

    private fun decode(raw: String?): List<String> {
        if (raw == null) return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { array.getString(it) }
        } catch (_: JSONException) {
            emptyList()
        }
    }
}
