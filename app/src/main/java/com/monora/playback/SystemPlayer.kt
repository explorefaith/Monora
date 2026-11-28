package com.monora.playback

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.monora.audio.NativeTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SystemPlayer {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var player: ExoPlayer? = null

    private val positionState = MutableStateFlow(0L)
    val position: StateFlow<Long> = positionState.asStateFlow()

    private val durationState = MutableStateFlow(0L)
    val duration: StateFlow<Long> = durationState.asStateFlow()

    private val playingState = MutableStateFlow(false)
    val playing: StateFlow<Boolean> = playingState.asStateFlow()

    var onMediaItemChanged: ((Int) -> Unit)? = null

    private var tickerScheduled = false

    private fun ensure(context: Context): ExoPlayer {
        if (player == null) {
            val created = ExoPlayer.Builder(context.applicationContext).build()
            created.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    playingState.value = isPlaying
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    durationState.value = created.duration.takeIf { it > 0 } ?: 0L
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val index = created.currentMediaItemIndex
                    onMediaItemChanged?.invoke(index)
                }
            })
            player = created
        }
        return player!!
    }

    private fun startTicker() {
        if (tickerScheduled) return
        tickerScheduled = true
        mainHandler.post(object : Runnable {
            override fun run() {
                val active = player ?: run {
                    tickerScheduled = false
                    return
                }
                positionState.value = active.currentPosition.coerceAtLeast(0L)
                durationState.value = active.duration.takeIf { it > 0 } ?: durationState.value
                if (active.isPlaying) {
                    mainHandler.postDelayed(this, 250)
                } else {
                    tickerScheduled = false
                }
            }
        })
    }

    fun playQueue(context: Context, tracks: List<NativeTrack>, startIndex: Int) {
        mainHandler.post {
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
            exo.play()
            durationState.value = exo.duration.takeIf { it > 0 } ?: 0L
            startTicker()
        }
    }

    fun playPause() {
        mainHandler.post {
            val exo = player ?: return@post
            if (exo.isPlaying) exo.pause() else exo.play()
        }
    }

    fun pause() {
        mainHandler.post { player?.pause() }
    }

    fun play() {
        mainHandler.post { player?.play() }
    }

    fun seek(positionMs: Long) {
        mainHandler.post { player?.seekTo(positionMs) }
    }

    fun setVolume(volume: Float) {
        mainHandler.post { player?.volume = volume }
    }

    fun seekToMediaItem(index: Int) {
        mainHandler.post {
            player?.seekTo(index, 0L)
            player?.play()
        }
    }

    fun positionMs(): Long = positionState.value

    fun durationMs(): Long = durationState.value

    fun isPlaying(): Boolean = playingState.value
}
