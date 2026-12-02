package com.example.playlistmaker

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.playlistmaker.data.MIGRATION_1_2
import com.example.playlistmaker.data.AppDatabase
import com.example.playlistmaker.data.ITunesClient
import com.example.playlistmaker.data.LibraryRepositoryImpl
import com.example.playlistmaker.data.SearchHistoryImpl
import com.example.playlistmaker.ui.LibraryViewModel
import com.example.playlistmaker.data.TracksRepositoryImpl
import com.example.playlistmaker.ui.PlaylistHost
import com.example.playlistmaker.ui.SearchViewModel

private val android.content.Context.historyStore by preferencesDataStore("search_history")

class MainActivity : ComponentActivity() {
    private fun buildDatabase(): AppDatabase = Room.databaseBuilder(
        applicationContext, AppDatabase::class.java, "playlist-maker.db",
    ).addMigrations(MIGRATION_1_2).build()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database by lazy { buildDatabase() }
        val factory = viewModelFactory {
            initializer {
                SearchViewModel(
                    TracksRepositoryImpl(ITunesClient(), database.tracks()),
                    SearchHistoryImpl(applicationContext.historyStore),
                )
            }
            initializer { LibraryViewModel(LibraryRepositoryImpl(database)) }
        }
        val search = ViewModelProvider(this, factory)[SearchViewModel::class.java]
        val library = ViewModelProvider(this, factory)[LibraryViewModel::class.java]
        setContent {
            MaterialTheme {
                PlaylistHost(
                    search = search,
                    library = library,
                    onShare = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text))
                        }
                        open(Intent.createChooser(intent, null))
                    },
                    onSupport = {
                        val email = getString(R.string.support_email)
                        val subject = Uri.encode(getString(R.string.support_subject))
                        val body = Uri.encode(getString(R.string.support_body))
                        open(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email?subject=$subject&body=$body")))
                    },
                    onTerms = {
                        open(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.terms_url))))
                    },
                )
            }
        }
    }

    private fun open(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_handler, Toast.LENGTH_SHORT).show()
        }
    }
}
