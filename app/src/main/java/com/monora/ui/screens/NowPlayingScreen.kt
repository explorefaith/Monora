package com.monora.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.monora.audio.MonoraEngine
import com.monora.library.TrackRepository
import com.monora.lyrics.LrclibClient
import com.monora.lyrics.SyncedLyrics
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import com.monora.ui.components.PlaybackPositionState
import com.monora.ui.components.QueueSheet
import com.monora.ui.components.SeekBar
import com.monora.ui.components.TrackCover
import com.monora.ui.components.collectAsStateSafe
import com.monora.ui.theme.MonoraTheme

@Composable
fun NowPlayingOverlay(onDismiss: () -> Unit) {
    val colors = MonoraTheme.colors
    val playerState by PlayerState.state.collectAsStateSafe()
    val position = PlaybackPositionState(playerState.isPlaying)
    val track = playerState.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }

    BackHandler { onDismiss() }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 56.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.KeyboardArrowDown, "Dismiss", tint = colors.textSecondary)
                }
                Text(
                    text = "NOW PLAYING",
                    style = MonoraTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                IconButton(onClick = { showQueue = true }) {
                    Icon(Icons.Filled.Repeat, "Queue", tint = colors.textSecondary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!showLyrics) {
                TrackCover(
                    path = track.path,
                    albumId = TrackRepository.albumIdFor(track.path),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                )
            } else {
                LyricsPanel(
                    track = track,
                    positionMs = position.positionMs,
                    isPlaying = playerState.isPlaying
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = track.title.uppercase(),
                style = MonoraTheme.typography.headlineSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.basicMarquee()
            )
            Text(
                text = track.artist.uppercase(),
                style = MonoraTheme.typography.labelMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            SeekBar(
                positionMs = position.positionMs,
                durationMs = track.durationMs,
                onSeek = { MonoraEngine.seek(it) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { PlayerState.setShuffle(!playerState.shuffleEnabled) }) {
                    Icon(
                        Icons.Filled.Shuffle,
                        "Shuffle",
                        tint = if (playerState.shuffleEnabled) colors.accent else colors.textSecondary
                    )
                }
                IconButton(onClick = { MonoraActions.skipPrevious() }) {
                    Icon(Icons.Filled.SkipPrevious, "Previous", tint = colors.textPrimary, modifier = Modifier.size(34.dp))
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (playerState.isPlaying) colors.textPrimary else colors.accent)
                        .clickable { PlayerState.togglePlay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        "Play",
                        tint = colors.background,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = { MonoraActions.skipNext() }) {
                    Icon(Icons.Filled.SkipNext, "Next", tint = colors.textPrimary, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = {
                    PlayerState.setRepeatMode((playerState.repeatMode + 1) % 3)
                }) {
                    Icon(
                        if (playerState.repeatMode == 2) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                        "Repeat",
                        tint = if (playerState.repeatMode > 0) colors.accent else colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "LYRICS",
                style = MonoraTheme.typography.labelLarge,
                color = if (showLyrics) colors.accent else colors.textSecondary,
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .clickable { showLyrics = !showLyrics }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        AnimatedVisibility(
            visible = showQueue,
            enter = fadeIn() + slideInVertically(tween(240)) { it },
            exit = fadeOut() + slideOutVertically(tween(240)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            QueueSheet(onDismiss = { showQueue = false })
        }
    }
}

@Composable
fun LyricsPanel(track: com.monora.audio.NativeTrack, positionMs: Long, isPlaying: Boolean) {
    val colors = MonoraTheme.colors
    val lyrics by produceState<SyncedLyrics?>(initialValue = null, track.path) {
        value = LrclibClient.fetch(track)
    }

    if (lyrics == null) {
        Box(modifier = Modifier.fillMaxWidth().height(340.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "NO SYNCED LYRICS",
                style = MonoraTheme.typography.labelLarge,
                color = colors.textDisabled
            )
        }
        return
    }

    val lines = lyrics!!.lines
    val activeIndex = remember(positionMs, lines) {
        var low = 0
        var high = lines.size - 1
        var result = -1
        while (low <= high) {
            val middle = (low + high) / 2
            if (lines[middle].timeMs <= positionMs) {
                result = middle
                low = middle + 1
            } else {
                high = middle - 1
            }
        }
        result
    }
    val listState = rememberLazyListState()
    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0) {
            val anchor = (activeIndex - 4).coerceAtLeast(0)
            listState.animateScrollToItem(anchor)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(lines.size) { index ->
            val isActive = index == activeIndex
            Text(
                text = lines[index].text.ifEmpty { "..." },
                style = MonoraTheme.typography.titleLarge.copy(
                    fontSize = if (isActive) 22.sp else 17.sp,
                    lineHeight = 34.sp
                ),
                color = when {
                    isActive -> colors.accent
                    index < activeIndex -> colors.textDisabled
                    else -> colors.textSecondary
                },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }
    }
}
