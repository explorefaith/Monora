package com.monora.library

import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.monora.AppContextHolder
import com.monora.online.AudiusClient
import com.monora.online.OnlineTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import java.io.File

object MusicDownloader {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun download(track: OnlineTrack, jamendoKey: String): String? = withContext(Dispatchers.IO) {
        val url = when (track.source) {
            "audius" -> AudiusClient.resolveRedirect(track.downloadUrl ?: track.playbackUrl)
            "jamendo" -> track.downloadUrl ?: track.playbackUrl
            else -> return@withContext null
        } ?: return@withContext null

        val context = AppContextHolder.appContext
        val safeTitle = track.title.replace(Regex("[^A-Za-z0-9 \\-_\\(\\)]"), "").trim()
        val fileName = (safeTitle.ifBlank { "monora_track" } + ".mp3")
        val request = Request.Builder().url(url).build()

        val savedFile = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            val input = response.body?.byteStream() ?: return@use null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = android.content.ContentValues().apply {
                    put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Audio.Media.TITLE, track.title)
                    put(MediaStore.Audio.Media.ARTIST, track.uploader)
                    put(MediaStore.Audio.Media.ALBUM, "Monora")
                    put(MediaStore.Audio.Media.IS_MUSIC, 1)
                    if (track.durationMs > 0) {
                        put(MediaStore.Audio.Media.DURATION, track.durationMs)
                    }
                    put(
                        MediaStore.Audio.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_MUSIC + "/Monora"
                    )
                }
                val collection = MediaStore.Audio.Media.getContentUri(
                    MediaStore.VOLUME_EXTERNAL_PRIMARY
                )
                val uri = context.contentResolver.insert(collection, values)
                    ?: return@use null
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    input.copyTo(output)
                } ?: return@use null
                "downloaded"
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_MUSIC),
                    "Monora"
                ).apply { mkdirs() }
                val file = File(dir, fileName)
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(file.absolutePath),
                    arrayOf("audio/mpeg"),
                    null
                )
                "downloaded"
            }
        } ?: return@withContext null

        if (savedFile == "downloaded" && track.coverUrl.isNotBlank()) {
            LocalData.setArtworkFor(fileName, track.coverUrl)
        }
        return@withContext fileName
    }
}
