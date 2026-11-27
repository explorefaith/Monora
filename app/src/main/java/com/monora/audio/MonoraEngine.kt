package com.monora.audio

data class NativeTrack(
    val path: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val thumbnail: String = ""
)

interface EngineListener {
    fun onTrackStarted(index: Int)
    fun onQueueEnded()
    fun onError(message: String)
}

object MonoraEngine {
    init {
        System.loadLibrary("monora")
    }

    fun engineVersion(): String = nativeEngineVersion()

    fun prepare(tracks: List<NativeTrack>, startIndex: Int) {
        nativePrepare(
            tracks.map { it.path }.toTypedArray(),
            tracks.map { it.title }.toTypedArray(),
            tracks.map { it.artist }.toTypedArray(),
            tracks.map { it.album }.toTypedArray(),
            tracks.map { it.durationMs }.toLongArray(),
            tracks.map { it.thumbnail }.toTypedArray(),
            startIndex
        )
    }

    fun play() = nativePlay()
    fun pause() = nativePause()
    fun stop() = nativeStop()
    fun seek(positionMs: Long) = nativeSeek(positionMs)
    fun skipNext() = nativeSkipNext()
    fun skipPrevious() = nativeSkipPrevious()
    fun setShuffle(enabled: Boolean) = nativeSetShuffle(enabled)
    fun setRepeatMode(mode: Int) = nativeSetRepeatMode(mode)
    fun setVolume(volume: Float) = nativeSetVolume(volume)
    fun setEqualizerBand(band: Int, gainDb: Float) = nativeSetEqualizerBand(band, gainDb)
    fun setEqualizerEnabled(enabled: Boolean) = nativeSetEqualizerEnabled(enabled)
    fun playTestTone() = nativePlayTestTone()
    fun setListener(listener: EngineListener?) = nativeSetListener(listener)

    fun positionMs(): Long = nativePositionMs()
    fun durationMs(): Long = nativeDurationMs()
    fun isPlaying(): Boolean = nativeIsPlaying()
    fun currentTrackIndex(): Int = nativeCurrentTrackIndex()
    fun queueSize(): Int = nativeQueueSize()

    private external fun nativeEngineVersion(): String
    private external fun nativePositionMs(): Long
    private external fun nativeDurationMs(): Long
    private external fun nativeIsPlaying(): Boolean
    private external fun nativeCurrentTrackIndex(): Int
    private external fun nativeQueueSize(): Int
    private external fun nativePrepare(
        paths: Array<String>,
        titles: Array<String>,
        artists: Array<String>,
        albums: Array<String>,
        durations: LongArray,
        thumbnails: Array<String>,
        startIndex: Int
    )

    private external fun nativePlay(): Boolean
    private external fun nativePause()
    private external fun nativeStop()
    private external fun nativeSeek(positionMs: Long)
    private external fun nativeSkipNext()
    private external fun nativeSkipPrevious()
    private external fun nativeSetShuffle(enabled: Boolean)
    private external fun nativeSetRepeatMode(mode: Int)
    private external fun nativeSetVolume(volume: Float)
    private external fun nativeSetEqualizerBand(band: Int, gainDb: Float)
    private external fun nativeSetEqualizerEnabled(enabled: Boolean)
    private external fun nativePlayTestTone()
    private external fun nativeSetListener(listener: EngineListener?)
}
