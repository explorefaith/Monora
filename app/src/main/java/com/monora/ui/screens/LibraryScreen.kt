package com.monora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monora.library.IndexedTrack
import com.monora.library.TrackRepository
import com.monora.playback.PlayerState
import com.monora.ui.components.MiniPlayer
import com.monora.ui.components.SearchField
import com.monora.ui.components.TrackCover
import com.monora.ui.components.collectAsStateSafe
import com.monora.ui.theme.MonoraTheme

@Composable
fun LibraryScreen(onOpenNowPlaying: () -> Unit) {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    val tracks by TrackRepository.tracks.collectAsStateSafe()
    val loading by TrackRepository.isLoading.collectAsStateSafe()
    val playerState by PlayerState.state.collectAsStateSafe()
    var query by remember { mutableStateOf("") }

    val filtered = remember(tracks, query) {
        if (query.isBlank()) tracks
        else tracks.filter {
            it.track.title.contains(query, ignoreCase = true) ||
                it.track.artist.contains(query, ignoreCase = true) ||
                it.track.album.contains(query, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 20.dp)) {
            Text(
                text = "MONORA",
                style = MonoraTheme.typography.displaySmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 24.dp, bottom = 4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${filtered.size} TRACKS READY",
                    style = MonoraTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                Text(
                    text = "${playerState.queueSize} IN QUEUE",
                    style = MonoraTheme.typography.labelMedium,
                    color = if (playerState.queueSize > 0) colors.accent else colors.textDisabled
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            SearchField(value = query, onValueChange = { query = it })
            Spacer(modifier = Modifier.height(8.dp))
        }

        Box(modifier = Modifier.weight(1f)) {
            if (loading) {
                CircularProgressIndicator(
                    color = colors.accent,
                    modifier = Modifier.align(Alignment.Center).size(32.dp)
                )
            } else if (filtered.isEmpty()) {
                Text(
                    text = "NO TRACKS FOUND",
                    style = MonoraTheme.typography.labelLarge,
                    color = colors.textDisabled,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(filtered, key = { _, item -> item.track.path }) { index, item ->
                        TrackRow(
                            item = item,
                            queueNumber = index + 1,
                            isCurrent = playerState.currentTrack?.path == item.track.path,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.path == item.track.path,
                            onClick = { TrackRepository.play(context, tracks.indexOf(item)) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(160.dp)) }
                }
            }
        }
    }

    MiniPlayer(onOpenNowPlaying = onOpenNowPlaying)
}

@Composable
private fun TrackRow(
    item: IndexedTrack,
    queueNumber: Int,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val colors = MonoraTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "%02d".format(queueNumber),
            style = MonoraTheme.typography.labelMedium,
            color = if (isCurrent) colors.accent else colors.textDisabled,
            modifier = Modifier.width(36.dp)
        )
        TrackCover(
            path = item.track.path,
            albumId = item.albumId,
            modifier = Modifier.size(44.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.track.title,
                style = MonoraTheme.typography.titleSmall,
                color = if (isCurrent) colors.accent else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.track.artist,
                style = MonoraTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isPlaying) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.accent)
            )
        }
    }
}
