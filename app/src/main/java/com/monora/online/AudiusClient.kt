package com.monora.online

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object AudiusClient {

    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val fallbackHosts = listOf(
        "https://discoveryprovider.audius.co",
        "https://discovery-us-1.audius.co"
    )

    private var cachedHost: String? = null

    private suspend fun host(): String = withContext(Dispatchers.IO) {
        cachedHost?.let { return@withContext it }
        val fetched = runCatching {
            client.newCall(Request.Builder().url("https://api.audius.co").build())
                .execute().use { response ->
                    response.body?.string() ?: "[]"
                }
        }.map { body ->
            runCatching {
                Json.parseToJsonElement(body).jsonArray.map { it.jsonPrimitive.content }
            }.getOrDefault(emptyList())
        }.getOrDefault(emptyList())
        val chosen = fetched.firstOrNull() ?: fallbackHosts.first()
        cachedHost = chosen
        chosen
    }

    private suspend fun get(path: String): String? = withContext(Dispatchers.IO) {
        val hosts = listOfNotNull(cachedHost) + fallbackHosts
        for (candidate in hosts.distinct()) {
            runCatching {
                client.newCall(Request.Builder().url(candidate + path).build()).execute().use { response ->
                    if (response.isSuccessful) return@withContext response.body?.string()
                }
            }
        }
        null
    }

    suspend fun trending(genre: String? = null, underground: Boolean = false): List<OnlineTrack> =
        withContext(Dispatchers.IO) {
            val path = if (underground) "/v1/tracks/trending/underground" else "/v1/tracks/trending"
            val suffix = buildString {
                append("?app_name=Monora&time=week&limit=25")
                genre?.let { append("&genre=${Uri.encode(it)}") }
            }
            parseTracks(get(path + suffix), "audius")
        }

    suspend fun searchAudius(query: String): List<OnlineTrack> = withContext(Dispatchers.IO) {
        parseTracks(
            get("/v1/tracks/search?app_name=Monora&query=${Uri.encode(query)}"),
            "audius"
        )
    }

    suspend fun resolveRedirect(playUrl: String): String = withContext(Dispatchers.IO) {
        runCatching {
            client.newCall(Request.Builder().url(playUrl).build()).execute().use { response ->
                response.request.url.toString()
            }
        }.getOrDefault(playUrl)
    }

    private fun parseTracks(body: String?, source: String): List<OnlineTrack> {
        if (body.isNullOrBlank()) return emptyList()
        return runCatching {
            val data = Json.parseToJsonElement(body).jsonObject["data"]?.jsonArray
                ?: return emptyList()
            data.mapNotNull { element ->
                val track = element.jsonObject
                val id = track["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val title = track["title"]?.jsonPrimitive?.content ?: "Unknown"
                val artist = track["user"]?.jsonObject?.get("name")?.jsonPrimitive?.content ?: "Unknown"
                val duration = (track["duration"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0L) * 1000
                val artwork = track["artwork"]?.jsonObject
                val cover = artwork?.get("480x480")?.jsonObject?.get("url")?.jsonPrimitive?.content
                    ?: artwork?.get("150x150")?.jsonObject?.get("url")?.jsonPrimitive?.content
                    ?: artwork?.get("1000x1000")?.jsonObject?.get("url")?.jsonPrimitive?.content
                    ?: ""
                val host = cachedHost ?: "https://discoveryprovider.audius.co"
                OnlineTrack(
                    source = source,
                    id = id,
                    title = title,
                    uploader = artist,
                    durationMs = duration,
                    coverUrl = cover,
                    playbackUrl = "$host/v1/tracks/$id/stream?app_name=Monora",
                    needsResolve = true,
                    downloadUrl = "$host/v1/tracks/$id/stream?app_name=Monora"
                )
            }
        }.getOrDefault(emptyList())
    }
}
