package com.monora.update

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdate(
    val latestVersion: String,
    val versionCode: Int,
    val downloadUrl: String,
    val changelog: List<String>
)

object UpdateChecker {

    private const val UPDATE_URL = "https://raw.githubusercontent.com/your-account/monora-release/main/update.json"
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun check(currentVersionCode: Int): AppUpdate? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = URL(UPDATE_URL).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                if (connection.responseCode != 200) return@runCatching null
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val update = json.parseToJsonElement(body).jsonObject
                val remoteCode = update["versionCode"]?.jsonPrimitive?.content?.toIntOrNull() ?: return@runCatching null
                if (remoteCode <= currentVersionCode) return@runCatching null
                AppUpdate(
                    latestVersion = update["latestVersion"]?.jsonPrimitive?.content ?: "unknown",
                    versionCode = remoteCode,
                    downloadUrl = update["downloadUrl"]?.jsonPrimitive?.content ?: "",
                    changelog = update["changelog"]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()
                )
            } finally {
                connection.disconnect()
            }
        }.onFailure { Log.w("MonoraUpdate", "update check failed", it) }.getOrNull()
    }
}
