package com.monora.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monora.playback.PlayerState
import com.monora.ui.theme.MonoraTheme
import kotlinx.coroutines.flow.StateFlow

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

@Composable
fun SeekBar(positionMs: Long, durationMs: Long, onSeek: (Long) -> Unit) {
    val colors = MonoraTheme.colors
    var dragging by remember { mutableLongStateOf(-1L) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .pointerInput(durationMs) {
                    var fraction = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            fraction = (offset.x / size.width).coerceIn(0f, 1f)
                            dragging = (fraction * durationMs).toLong()
                        },
                        onDragEnd = {
                            if (dragging >= 0) onSeek(dragging)
                            dragging = -1
                        },
                        onDragCancel = { dragging = -1 },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                            dragging = (fraction * durationMs).toLong()
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.outline)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(
                        if (dragging >= 0) (dragging.toFloat() / durationMs).coerceIn(0f, 1f)
                        else if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
                        else 0f
                    )
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.accent)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(if (dragging >= 0) dragging else positionMs),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = colors.textSecondary
            )
            Text(
                text = formatTime(durationMs),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
fun QueueSheet(onDismiss: () -> Unit) {
    val colors = MonoraTheme.colors
    val playerState by PlayerState.state.collectAsStateSafe()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(colors.surface)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "QUEUE ${playerState.queueSize}",
                style = MonoraTheme.typography.labelLarge,
                color = colors.textPrimary
            )
            Text(
                text = "CLOSE",
                style = MonoraTheme.typography.labelLarge,
                color = colors.accent,
                modifier = Modifier.clickable { onDismiss() }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            itemsIndexed(playerState.tracks) { index, track ->
                val isCurrent = index == playerState.currentIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            PlayerState.setQueue(playerState.tracks, index)
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "%02d".format(index + 1),
                        style = MonoraTheme.typography.labelMedium,
                        color = if (isCurrent) colors.accent else colors.textDisabled,
                        modifier = Modifier.width(34.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MonoraTheme.typography.titleSmall,
                            color = if (isCurrent) colors.accent else colors.textPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = track.artist,
                            style = MonoraTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = formatTime(track.durationMs),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}
