package com.monora.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monora.library.TrackRepository
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.HazeMaterials

@Composable
fun VinylMiniPlayer(hazeState: HazeState) {
    val playerState by PlayerState.state.collectAsStateSafe()
    val position = PlaybackPositionState(playerState.isPlaying)
    val track = playerState.currentTrack ?: return

    val spin = rememberInfiniteTransition(label = "vinyl")
    val angle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "vinylAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(30.dp))
            .hazeEffect(hazeState, style = HazeMaterials.thin(containerColor = Color(0xFFFBFAF7)))
            .clickable { MonoraActions.openNowPlaying() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF141311))
                        .border(2.dp, Color(0xFF2B2A26), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    TrackCover(
                        path = track.path,
                        albumId = TrackRepository.albumIdFor(track.path),
                        modifier = Modifier
                            .size(34.dp)
                            .rotate(if (playerState.isPlaying) angle else 0f),
                        cornerRadius = 100.dp,
                        thumbnail = track.thumbnail
                    )
                }
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE12D22))
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1915),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    fontSize = 11.sp,
                    color = Color(0xFF5F5C55),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE6E3DB))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(
                                if (track.durationMs > 0) {
                                    (position.positionMs.toFloat() / track.durationMs).coerceIn(0f, 1f)
                                } else 0f
                            )
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE12D22))
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                Icons.Filled.SkipPrevious,
                "Previous",
                tint = Color(0xFF1A1915),
                modifier = Modifier
                    .size(26.dp)
                    .clickable { MonoraActions.skipPrevious() }
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF141311))
                    .clickable { PlayerState.togglePlay() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    "Play",
                    tint = Color(0xFFFBFAF7),
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                Icons.Filled.SkipNext,
                "Next",
                tint = Color(0xFF1A1915),
                modifier = Modifier
                    .size(26.dp)
                    .clickable { MonoraActions.skipNext() }
            )
        }
    }
}
