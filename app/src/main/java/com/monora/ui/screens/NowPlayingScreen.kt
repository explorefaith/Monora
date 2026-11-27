package com.monora.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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

private val Glass = Color.White.copy(alpha = 0.10f)
private val GlassBorder = Color.White.copy(alpha = 0.16f)

@Composable
fun NowPlayingOverlay(onDismiss: () -> Unit) {
    val playerState by PlayerState.state.collectAsStateSafe()
    val position = PlaybackPositionState(playerState.isPlaying)
    val track = playerState.currentTrack ?: return
    var showLyrics by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    val context = LocalContext.current

    BackHandler { onDismiss() }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF141311))) {
        AsyncImage(
            model = track.thumbnail.ifBlank {
                TrackRepository.coverModel(track.path, TrackRepository.albumIdFor(track.path))
            },
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(40.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF141311).copy(alpha = 0.68f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Glass)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        "Dismiss",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "NOW PLAYING",
                    fontSize = 11.sp,
                    letterSpacing = 2.5.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Glass)
                        .clickable { showQueue = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "≡",
                        fontSize = 17.sp,
                        color = Color.White
                    )
                }
            }

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (!showLyrics) {
                    TrackCover(
                        path = track.path,
                        albumId = TrackRepository.albumIdFor(track.path),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(330.dp),
                        cornerRadius = 24.dp,
                        thumbnail = track.thumbnail
                    )
                } else {
                    LyricsPanel(
                        track = track,
                        positionMs = position.positionMs
                    )
                }
            }

            Column(modifier = Modifier.padding(top = 26.dp, bottom = 6.dp)) {
                Text(
                    text = track.title,
                    fontSize = 24.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.basicMarquee()
                )
                Text(
                    text = track.artist,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Glass)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                SeekBar(
                    positionMs = position.positionMs,
                    durationMs = track.durationMs,
                    onSeek = { MonoraEngine.seek(it) }
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Shuffle,
                        "Shuffle",
                        tint = if (playerState.shuffleEnabled) Color(0xFFFF6B5E) else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { PlayerState.setShuffle(!playerState.shuffleEnabled) }
                    )
                    Icon(
                        Icons.Filled.SkipPrevious,
                        "Previous",
                        tint = Color.White,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { MonoraActions.skipPrevious() }
                    )
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(33.dp))
                            .background(Color.White)
                            .clickable { PlayerState.togglePlay() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            "Play",
                            tint = Color(0xFF141311),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Icon(
                        Icons.Filled.SkipNext,
                        "Next",
                        tint = Color.White,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { MonoraActions.skipNext() }
                    )
                    Icon(
                        if (playerState.repeatMode == 2) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                        "Repeat",
                        tint = if (playerState.repeatMode > 0) Color(0xFFFF6B5E) else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { PlayerState.setRepeatMode((playerState.repeatMode + 1) % 3) }
                    )
                }
            }

            Text(
                text = if (showLyrics) "HIDE LYRICS" else "SHOW LYRICS",
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                color = if (showLyrics) Color(0xFFFF6B5E) else Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { showLyrics = !showLyrics }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        AnimatedVisibility(
            visible = showQueue,
            enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it },
            exit = fadeOut(tween(220)) + slideOutVertically(tween(240)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            QueueSheet(onDismiss = { showQueue = false })
        }
    }
}

@Composable
fun LyricsPanel(track: com.monora.audio.NativeTrack, positionMs: Long) {
    val lyrics by produceState<SyncedLyrics?>(initialValue = null, track.path) {
        value = LrclibClient.fetch(track)
    }

    if (lyrics == null) {
        Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "No synced lyrics found",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.5f)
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
        if (activeIndex >= 3) {
            listState.animateScrollToItem((activeIndex - 3).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(lines.size) { index ->
            val isActive = index == activeIndex
            Text(
                text = lines[index].text.ifEmpty { "···" },
                fontSize = if (isActive) 21.sp else 16.sp,
                lineHeight = 30.sp,
                color = when {
                    isActive -> Color.White
                    index < activeIndex -> Color.White.copy(alpha = 0.35f)
                    else -> Color.White.copy(alpha = 0.6f)
                },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp)
            )
        }
    }
}
