package com.monora.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import com.monora.audio.MonoraEngine
import kotlinx.coroutines.delay

data class PlaybackPosition(
    val positionMs: Long = 0,
    val durationMs: Long = 0
)

@Composable
fun PlaybackPositionState(isPlaying: Boolean): PlaybackPosition {
    val initial = remember { PlaybackPosition(MonoraEngine.positionMs(), MonoraEngine.durationMs()) }
    val position by produceState(initial, isPlaying) {
        while (true) {
            value = PlaybackPosition(MonoraEngine.positionMs(), MonoraEngine.durationMs())
            delay(if (isPlaying) 120L else 500L)
        }
    }
    return position
}
