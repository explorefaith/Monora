package com.monora.lyrics

import android.util.Log
import com.monora.audio.NativeTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

data class SyncedLyrics(
    val lines: List<ParsedLrcLine>,
    val source: String
)

object LrclibClient {

    private const val BASE_URL = "https://lrclib.net/api"
    private val json = Json { ignoreUnknownKeys = true }
    private val cache = mutableMapOf<String, SyncedLyrics?>()

    suspend fun fetch(track: NativeTrack): SyncedLyrics? = withContext(Dispatchers.IO) {
        val cacheKey = "${track.title}|${track.artist}|${track.durationMs}"
        cache[cacheKey]?.let { return@withContext it }

        val content = runCatching { fetchByPair(track.title, track.artist, track.durationMs) }
            .getOrNull()
            ?: runCatching { fetchBySearch(track.title, track.artist, track.durationMs) }
            .getOrNull()

        if (content.isNullOrBlank()) {
            cache[cacheKey] = null
            return@withContext null
        }

        val lines = LrcBridge.parse(content)
        val result = if (lines.isEmpty()) null else SyncedLyrics(lines.toList(), "LRCLIB")
        cache[cacheKey] = result
        result
    }

    private fun fetchByPair(title: String, artist: String, durationMs: Long): String? {
        val query = "/get?artist_name=${encoded(artist)}&track_name=${encoded(title)}&duration=${durationMs / 1000}"
        val response = httpGet(query) ?: return null
        return response.jsonObject["syncedLyrics"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
    }

    private fun fetchBySearch(title: String, artist: String, durationMs: Long): String? {
        val query = "/search?track_name=${encoded(title)}&artist_name=${encoded(artist)}"
        val response = httpGet(query) ?: return null
        val records = response.jsonArray
        if (records.isEmpty()) return null
        val target = durationMs / 1000
        val best = records
            .map { it.jsonObject }
            .mapNotNull { entry ->
                val synced = entry["syncedLyrics"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null
                val recordDuration = entry["duration"]?.jsonPrimitive?.content?.toLongOrNull() ?: target
                Triple(synced, recordDuration, kotlin.math.abs(recordDuration - target))
            }
            .minByOrNull { it.third } ?: return null
        return best.first
    }

    private fun httpGet(path: String): kotlinx.serialization.json.JsonElement? {
        val connection = URL(BASE_URL + path).openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.setRequestProperty("User-Agent", "Monora/1.0.0 (https://github.com/monora)")
            connection.setRequestProperty("Lrclib-Client", "Monora v1.0.0")
            if (connection.responseCode != 200) return null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            runCatching { json.parseToJsonElement(body) }.getOrNull()
        } catch (error: Exception) {
            Log.w("MonoraLrc", "lrclib request failed", error)
            null
        } finally {
            connection.disconnect()
        }
    }

    private fun encoded(value: String): String = URLEncoder.encode(value, "UTF-8")
}
