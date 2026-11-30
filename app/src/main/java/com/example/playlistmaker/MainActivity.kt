package com.example.playlistmaker

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.playlistmaker.data.Storage
import com.example.playlistmaker.data.TracksRepositoryImpl
import com.example.playlistmaker.ui.PlaylistHost
import com.example.playlistmaker.ui.SearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val factory = viewModelFactory {
            initializer { SearchViewModel(TracksRepositoryImpl(Storage())) }
        }
        val search = ViewModelProvider(this, factory)[SearchViewModel::class.java]
        setContent {
            MaterialTheme {
                PlaylistHost(
                    search = search,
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
