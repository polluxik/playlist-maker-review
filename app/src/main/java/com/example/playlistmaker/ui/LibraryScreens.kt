package com.example.playlistmaker.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.playlistmaker.R

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlaylistsScreen(model: LibraryViewModel, onPlaylist: (Long) -> Unit, onCreate: () -> Unit) {
    val playlists by model.playlists.collectAsStateWithLifecycle()
    var pendingDelete by rememberSaveable { mutableStateOf<Long?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (playlists.isEmpty()) {
            Text(stringResource(R.string.no_playlists), Modifier.align(Alignment.Center))
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
            items(playlists, key = { it.id }) { playlist ->
                ListItem(
                    headlineContent = { Text(playlist.name) },
                    supportingContent = { Text(stringResource(R.string.playlist_count, playlist.trackCount)) },
                    modifier = Modifier.combinedClickable(
                        onClick = { onPlaylist(playlist.id) },
                        onLongClickLabel = stringResource(R.string.delete),
                        onLongClick = { pendingDelete = playlist.id },
                    ),
                )
                HorizontalDivider()
            }
        }
        FloatingActionButton(
            onClick = onCreate,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) {
            Icon(Icons.Default.Add, stringResource(R.string.new_playlist))
        }
    }

    playlists.firstOrNull { it.id == pendingDelete }?.let { playlist ->
        DeletePlaylistDialog(
            name = playlist.name,
            onDismiss = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                model.deletePlaylist(playlist.id)
            },
        )
    }
}

@Composable
private fun DeletePlaylistDialog(name: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_title)) },
        text = { Text(stringResource(R.string.delete_description, name)) },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.delete)) }
        },
    )
}

@Composable
fun CreatePlaylistScreen(model: LibraryViewModel, onSaved: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.playlist_name)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(stringResource(R.string.playlist_description)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
        )
        Button(onClick = { model.createPlaylist(name, description, onSaved) }, enabled = name.isNotBlank()) {
            Text(stringResource(R.string.save))
        }
    }
}

@Composable
fun PlaylistScreen(
    id: Long,
    model: LibraryViewModel,
    onTrack: (Long) -> Unit,
    onDeleted: () -> Unit,
) {
    var confirmDelete by rememberSaveable(id) { mutableStateOf(false) }
    val playlists by model.playlists.collectAsStateWithLifecycle()
    val tracksFlow = remember(id, model) { model.playlistTracks(id) }
    val tracks by tracksFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val playlist = playlists.firstOrNull { it.id == id }
    if (playlist == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.playlist_missing))
        }
        return
    }
    if (confirmDelete) {
        DeletePlaylistDialog(
            name = playlist.name,
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                model.deletePlaylist(id, onDeleted)
            },
        )
    }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(playlist.name, style = MaterialTheme.typography.headlineMedium)
                if (playlist.description.isNotBlank()) Text(playlist.description)
                Text(stringResource(R.string.playlist_count, playlist.trackCount))
                OutlinedButton(onClick = { confirmDelete = true }) {
                    Text(stringResource(R.string.delete_playlist))
                }
                if (tracks.isEmpty()) Text(stringResource(R.string.no_playlist_tracks))
            }
        }
        items(tracks, key = { it.id }) { track ->
            TrackListItem(track, Modifier.clickable { onTrack(track.id) })
            HorizontalDivider()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavoritesScreen(model: LibraryViewModel, onTrack: (Long) -> Unit) {
    val tracks by model.favorites.collectAsStateWithLifecycle()
    if (tracks.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.no_favorites))
        }
    } else {
        LazyColumn(Modifier.fillMaxSize()) {
            items(tracks, key = { it.id }) { track ->
                TrackListItem(track, Modifier.combinedClickable(
                    onClick = { onTrack(track.id) },
                    onLongClickLabel = stringResource(R.string.favorite_remove),
                    onLongClick = { model.removeFavorite(track.id) },
                ))
                HorizontalDivider()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackDetailsScreen(id: Long, model: LibraryViewModel, onCreatePlaylist: () -> Unit) {
    val trackFlow = remember(id, model) { model.track(id) }
    val track by trackFlow.collectAsStateWithLifecycle(initialValue = null)
    val playlists by model.playlists.collectAsStateWithLifecycle()
    var choosePlaylist by rememberSaveable { mutableStateOf(false) }
    val current = track
    if (current == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.track_missing))
        }
        return
    }
    val favorite = current.favorite
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TrackArtwork(current, Modifier.size(200.dp))
        Text(current.title, style = MaterialTheme.typography.headlineSmall)
        Text(current.artist)
        Text(current.duration)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FilledTonalIconButton(onClick = { model.toggleFavorite(id) }) {
                Icon(
                    if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    stringResource(if (favorite) R.string.favorite_remove else R.string.favorite_add),
                )
            }
            FilledTonalIconButton(onClick = { choosePlaylist = true }) {
                Icon(Icons.Default.Add, stringResource(R.string.add_to_playlist))
            }
        }
    }
    if (choosePlaylist) {
        ModalBottomSheet(onDismissRequest = { choosePlaylist = false }) {
            LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                item {
                    ListItem(headlineContent = { Text(stringResource(R.string.add_to_playlist)) })
                    TextButton(onClick = {
                        choosePlaylist = false
                        onCreatePlaylist()
                    }) { Text(stringResource(R.string.new_playlist)) }
                }
                items(playlists, key = { it.id }) { playlist ->
                    ListItem(
                        headlineContent = { Text(playlist.name) },
                        supportingContent = { Text(stringResource(R.string.playlist_count, playlist.trackCount)) },
                        modifier = Modifier.clickable {
                            model.addToPlaylist(playlist.id, id)
                            choosePlaylist = false
                        },
                    )
                }
            }
        }
    }
}
