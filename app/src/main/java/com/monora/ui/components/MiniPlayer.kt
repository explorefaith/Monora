package com.monora.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monora.library.TrackRepository
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import com.monora.ui.theme.MonoraTheme

@Composable
fun MiniPlayer() {
    val colors = MonoraTheme.colors
    val playerState by PlayerState.state.collectAsStateSafe()
    val position = PlaybackPositionState(playerState.isPlaying)
    val track = playerState.currentTrack ?: return

    val progress by animateFloatAsState(
        targetValue = if (track.durationMs > 0) {
            (position.positionMs.toFloat() / track.durationMs).coerceIn(0f, 1f)
        } else 0f,
        label = "miniProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface.copy(alpha = 0.88f))
            .clickable { MonoraActions.openNowPlaying() }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    if (dragAmount < -24) MonoraActions.openNowPlaying()
                }
            }
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(colors.outline)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(2.dp)
                    .background(colors.accent)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackCover(
                path = track.path,
                albumId = TrackRepository.albumIdFor(track.path),
                modifier = Modifier.size(46.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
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
            IconButton(onClick = { MonoraActions.skipPrevious() }) {
                Icon(
                    Icons.Filled.SkipPrevious,
                    contentDescription = "Previous",
                    tint = colors.textPrimary
                )
            }
            IconButton(onClick = { PlayerState.togglePlay() }) {
                Icon(
                    if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Play",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
            IconButton(onClick = { MonoraActions.skipNext() }) {
                Icon(
                    Icons.Filled.SkipNext,
                    contentDescription = "Next",
                    tint = colors.textPrimary
                )
            }
        }
    }
}
