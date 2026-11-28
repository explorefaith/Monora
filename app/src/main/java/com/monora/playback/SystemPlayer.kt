package com.monora.playback

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.monora.audio.NativeTrack

object SystemPlayer {

    private var player: ExoPlayer? = null

    fun ensure(context: Context): ExoPlayer {
        if (player == null) {
            player = ExoPlayer.Builder(context.applicationContext).build()
        }
        return player!!
    }

    fun playQueue(context: Context, tracks: List<NativeTrack>, startIndex: Int) {
        val exo = ensure(context)
        exo.clearMediaItems()
        tracks.forEach { track ->
            exo.addMediaItem(
                MediaItem.Builder()
                    .setUri(track.path)
                    .setMediaId(track.title)
                    .build()
            )
        }
        exo.prepare()
        exo.seekTo(startIndex.coerceIn(0, (tracks.size - 1).coerceAtLeast(0)), 0L)
        exo.playWhenReady = true
    }

    fun playMediaItem(context: Context, uri: String, positionMs: Long) {
        val exo = ensure(context)
        exo.setMediaItem(MediaItem.Builder().setUri(uri).build())
        exo.prepare()
        exo.seekTo(positionMs)
        exo.playWhenReady = true
    }

    fun positionMs(): Long = player?.currentPosition?.coerceAtLeast(0L) ?: 0L

    fun durationMs(): Long = player?.duration?.takeIf { it > 0 } ?: 0L

    fun isPlaying(): Boolean = player?.isPlaying ?: false

    fun playPause() {
        val exo = player ?: return
        if (exo.isPlaying) exo.pause() else exo.play()
    }

    fun pause() {
        player?.pause()
    }

    fun play() {
        player?.play()
    }

    fun seekToMediaItem(index: Int) {
        player?.seekTo(index, 0L)
        player?.play()
    }

    fun seek(positionMs: Long) {
        player?.seekTo(positionMs)
    }
}
