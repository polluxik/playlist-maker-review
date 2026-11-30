package com.example.playlistmaker.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Track

@Composable
fun SearchScreen(viewModel: SearchViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var selectedTrackId by rememberSaveable { mutableStateOf<Long?>(null) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.search(query) }),
            leadingIcon = {
                IconButton(onClick = { viewModel.search(query) }, enabled = query.isNotBlank()) {
                    Icon(Icons.Default.Search, stringResource(R.string.search))
                }
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = {
                        query = ""
                        viewModel.clear()
                    }) {
                        Icon(Icons.Default.Close, stringResource(R.string.clear))
                    }
                }
            },
        )
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (val current = state) {
                SearchState.Initial -> Text(stringResource(R.string.search_prompt))
                SearchState.Searching -> CircularProgressIndicator()
                SearchState.Fail -> Text(
                    stringResource(R.string.search_error),
                    color = MaterialTheme.colorScheme.error,
                )
                is SearchState.Success -> {
                    if (current.tracks.isEmpty()) {
                        Text(stringResource(R.string.search_empty))
                    } else {
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(current.tracks, key = { it.id }) { track ->
                                TrackListItem(track, Modifier.clickable { selectedTrackId = track.id })
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    }
    val selectedTrack = (state as? SearchState.Success)?.tracks?.firstOrNull { it.id == selectedTrackId }
    if (selectedTrack != null) {
        AlertDialog(
            onDismissRequest = { selectedTrackId = null },
            title = { Text(stringResource(R.string.track_details)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(selectedTrack.title)
                    Text(selectedTrack.artist)
                    Text(selectedTrack.duration)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTrackId = null }) {
                    Text(stringResource(R.string.ok))
                }
            },
        )
    }

}

@Composable
fun TrackListItem(track: Track, modifier: Modifier = Modifier) {
    ListItem(
        modifier = modifier,
        leadingContent = { Text(stringResource(R.string.music_placeholder), style = MaterialTheme.typography.headlineSmall) },
        headlineContent = { Text(track.title) },
        supportingContent = { Text(track.artist) },
        trailingContent = { Text(track.duration) },
    )
}
