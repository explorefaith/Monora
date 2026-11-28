package com.monora.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monora.audio.MonoraEngine
import com.monora.library.LocalData
import com.monora.library.TrackRepository
import com.monora.lyrics.LrclibClient
import com.monora.lyrics.SyncedLyrics
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import com.monora.ui.components.PlaybackPositionState
import com.monora.ui.components.QueueSheet
import com.monora.ui.components.TrackCover
import com.monora.ui.components.collectAsStateSafe
import com.monora.ui.components.formatDuration
import com.monora.ui.theme.DotDisplay
import com.monora.ui.theme.MonoraTheme
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NowPlayingOverlay(onDismiss: () -> Unit) {
    val colors = MonoraTheme.colors
    val playerState by PlayerState.state.collectAsStateSafe()
    val position = PlaybackPositionState(playerState.isPlaying)
    val track = playerState.currentTrack ?: return
    val favorites by LocalData.favorites.collectAsStateSafe()
    val isFavorite = track.path in favorites
    var showLyrics by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }

    val fraction = if (track.durationMs > 0) {
        (position.positionMs.toFloat() / track.durationMs).coerceIn(0f, 1f)
    } else 0f
    val animatedFraction by animateFloatAsState(fraction, tween(220), label = "ringFraction")

    BackHandler { onDismiss() }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        "Dismiss",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "Now playing",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .clickable { showLyrics = !showLyrics },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "≡",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }

            if (!showLyrics) {
                VinylDisc(
                    fraction = animatedFraction,
                    isPlaying = playerState.isPlaying,
                    trackPath = track.path,
                    thumbnail = track.thumbnail,
                    albumId = TrackRepository.albumIdFor(track.path),
                    onSeekFraction = { fractionRequested ->
                        if (track.durationMs > 0) {
                            PlayerState.seek((fractionRequested * track.durationMs).toLong())
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LyricsPanel(track = track, positionMs = position.positionMs)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = track.title.uppercase(),
                    fontFamily = DotDisplay,
                    fontSize = 25.sp,
                    lineHeight = 29.sp,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) colors.accent else colors.textSecondary,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { LocalData.toggleFavorite(track.path) }
                )
            }
            Text(
                text = track.artist,
                fontSize = 14.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(start = 24.dp, top = 4.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                val extension = track.path.substringAfterLast('.', "MP3").uppercase()
                Badge(text = extension, filled = true)
                Spacer(modifier = Modifier.width(8.dp))
                Badge(text = formatDuration(track.durationMs), filled = false)
                if (extension == "FLAC") {
                    Spacer(modifier = Modifier.width(8.dp))
                    Badge(text = "LOSSLESS", filled = false)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(position.positionMs),
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
                Text(
                    text = formatDuration(track.durationMs),
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surface)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Shuffle,
                    "Shuffle",
                    tint = if (playerState.shuffleEnabled) colors.accent else colors.textSecondary,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { PlayerState.setShuffle(!playerState.shuffleEnabled) }
                )
                Icon(
                    Icons.Filled.SkipPrevious,
                    "Previous",
                    tint = colors.textPrimary,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { MonoraActions.skipPrevious() }
                )
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(colors.textPrimary)
                        .clickable { PlayerState.togglePlay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        "Play",
                        tint = colors.background,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Icon(
                    Icons.Filled.SkipNext,
                    "Next",
                    tint = colors.textPrimary,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { MonoraActions.skipNext() }
                )
                Icon(
                    if (playerState.repeatMode == 2) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                    "Repeat",
                    tint = if (playerState.repeatMode > 0) colors.accent else colors.textSecondary,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { PlayerState.setRepeatMode((playerState.repeatMode + 1) % 3) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showQueue = true }
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Queue (${playerState.queueSize})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = "VIEW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    color = colors.accent
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        AnimatedVisibility(
            visible = showQueue,
            enter = fadeIn(tween(200)) + slideInVertically(tween(240)) { it },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(220)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            QueueSheet(onDismiss = { showQueue = false })
        }
    }
}

@Composable
private fun Badge(text: String, filled: Boolean) {
    val colors = MonoraTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (filled) colors.textPrimary else colors.surfaceRaised)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (filled) colors.background else colors.textSecondary
        )
    }
}

@Composable
private fun VinylDisc(
    fraction: Float,
    isPlaying: Boolean,
    trackPath: String,
    thumbnail: String,
    albumId: Long,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonoraTheme.colors
    val spin = rememberInfiniteTransition(label = "disc")
    val spinAngle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "discAngle"
    )
    val discAngle = if (isPlaying) spinAngle else 0f
    val ringAngle = -90f + 360f * fraction
    val ringDot = Offset(
        x = 0.5f + 0.5f * cos(Math.toRadians(ringAngle.toDouble())).toFloat(),
        y = 0.5f + 0.5f * sin(Math.toRadians(ringAngle.toDouble())).toFloat()
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(horizontal = 30.dp)
            .pointerInput(trackPath) {
                detectTapGestures { offset ->
                    onSeekFraction(angleToFraction(offset, size.width, size.height))
                }
            }
            .pointerInput(trackPath) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onSeekFraction(angleToFraction(change.position, size.width, size.height))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radiusOuter = size.minDimension / 2f
            drawCircle(
                color = colors.outline,
                radius = radiusOuter * 0.99f,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f))
                )
            )
            drawCircle(
                color = colors.outline,
                radius = radiusOuter * 0.86f,
                style = Stroke(width = 2.dp.toPx())
            )
            drawArc(
                color = colors.accent,
                startAngle = -90f,
                sweepAngle = 360f * fraction,
                useCenter = false,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = colors.accent,
                radius = 8.dp.toPx(),
                center = Offset(ringDot.x * size.width, ringDot.y * size.height)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(38.dp)
                .clip(CircleShape)
                .background(colors.surface),
            contentAlignment = Alignment.Center
        ) {
            TrackCover(
                path = trackPath,
                albumId = albumId,
                modifier = Modifier.fillMaxSize().rotate(discAngle),
                cornerRadius = 999.dp,
                thumbnail = thumbnail
            )
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

private fun angleToFraction(offset: Offset, width: Int, height: Int): Float {
    val dx = offset.x - width / 2f
    val dy = offset.y - height / 2f
    val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    return (((angle + 90f) + 360f) % 360f) / 360f
}

@Composable
fun LyricsPanel(track: com.monora.audio.NativeTrack, positionMs: Long) {
    val colors = MonoraTheme.colors
    val lyrics by produceState<SyncedLyrics?>(initialValue = null, track.path) {
        value = LrclibClient.fetch(track)
    }

    if (lyrics == null) {
        Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "No synced lyrics found",
                fontSize = 13.sp,
                color = colors.textSecondary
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
                fontSize = if (isActive) 20.sp else 15.sp,
                lineHeight = 28.sp,
                color = when {
                    isActive -> colors.textPrimary
                    index < activeIndex -> colors.textDisabled
                    else -> colors.textSecondary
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
