package com.monora.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monora.library.IndexedTrack
import com.monora.library.LocalData
import com.monora.playback.PlayerState
import com.monora.ui.theme.MonoraTheme

@Composable
fun TrackRowFull(
    item: IndexedTrack,
    plays: Int,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val colors = MonoraTheme.colors
    val favorites by LocalData.favorites.collectAsStateSafe()
    val isFavorite = item.track.path in favorites

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrackCover(
            path = item.track.path,
            albumId = item.albumId,
            modifier = Modifier.size(46.dp),
            cornerRadius = 10.dp
        )
        Spacer(modifier = Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.track.title,
                fontSize = 14.5.sp,
                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isCurrent) colors.accent else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.track.artist,
                    fontSize = 11.5.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = true)
                )
                if (plays > 0) {
                    Text(
                        text = "$plays plays",
                        fontSize = 11.sp,
                        color = colors.textDisabled,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = "Favorite",
            tint = if (isFavorite) colors.accent else colors.textDisabled,
            modifier = Modifier
                .size(19.dp)
                .clickable { LocalData.toggleFavorite(item.track.path) }
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatDuration(item.track.durationMs),
                fontSize = 12.sp,
                color = colors.textSecondary
            )
            if (item.bitrateKbps > 0) {
                Text(
                    text = "${item.bitrateKbps} kbps",
                    fontSize = 10.sp,
                    color = colors.textDisabled
                )
            }
        }
    }
}

fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
