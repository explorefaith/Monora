package com.monora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monora.library.LocalData
import com.monora.library.TrackRepository
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import com.monora.ui.components.formatDuration
import com.monora.ui.components.TrackCover
import com.monora.ui.components.TrackRowFull
import com.monora.ui.components.collectAsStateSafe
import com.monora.ui.theme.MonoraTheme

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    val tracks by TrackRepository.tracks.collectAsStateSafe()
    val stats by LocalData.stats.collectAsStateSafe()
    var statsExpanded by rememberSaveable { mutableStateOf(false) }

    val topTracks = remember(tracks, stats) {
        tracks.sortedByDescending { stats.plays[it.track.path] ?: 0 }.take(4)
    }
    val sorted = remember(tracks, stats) {
        tracks.sortedByDescending { stats.plays[it.track.path] ?: 0 }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = 20.dp, start = 20.dp, end = 20.dp, bottom = 180.dp
            )
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Home",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceRaised)
                                .clickable { onNavigate("library") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Search,
                                "Search",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceRaised)
                                .clickable { onNavigate("settings") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Settings,
                                "Settings",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 30.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FEATURED MUSIC",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.surface)
                            .clickable {
                                if (tracks.isNotEmpty()) {
                                    TrackRepository.play(context, (tracks.indices).random())
                                    PlayerState.setShuffle(true)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Shuffle,
                            "Shuffle all",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Shuffle all",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(topTracks.size) { index ->
                        val item = topTracks[index]
                        FeaturedCard(
                            item = item,
                            plays = stats.plays[item.track.path] ?: 0,
                            onClick = { TrackRepository.play(context, tracks.indexOf(item)) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 34.dp, bottom = 12.dp)
                        .height(1.dp)
                        .background(colors.outline)
                ) {}
            }

            item {
                StatsCard(stats = stats, expanded = statsExpanded, onToggle = { statsExpanded = !statsExpanded })
            }

            item {
                Text(
                    text = "ALL TRACKS (${tracks.size})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 30.dp, bottom = 6.dp)
                )
            }

            items(items = sorted, key = { it.track.path }) { item ->
                TrackRowFull(
                    item = item,
                    plays = stats.plays[item.track.path] ?: 0,
                    isCurrent = playerStatePath() == item.track.path,
                    onClick = { TrackRepository.play(context, tracks.indexOf(item)) }
                )
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun playerStatePath(): String? {
    val state by com.monora.playback.PlayerState.state.collectAsStateSafe()
    return state.currentTrack?.path
}

@Composable
private fun FeaturedCard(
    item: com.monora.library.IndexedTrack,
    plays: Int,
    onClick: () -> Unit
) {
    val colors = MonoraTheme.colors
    Column(
        modifier = Modifier
            .width(168.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Box {
            TrackCover(
                path = item.track.path,
                albumId = item.albumId,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                cornerRadius = 16.dp
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.92f))
                    .clickable { onClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    "Play",
                    tint = Color(0xFF141311),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = item.track.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = item.track.artist,
            fontSize = 12.sp,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
        )
        Text(
            text = formatDuration(item.track.durationMs),
            fontSize = 11.sp,
            color = colors.textDisabled
        )
    }
}

@Composable
private fun StatsCard(stats: com.monora.library.ListeningStats, expanded: Boolean, onToggle: () -> Unit) {
    val colors = MonoraTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .clickable { onToggle() }
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.PlayArrow,
                "Stats",
                tint = colors.accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LISTENING STATS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    color = colors.textPrimary
                )
                Text(
                    text = "${stats.totalPlays} total plays · tap to expand insights",
                    fontSize = 12.5.sp,
                    color = colors.textSecondary
                )
            }
            Icon(
                if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                "Expand",
                tint = colors.textSecondary
            )
        }
        if (expanded) {
            Spacer(modifier = Modifier.height(14.dp))
            val top = stats.plays.entries.sortedByDescending { it.value }.take(3)
            if (top.isEmpty()) {
                Text(
                    text = "Play a few songs to build your insights.",
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
            } else {
                top.forEach { (path, count) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(colors.accent)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = path.substringAfterLast('/'),
                            fontSize = 13.sp,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$count plays",
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}
