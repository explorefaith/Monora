package com.monora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.monora.library.ScannerBridge
import com.monora.library.ScannedTrack
import com.monora.library.TrackRepository
import com.monora.playback.PlayerState
import com.monora.playback.MonoraActions
import com.monora.ui.theme.MonoraTheme

@Composable
fun FoldersScreen(onOpenNowPlaying: () -> Unit) {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    var currentPath by remember { mutableStateOf("/storage/emulated/0") }
    var directories by remember(currentPath) { mutableStateOf(emptyArray<String>()) }
    var tracks by remember(currentPath) { mutableStateOf(emptyArray<ScannedTrack>()) }
    LaunchedEffect(currentPath) {
        directories = withContext(Dispatchers.IO) {
            runCatching { ScannerBridge.listDirectories(currentPath) }.getOrDefault(emptyArray())
        }
        tracks = withContext(Dispatchers.IO) {
            runCatching { ScannerBridge.listTracks(currentPath) }.getOrDefault(emptyArray())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "FOLDERS",
                style = MonoraTheme.typography.displaySmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 24.dp, bottom = 4.dp)
            )
            Text(
                text = currentPath.substringAfterLast('/').uppercase(),
                style = MonoraTheme.typography.labelMedium,
                color = colors.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (currentPath != "/storage/emulated/0") {
                item {
                    Text(
                        text = ".. UP ONE LEVEL",
                        style = MonoraTheme.typography.labelLarge,
                        color = colors.textSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                currentPath = currentPath.substringBeforeLast('/')
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    )
                }
            }
            items(directories) { directory ->
                Text(
                    text = "/ ${directory.substringAfterLast('/')}",
                    style = MonoraTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { currentPath = directory }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
            if (tracks.isNotEmpty()) {
                item {
                    Text(
                        text = "${tracks.size} AUDIO FILES",
                        style = MonoraTheme.typography.labelMedium,
                        color = colors.textDisabled,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
            }
            items(tracks) { track ->
                TrackFileRow(
                    track = track,
                    onClick = {
                        val queue = tracks.map {
                            com.monora.audio.NativeTrack(
                                path = it.path,
                                title = it.title,
                                artist = it.artist,
                                album = it.album,
                                durationMs = it.durationMs
                            )
                        }
                        val startIndex = tracks.indexOf(track)
                        PlayerState.initialize()
                        PlayerState.setQueue(queue, startIndex)
                        MonoraActions.startService(context)
                        onOpenNowPlaying()
                    }
                )
            }
            item { Spacer(modifier = Modifier.height(190.dp)) }
        }
    }
}

@Composable
private fun TrackFileRow(track: ScannedTrack, onClick: () -> Unit) {
    val colors = MonoraTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(34.dp)
                .background(colors.accent, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MonoraTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                style = MonoraTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "${track.durationMs / 1000}s",
            style = MonoraTheme.typography.labelSmall,
            color = colors.textDisabled
        )
    }
}
