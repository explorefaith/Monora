package com.monora.online

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory
import org.schabi.newpipe.extractor.MediaFormat

data class OnlineTrack(
    val url: String,
    val title: String,
    val uploader: String,
    val durationMs: Long,
    val thumbnailUrl: String
)

object OnlineService {

    private val searchCache = mutableMapOf<String, List<OnlineTrack>>()

    val moodChips = listOf(
        "Quick Picks" to "top music this week",
        "Energy" to "high energy songs",
        "Relax" to "relaxing calm songs",
        "Workout" to "workout music",
        "Focus" to "deep focus instrumental music"
    )

    fun queryFor(chip: String): String =
        moodChips.firstOrNull { it.first == chip }?.second ?: chip

    suspend fun search(query: String): List<OnlineTrack> = withContext(Dispatchers.IO) {
        ExtractorInit.init()
        searchCache[query]?.let { return@withContext it }
        val result = runCatching {
            val service = ServiceList.YouTube
            val handler = service.searchQHFactory.fromQuery(
                query,
                listOf(YoutubeSearchQueryHandlerFactory.MUSIC_SONGS),
                ""
            )
            val info = org.schabi.newpipe.extractor.search.SearchInfo.getInfo(service, handler)
            info.relatedItems
                .filterIsInstance<StreamInfoItem>()
                .filter { it.duration >= 30 }
                .take(20)
                .map { item ->
                    OnlineTrack(
                        url = item.url,
                        title = item.name ?: "Unknown",
                        uploader = item.uploaderName ?: "YouTube",
                        durationMs = item.duration * 1000L,
                        thumbnailUrl = item.thumbnails.lastOrNull()?.url ?: ""
                    )
                }
        }.getOrElse { emptyList() }
        if (result.isNotEmpty()) searchCache[query] = result
        result
    }

    suspend fun resolveAudioStreamUrl(watchUrl: String): String? = withContext(Dispatchers.IO) {
        ExtractorInit.init()
        runCatching {
            val info = StreamInfo.getInfo(ServiceList.YouTube, watchUrl)
            val streams = info.audioStreams
            val m4a = streams.filter { it.format == MediaFormat.M4A }
            val chosen = m4a.maxByOrNull { it.averageBitrate }
                ?: streams.maxByOrNull { it.averageBitrate }
            chosen?.content
        }.getOrNull()
    }
}
