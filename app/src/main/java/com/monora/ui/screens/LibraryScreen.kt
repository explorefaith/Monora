package com.monora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import com.monora.library.IndexedTrack
import com.monora.library.TrackRepository
import com.monora.playback.PlayerState
import com.monora.ui.components.TrackCover
import com.monora.ui.components.TrackRowFull
import com.monora.ui.components.collectAsStateSafe
import com.monora.ui.components.formatDuration
import com.monora.ui.theme.MonoraTheme

private enum class LibraryTab { Songs, Albums, Artists }
private enum class SortMode { TitleAZ, MostPlayed }

@Composable
fun LibraryScreen() {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    val tracks by TrackRepository.tracks.collectAsStateSafe()
    val stats by com.monora.library.LocalData.stats.collectAsStateSafe()
    var tab by rememberSaveable { mutableStateOf(LibraryTab.Songs) }
    var sort by rememberSaveable { mutableStateOf(SortMode.TitleAZ) }
    var query by remember { mutableStateOf("") }

    val filtered = remember(tracks, query) {
        if (query.isBlank()) tracks
        else tracks.filter {
            it.track.title.contains(query, ignoreCase = true) ||
                it.track.artist.contains(query, ignoreCase = true)
        }
    }
    val sorted = remember(filtered, sort, stats) {
        when (sort) {
            SortMode.TitleAZ -> filtered.sortedBy { it.track.title.lowercase() }
            SortMode.MostPlayed -> filtered.sortedByDescending { stats.plays[it.track.path] ?: 0 }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 18.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Library",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceRaised)
                        .clickable { com.monora.playback.MonoraActions.navigate("settings") },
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

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LibraryTab.entries.forEach { entry ->
                    val selected = tab == entry
                    Text(
                        text = entry.name.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) colors.textPrimary else colors.textSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) colors.surface else Color.Transparent)
                            .clickable { tab = entry }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (tab == LibraryTab.Songs) {
                SearchField(value = query, onValueChange = { query = it })
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (sort == SortMode.TitleAZ) "Title (A-Z)" else "Most Played",
                        fontSize = 13.sp,
                        color = colors.textSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                sort = if (sort == SortMode.TitleAZ) SortMode.MostPlayed else SortMode.TitleAZ
                            }
                            .padding(6.dp)
                    )
                    Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.surface)
                                .clickable { if (sorted.isNotEmpty()) TrackRepository.play(context, tracks.indexOf(sorted.first())) }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    "Play",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Play",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.surface)
                                .clickable {
                                    if (sorted.isNotEmpty()) {
                                        TrackRepository.play(context, (sorted.indices).random())
                                        PlayerState.setShuffle(true)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Shuffle,
                                "Shuffle",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        when (tab) {
            LibraryTab.Songs -> SongsList(sorted, tracks, stats)
            LibraryTab.Albums -> AlbumsList(filtered, tracks, context)
            LibraryTab.Artists -> ArtistsList(filtered, tracks, context)
        }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit) {
    val colors = MonoraTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface),
        contentAlignment = Alignment.CenterStart
    ) {
        Icon(
            Icons.Filled.Search,
            "Search",
            tint = colors.textDisabled,
            modifier = Modifier.padding(start = 14.dp).size(18.dp)
        )
        if (value.isEmpty()) {
            Text(
                text = "Search title, artist",
                fontSize = 13.sp,
                color = colors.textDisabled,
                modifier = Modifier.padding(start = 42.dp)
            )
        }
        androidx.compose.foundation.text.BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 13.5.sp,
                color = colors.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 42.dp, end = 12.dp)
        )
    }
}

@Composable
private fun SongsList(sorted: List<IndexedTrack>, tracks: List<IndexedTrack>, stats: com.monora.library.ListeningStats) {
    val context = LocalContext.current
    val colors = MonoraTheme.colors
    val listState = rememberLazyListState()
    val letters = remember(sorted) {
        sorted.map { it.track.title.firstOrNull()?.uppercaseChar() ?: '#' }.distinct()
    }
    var scrollLetter by remember { mutableStateOf<Char?>(null) }
    LaunchedEffect(scrollLetter) {
        val letter = scrollLetter ?: return@LaunchedEffect
        val index = sorted.indexOfFirst {
            (it.track.title.firstOrNull()?.uppercaseChar() ?: '#') == letter
        }
        if (index >= 0) listState.animateScrollToItem(index)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 44.dp, bottom = 180.dp, top = 6.dp)
        ) {
            items(sorted, key = { it.track.path }) { item ->
                TrackRowFull(
                    item = item,
                    plays = stats.plays[item.track.path] ?: 0,
                    isCurrent = playerStatePath() == item.track.path,
                    onClick = { TrackRepository.play(context, tracks.indexOf(item)) }
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .padding(end = 8.dp, top = 30.dp, bottom = 190.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly
        ) {
            letters.forEach { letter ->
                Text(
                    text = letter.toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textDisabled,
                    modifier = Modifier.clickable { scrollLetter = letter }
                )
            }
        }
    }
}

@Composable
private fun playerStatePath(): String? {
    val state by PlayerState.state.collectAsStateSafe()
    return state.currentTrack?.path
}

@Composable
private fun AlbumsList(filtered: List<IndexedTrack>, tracks: List<IndexedTrack>, context: android.content.Context) {
    val colors = MonoraTheme.colors
    val albums = remember(filtered) {
        filtered.groupBy { it.track.album }.entries.sortedBy { it.key.lowercase() }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 180.dp, top = 6.dp)
    ) {
        items(albums, key = { it.key }) { (albumName, albumTracks) ->
            val first = albumTracks.first()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        PlayerState.setQueue(albumTracks.map { it.track }, 0)
                        com.monora.playback.MonoraActions.startService(context)
                    }
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackCover(
                    path = first.track.path,
                    albumId = first.albumId,
                    modifier = Modifier.size(52.dp),
                    cornerRadius = 10.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = albumName,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${first.track.artist} · ${albumTracks.size} songs",
                        fontSize = 11.5.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = formatDuration(albumTracks.sumOf { it.track.durationMs }),
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ArtistsList(filtered: List<IndexedTrack>, tracks: List<IndexedTrack>, context: android.content.Context) {
    val colors = MonoraTheme.colors
    val artists = remember(filtered) {
        filtered.groupBy { it.track.artist }.entries.sortedBy { it.key.lowercase() }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 180.dp, top = 6.dp)
    ) {
        items(artists, key = { it.key }) { (artistName, artistTracks) ->
            val first = artistTracks.first()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        PlayerState.setQueue(artistTracks.map { it.track }, 0)
                        com.monora.playback.MonoraActions.startService(context)
                    }
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackCover(
                    path = first.track.path,
                    albumId = first.albumId,
                    modifier = Modifier.size(52.dp),
                    cornerRadius = 100.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = artistName,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${artistTracks.size} songs",
                        fontSize = 11.5.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}
