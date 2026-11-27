package com.monora.library

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import com.monora.audio.TagBridge
import java.io.File
import java.security.MessageDigest

object ArtworkStore {

    private val extractionMutex = Any()
    private lateinit var cacheDirectory: File

    fun initialize(context: Context) {
        cacheDirectory = File(context.filesDir, "artwork").apply { mkdirs() }
    }

    fun albumArt(track: IndexedTrack): Uri = MediaStoreIndexer.albumArtUri(track.albumId)

    fun embeddedArtFile(track: IndexedTrack): File? {
        val cached = cacheFile(track.track.path)
        if (cached.exists() && cached.length() > 0) return cached
        synchronized(extractionMutex) {
            if (cached.exists() && cached.length() > 0) return cached
            val bytes = runCatching { TagBridge.extractArtwork(track.track.path) }.getOrNull()
                ?: return null
            if (bytes.isEmpty()) return null
            runCatching { cached.writeBytes(bytes) }.onFailure { return null }
            return cached
        }
    }

    fun decodeScaled(path: String, targetSize: Int): android.graphics.Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, options)
        var sample = 1
        while (options.outWidth / sample > targetSize * 2 || options.outHeight / sample > targetSize * 2) {
            sample *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(path, decodeOptions)
    }

    private fun cacheFile(trackPath: String): File {
        val digest = MessageDigest.getInstance("MD5").digest(trackPath.toByteArray())
        val name = digest.joinToString("") { "%02x".format(it) }
        return File(cacheDirectory, "$name.img")
    }
}
