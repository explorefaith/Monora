package com.monora.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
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
import com.monora.library.LocalData
import com.monora.library.MusicDownloader
import com.monora.library.TrackRepository
import com.monora.online.AudiusClient
import com.monora.online.JamendoClient
import com.monora.online.OnlineService
import com.monora.online.OnlineTrack
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import com.monora.ui.components.collectAsStateSafe
import com.monora.ui.theme.MonoraTheme
import kotlinx.coroutines.launch

private val discoverSources = listOf("AUDIUS", "JAMENDO", "YOUTUBE")

private val audiusCategories = listOf(
    "Trending Week", "Underground", "Electronic", "Hip-Hop",
    "Bangla", "Hindi", "English"
)

private val jamendoCategories = listOf(
    "Latest Releases", "Popular Week", "Bangla", "Hindi", "English"
)

@Composable
fun ExploreScreen() {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var source by rememberSaveable { mutableStateOf("AUDIUS") }
    var category by rememberSaveable { mutableStateOf("Trending Week") }
    var searchInput by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf(listOf<OnlineTrack>()) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var resolvingUrl by remember { mutableStateOf<String?>(null) }
    var downloadingUrl by remember { mutableStateOf<String?>(null) }
    val jamendoKey by LocalData.jamendoKey.collectAsStateSafe()

    fun categoriesFor(sourceName: String): List<String> = when (sourceName) {
        "AUDIUS" -> audiusCategories
        "JAMENDO" -> jamendoCategories
        else -> OnlineService.youtubeCategories.map { it.first }
    }

    fun runSearch(query: String) {
        loading = true
        failed = false
        notice = null
        scope.launch {
            val found = when (source) {
                "AUDIUS" -> AudiusClient.searchAudius(query)
                "JAMENDO" -> {
                    if (!JamendoClient.isConfigured(jamendoKey)) {
                        notice = "Add your free Jamendo API key in Settings → ONLINE"
                        emptyList()
                    } else JamendoClient.search(jamendoKey, query)
                }
                else -> OnlineService.search(query)
            }
            results = found
            loading = false
            failed = found.isEmpty() && notice == null
        }
    }

    fun loadCategory(categoryName: String) {
        loading = true
        failed = false
        notice = null
        results = emptyList()
        scope.launch {
            val found = when (source) {
                "AUDIUS" -> when (categoryName) {
                    "Trending Week" -> AudiusClient.trending()
                    "Underground" -> AudiusClient.trending(underground = true)
                    "Electronic", "Hip-Hop" -> AudiusClient.trending(genre = categoryName)
                    else -> AudiusClient.searchAudius("$categoryName song")
                }
                "JAMENDO" -> {
                    if (!JamendoClient.isConfigured(jamendoKey)) {
                        notice = "Add your free Jamendo API key in Settings → ONLINE (developer.jamendo.com)"
                        failed = true
                        emptyList()
                    } else when (categoryName) {
                        "Latest Releases" -> JamendoClient.latest(jamendoKey)
                        "Popular Week" -> JamendoClient.popular(jamendoKey)
                        else -> JamendoClient.search(jamendoKey, categoryName)
                    }
                }
                else -> OnlineService.search(OnlineService.queryFor(categoryName))
            }
            results = found
            loading = false
            failed = found.isEmpty() && notice == null
        }
    }

    LaunchedEffect(source, category, jamendoKey) {
        loadCategory(category)
    }

    fun playOnline(track: OnlineTrack) {
        if (resolvingUrl != null) return
        resolvingUrl = track.playbackUrl
        scope.launch {
            val audioUrl = if (track.needsResolve) {
                OnlineService.resolveAudioStreamUrl(track.playbackUrl)
            } else {
                AudiusClient.resolveRedirect(track.playbackUrl)
            }
            resolvingUrl = null
            if (audioUrl == null) {
                notice = "Could not resolve this track — try another one."
                return@launch
            }
            val native = NativeTrack(
                path = audioUrl,
                title = track.title,
                artist = track.uploader,
                album = "Discover",
                durationMs = track.durationMs,
                thumbnail = track.coverUrl
            )
            PlayerState.setQueue(listOf(native), 0)
            MonoraActions.startService(context)
            MonoraActions.openNowPlaying()
        }
    }

    fun downloadTrack(track: OnlineTrack) {
        if (downloadingUrl != null) return
        downloadingUrl = track.playbackUrl
        scope.launch {
            val saved = MusicDownloader.download(track, jamendoKey)
            downloadingUrl = null
            if (saved != null) {
                LocalData.setArtworkFor(saved, track.coverUrl)
                TrackRepository.load(context)
                Toast.makeText(context, "Saved — check Library", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Download failed", Toast.LENGTH_SHORT).show()
            }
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
                        text = "Discover",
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
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    discoverSources.forEach { sourceName ->
                        val selected = source == sourceName
                        Text(
                            text = sourceName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) colors.onAccent else colors.textPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) colors.accent else colors.surface)
                                .clickable {
                                    source = sourceName
                                    category = categoriesFor(sourceName).first()
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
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
                            text = "Search $source catalog",
                            fontSize = 13.sp,
                            color = colors.textDisabled,
                            modifier = Modifier.padding(start = 42.dp)
                        )
                    }
                    BasicTextField(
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
                                if (searchInput.isNotBlank()) runSearch(searchInput)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 42.dp, end = 12.dp)
                    )
                }
            }

            item {
                LazyRow(
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categoriesFor(source).size) { index ->
                        val categoryName = categoriesFor(source)[index]
                        val selected = category == categoryName
                        Text(
                            text = categoryName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) colors.onAccent else colors.textPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) colors.accent else colors.surface)
                                .clickable {
                                    category = categoryName
                                    loadCategory(categoryName)
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            item {
                Text(
                    text = when {
                        notice != null -> "NOTICE"
                        failed -> "NOTHING FOUND"
                        loading -> "LOADING"
                        else -> category.uppercase()
                    },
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
            } else if (notice != null) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 50.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = notice!!,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        Text(
                            text = "developer.jamendo.com gives a free key instantly.",
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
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
                            text = "Nothing found in this catalog",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = 14.dp)
                        )
                        Text(
                            text = "Check the connection or try another category.",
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
                                .clickable { loadCategory(category) }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                        )
                    }
                }
            } else {
                items(results.size) { index ->
                    val track = results[index]
                    DiscoverRow(
                        track = track,
                        busy = resolvingUrl == track.playbackUrl || downloadingUrl == track.playbackUrl,
                        onPlay = { playOnline(track) },
                        onDownload = { downloadTrack(track) }
                    )
                }
            }
        }

        if (resolvingUrl != null || downloadingUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF141311).copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = colors.accent, modifier = Modifier.size(34.dp))
                    Text(
                        text = if (resolvingUrl != null) "Resolving stream…" else "Downloading…",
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
private fun DiscoverRow(
    track: OnlineTrack,
    busy: Boolean,
    onPlay: () -> Unit,
    onDownload: () -> Unit
) {
    val colors = MonoraTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            AsyncImage(
                model = track.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceRaised)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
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
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = track.uploader,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = true)
                )
                Text(
                    text = track.source,
                    fontSize = 10.sp,
                    color = colors.textDisabled,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
        Icon(
            Icons.Filled.Download,
            "Download",
            tint = colors.textSecondary,
            modifier = Modifier
                .size(22.dp)
                .clickable { onDownload() }
                .padding(2.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(colors.surfaceRaised)
                .clickable { onPlay() },
            contentAlignment = Alignment.Center
        ) {
            if (busy) {
                CircularProgressIndicator(
                    color = colors.accent,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    Icons.Filled.PlayArrow,
                    "Play",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

fun formatDurationShort(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
