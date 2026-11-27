package com.monora.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monora.library.LocalData
import com.monora.library.TrackRepository
import com.monora.ui.components.TrackCover
import com.monora.ui.components.TrackRowFull
import com.monora.ui.components.collectAsStateSafe
import com.monora.ui.components.formatDuration
import com.monora.ui.theme.MonoraTheme

@Composable
fun FavoritesScreen() {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    val tracks by TrackRepository.tracks.collectAsStateSafe()
    val favorites by LocalData.favorites.collectAsStateSafe()
    val stats by LocalData.stats.collectAsStateSafe()

    val favoriteTracks = tracks.filter { it.track.path in favorites }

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
                        text = "Favorites",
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
            }

            if (favoriteTracks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(190.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceRaised.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Favorite,
                                    "Favorites",
                                    tint = colors.accent,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                            Text(
                                text = "No favorites",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(top = 34.dp)
                            )
                            Text(
                                text = "Tap the heart on any song to keep it here.",
                                fontSize = 15.sp,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            } else {
                items(favoriteTracks.size) { index ->
                    val item = favoriteTracks[index]
                    TrackRowFull(
                        item = item,
                        plays = stats.plays[item.track.path] ?: 0,
                        isCurrent = false,
                        onClick = { TrackRepository.play(context, tracks.indexOf(item)) }
                    )
                }
            }
        }
    }
}
