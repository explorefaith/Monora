package com.monora.library

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.monora.audio.NativeTrack

data class IndexedTrack(
    val track: NativeTrack,
    val albumId: Long,
    val bitrateKbps: Int = 0
)

object MediaStoreIndexer {

    private const val ALBUM_ART_PREFIX = "content://media/external/audio/albumart"

    fun loadTracks(context: Context): List<IndexedTrack> {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.BITRATE
        )
        val tracks = mutableListOf<IndexedTrack>()
        val sortOrder = MediaStore.Audio.Media.TITLE + " COLLATE NOCASE ASC"

        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            MediaStore.Audio.Media.IS_MUSIC + " != 0 AND " + MediaStore.Audio.Media.DURATION + " > 3000",
            null,
            sortOrder
        )?.use { cursor ->
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val bitrateColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.BITRATE)

            while (cursor.moveToNext()) {
                val path = cursor.getString(pathColumn)
                if (path.isNullOrEmpty()) continue
                val track = NativeTrack(
                    path = path,
                    title = cursor.getString(titleColumn) ?: path.substringAfterLast('/'),
                    artist = cursor.getString(artistColumn)?.ifEmpty { "Unknown Artist" } ?: "Unknown Artist",
                    album = cursor.getString(albumColumn)?.ifEmpty { "Unknown Album" } ?: "Unknown Album",
                    durationMs = cursor.getLong(durationColumn)
                )
                tracks.add(IndexedTrack(track, cursor.getLong(albumIdColumn), cursor.getInt(bitrateColumn) / 1000))
            }
        }
        return tracks
    }

    fun albumArtUri(albumId: Long): Uri {
        return ContentUris.withAppendedId(Uri.parse(ALBUM_ART_PREFIX), albumId)
    }

    fun albumsMissingArt(context: Context, albumIds: Collection<Long>): Set<Long> {
        val missing = mutableSetOf<Long>()
        for (albumId in albumIds) {
            if (albumId <= 0L) {
                missing.add(albumId)
                continue
            }
            val hasArt = runCatching {
                context.contentResolver
                    .openAssetFileDescriptor(albumArtUri(albumId), "r")
                    ?.use { true } ?: false
            }.getOrDefault(false)
            if (!hasArt) missing.add(albumId)
        }
        return missing
    }
}
