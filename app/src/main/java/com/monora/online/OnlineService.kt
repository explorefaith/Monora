package com.monora.online

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.schabi.newpipe.extractor.MediaFormat
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.search.SearchInfo
import org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import java.util.concurrent.TimeUnit

data class OnlineTrack(
    val source: String,
    val id: String,
    val title: String,
    val uploader: String,
    val durationMs: Long,
    val coverUrl: String,
    val playbackUrl: String,
    val needsResolve: Boolean,
    val downloadUrl: String?
)

object OnlineService {

    private val searchCache = mutableMapOf<String, List<OnlineTrack>>()

    val youtubeCategories = listOf(
        "Quick Picks" to "top music this week",
        "Energy" to "high energy songs",
        "Relax" to "relaxing calm songs",
        "Workout" to "workout music",
        "Focus" to "deep focus instrumental music"
    )

    fun queryFor(chip: String): String =
        youtubeCategories.firstOrNull { it.first == chip }?.second ?: chip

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
            val info = SearchInfo.getInfo(service, handler)
            info.relatedItems
                .filterIsInstance<StreamInfoItem>()
                .filter { it.duration >= 30 }
                .take(20)
                .map { item ->
                    OnlineTrack(
                        source = "youtube",
                        id = item.url,
                        title = item.name ?: "Unknown",
                        uploader = item.uploaderName ?: "YouTube",
                        durationMs = item.duration * 1000L,
                        coverUrl = item.thumbnails.lastOrNull()?.url ?: "",
                        playbackUrl = item.url,
                        needsResolve = true,
                        downloadUrl = null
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
