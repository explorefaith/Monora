package com.monora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.monora.audio.NativeTrack
import com.monora.library.TrackRepository
import com.monora.online.OnlineService
import com.monora.online.OnlineTrack
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import com.monora.ui.theme.MonoraTheme
import kotlinx.coroutines.launch

@Composable
fun ExploreScreen() {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchInput by rememberSaveable { mutableStateOf("") }
    var activeQuery by rememberSaveable { mutableStateOf(OnlineService.queryFor("Quick Picks")) }
    var results by remember { mutableStateOf<List<OnlineTrack>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var resolvingUrl by remember { mutableStateOf<String?>(null) }

    fun runSearch(query: String, retries: Int = 1) {
        loading = true
        failed = false
        scope.launch {
            var found = OnlineService.search(query)
            if (found.isEmpty() && retries > 0) {
                kotlinx.coroutines.delay(1200)
                found = OnlineService.search(query)
            }
            results = found
            loading = false
            failed = found.isEmpty()
        }
    }

    LaunchedEffect(activeQuery) {
        runSearch(activeQuery)
    }

    fun playOnline(track: OnlineTrack) {
        if (resolvingUrl != null) return
        resolvingUrl = track.url
        scope.launch {
            val audioUrl = OnlineService.resolveAudioStreamUrl(track.url)
            resolvingUrl = null
            if (audioUrl == null) {
                failed = true
                return@launch
            }
            val native = NativeTrack(
                path = audioUrl,
                title = track.title,
                artist = track.uploader,
                album = "Online",
                durationMs = track.durationMs,
                thumbnail = track.thumbnailUrl
            )
            PlayerState.setQueue(listOf(native), 0)
            MonoraActions.startService(context)
            MonoraActions.openNowPlaying()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 20.dp, start = 20.dp, end = 20.dp, bottom = 180.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(bottom = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Explore",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceRaised)
                            .clickable { MonoraActions.navigate("settings") },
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

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surface),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Icon(
                        Icons.Filled.Search,
                        "Search",
                        tint = colors.textDisabled,
                        modifier = Modifier.padding(start = 14.dp).size(18.dp)
                    )
                    if (searchInput.isEmpty()) {
                        Text(
                            text = "Search online songs, artists, albums",
                            fontSize = 13.sp,
                            color = colors.textDisabled,
                            modifier = Modifier.padding(start = 42.dp)
                        )
                    }
                    androidx.compose.foundation.text.BasicTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 13.5.sp,
                            color = colors.textPrimary
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (searchInput.isNotBlank()) {
                                    activeQuery = searchInput
                                    runSearch(searchInput)
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 42.dp, end = 12.dp)
                    )
                }
            }

            item {
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OnlineService.moodChips.forEach { (chip, query) ->
                            val selected = activeQuery == query
                            Text(
                                text = chip,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selected) colors.onAccent else colors.textPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) colors.accent else colors.surface)
                                    .clickable {
                                        searchInput = ""
                                        activeQuery = query
                                        runSearch(query)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (failed) "CONNECTION FAILED" else "RESULTS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    color = if (failed) colors.accent else colors.textSecondary,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                )
            }

            if (loading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colors.accent, modifier = Modifier.size(30.dp))
                    }
                }
            } else if (failed || results.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.CloudOff,
                            "Offline",
                            tint = colors.textDisabled,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Could not reach YouTube",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = 14.dp)
                        )
                        Text(
                            text = "Check the connection and try again.",
                            fontSize = 13.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        Text(
                            text = "RETRY",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.5.sp,
                            color = colors.accent,
                            modifier = Modifier
                                .padding(top = 18.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { runSearch(activeQuery) }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                        )
                    }
                }
            } else {
                items(results.size) { index ->
                    val track = results[index]
                    OnlineRow(
                        track = track,
                        resolving = resolvingUrl == track.url,
                        onClick = { playOnline(track) }
                    )
                }
            }
        }

        if (resolvingUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF141311).copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = colors.accent, modifier = Modifier.size(34.dp))
                    Text(
                        text = "Resolving stream…",
                        fontSize = 13.sp,
                        color = Color.White,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OnlineRow(track: OnlineTrack, resolving: Boolean, onClick: () -> Unit) {
    val colors = MonoraTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !resolving, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            AsyncImage(
                model = track.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(112.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceRaised)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF141311).copy(alpha = 0.85f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = formatDurationShort(track.durationMs),
                    fontSize = 9.sp,
                    color = Color.White
                )
            }
            if (resolving) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF141311).copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.uploader,
                fontSize = 12.sp,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
        Icon(
            Icons.Filled.PlayArrow,
            "Play",
            tint = colors.accent,
            modifier = Modifier.size(24.dp)
        )
    }
}

fun formatDurationShort(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
