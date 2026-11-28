package com.monora.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.monora.library.LocalData
import com.monora.library.TrackRepository

@Composable
fun TrackCover(
    path: String,
    albumId: Long,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
    thumbnail: String? = null
) {
    val artworkMap by LocalData.artworkMap.collectAsStateSafe()
    val data = thumbnail?.takeIf { it.isNotBlank() }
        ?: LocalData.artworkFor(path)
        ?: artworkMap.entries.firstOrNull { path.endsWith(it.key) }?.value
        ?: TrackRepository.coverModel(path, albumId)
    val request = ImageRequest.Builder(LocalContext.current)
        .data(data)
        .crossfade(180)
        .build()

    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color(0xFFE9E9E6))
    )
}
