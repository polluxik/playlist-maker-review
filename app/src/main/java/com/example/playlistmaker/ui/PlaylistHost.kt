package com.example.playlistmaker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.playlistmaker.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistHost(
    search: SearchViewModel,
    onShare: () -> Unit,
    onSupport: () -> Unit,
    onTerms: () -> Unit,
) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val title = when (route) {
        "search" -> R.string.search
        "playlists" -> R.string.playlists
        "settings" -> R.string.settings
        else -> R.string.app_name
    }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(title)) },
            navigationIcon = {
                if (route != null && route != "home") {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                }
            },
        )
    }) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                MenuColumn {
                    MenuButton(R.string.search) { nav.navigate("search") }
                    MenuButton(R.string.playlists) { nav.navigate("playlists") }
                    MenuButton(R.string.settings) { nav.navigate("settings") }
                }
            }
            composable("search") { SearchScreen(search) }
            composable("playlists") {
                MenuColumn { Text(stringResource(R.string.no_playlists)) }
            }
            composable("settings") {
                MenuColumn {
                    MenuButton(R.string.share, onShare)
                    MenuButton(R.string.support, onSupport)
                    MenuButton(R.string.terms, onTerms)
                }
            }
        }
    }
}

@Composable
private fun MenuColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun MenuButton(label: Int, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(label))
    }
}
