package com.example.playlistmaker.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Track

@Composable
fun SearchScreen(viewModel: SearchViewModel, onTrack: (Long) -> Unit) {
    val history by viewModel.queries.collectAsStateWithLifecycle(initialValue = emptyList())
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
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
                SearchState.Initial -> {
                    if (history.isEmpty()) {
                        Text(stringResource(R.string.search_prompt))
                    } else {
                        LazyColumn(Modifier.fillMaxSize()) {
                            item { Text(stringResource(R.string.history), Modifier.padding(vertical = 12.dp)) }
                            items(history) { previous ->
                                TextButton(onClick = {
                                    query = previous
                                    viewModel.search(previous)
                                }) { Text(previous) }
                            }
                        }
                    }
                }
                SearchState.Searching -> CircularProgressIndicator()
                is SearchState.Fail -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(R.string.search_error), color = MaterialTheme.colorScheme.error)
                    Button(onClick = {
                        query = current.query
                        viewModel.retry()
                    }) { Text(stringResource(R.string.search_retry)) }
                }
                is SearchState.Success -> {
                    if (current.tracks.isEmpty()) {
                        Text(stringResource(R.string.search_empty))
                    } else {
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(current.tracks, key = { it.id }) { track ->
                                TrackListItem(track, Modifier.clickable { onTrack(track.id) })
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackListItem(track: Track, modifier: Modifier = Modifier) {
    ListItem(
        modifier = modifier,
        leadingContent = { TrackArtwork(track, Modifier.size(48.dp)) },
        headlineContent = { Text(track.title) },
        supportingContent = { Text(track.artist) },
        trailingContent = { Text(track.duration) },
    )
}

@Composable
fun TrackArtwork(track: Track, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.music_placeholder), style = MaterialTheme.typography.headlineSmall)
        if (track.artworkUrl != null) {
            AsyncImage(
                model = track.artworkUrl,
                contentDescription = stringResource(R.string.track_cover),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
