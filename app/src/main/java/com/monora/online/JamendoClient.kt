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

object JamendoClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    fun isConfigured(key: String): Boolean = key.isNotBlank()

    suspend fun tracks(
        key: String,
        order: String,
        query: String? = null
    ): List<OnlineTrack> = withContext(Dispatchers.IO) {
        if (key.isBlank()) return@withContext emptyList()
        val searchPart = query?.let { "&search=${Uri.encode(it)}" } ?: ""
        val url = "https://api.jamendo.com/v3.0/tracks/?client_id=${Uri.encode(key)}" +
            "&format=json&limit=25&audioformat=mp32&imagesize=400&order=$order$searchPart"
        val body = runCatching {
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                response.body?.string()
            }
        }.getOrNull() ?: return@withContext emptyList()
        parseTracks(body)
    }

    suspend fun latest(key: String): List<OnlineTrack> = tracks(key, "releasedate_desc")

    suspend fun popular(key: String): List<OnlineTrack> = tracks(key, "popularity_week")

    suspend fun search(key: String, query: String): List<OnlineTrack> = tracks(key, "releasedate_desc", query)

    private fun parseTracks(body: String): List<OnlineTrack> = runCatching {
        val root = Json.parseToJsonElement(body).jsonObject
        if (root["headers"]?.jsonObject?.get("status")?.jsonPrimitive?.content != "success") {
            return emptyList()
        }
        val results = root["results"]?.jsonArray ?: return emptyList()
        results.mapNotNull { element ->
            val track = element.jsonObject
            val id = track["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val audio = track["audio"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val download = track["audiodownload"]?.jsonPrimitive?.content
            val downloadAllowed = track["audiodownload_allowed"]?.jsonPrimitive?.content == "true"
            OnlineTrack(
                source = "jamendo",
                id = id,
                title = track["name"]?.jsonPrimitive?.content ?: "Unknown",
                uploader = track["artist_name"]?.jsonPrimitive?.content ?: "Unknown",
                durationMs = (track["duration"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0L) * 1000,
                coverUrl = track["image"]?.jsonPrimitive?.content ?: "",
                playbackUrl = audio,
                needsResolve = false,
                downloadUrl = if (downloadAllowed) download else null
            )
        }
    }.getOrDefault(emptyList())
}
