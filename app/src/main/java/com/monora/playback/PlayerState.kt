package com.monora.playback

import com.monora.audio.EngineListener
import com.monora.audio.MonoraEngine
import com.monora.audio.NativeTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlayerSnapshot(
    val tracks: List<NativeTrack> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0,
    val error: String? = null
) {
    val currentTrack: NativeTrack?
        get() = tracks.getOrNull(currentIndex)
    val queueSize: Int
        get() = tracks.size
}

object PlayerState : EngineListener {
    private val snapshot = MutableStateFlow(PlayerSnapshot())
    val state: StateFlow<PlayerSnapshot> = snapshot.asStateFlow()

    private var initialized = false

    fun initialize() {
        if (initialized) return
        initialized = true
        MonoraEngine.setListener(this)
    }

    private val prepareScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)

    fun setQueue(tracks: List<NativeTrack>, startIndex: Int) {
        snapshot.value = snapshot.value.copy(tracks = tracks, currentIndex = startIndex)
        prepareScope.launch {
            MonoraEngine.prepare(tracks, startIndex)
            MonoraEngine.play()
            snapshot.value = snapshot.value.copy(isPlaying = true)
        }
    }

    fun togglePlay() {
        if (MonoraEngine.isPlaying()) {
            MonoraEngine.pause()
            snapshot.value = snapshot.value.copy(isPlaying = false)
        } else {
            MonoraEngine.play()
            snapshot.value = snapshot.value.copy(isPlaying = true)
        }
    }

    fun setShuffle(enabled: Boolean) {
        MonoraEngine.setShuffle(enabled)
        snapshot.value = snapshot.value.copy(shuffleEnabled = enabled)
    }

    fun setRepeatMode(mode: Int) {
        MonoraEngine.setRepeatMode(mode)
        snapshot.value = snapshot.value.copy(repeatMode = mode)
    }

    fun setError(message: String?) {
        snapshot.value = snapshot.value.copy(error = message)
    }

    fun clearQueue() {
        MonoraEngine.stop()
        snapshot.value = PlayerSnapshot()
    }

    override fun onTrackStarted(index: Int) {
        snapshot.value = snapshot.value.copy(currentIndex = index, isPlaying = true)
        MonoraEngine.setVolume(volumeLevel)
        snapshot.value.currentTrack?.let { com.monora.library.LocalData.recordPlay(it.path) }
    }

    override fun onQueueEnded() {
        snapshot.value = snapshot.value.copy(currentIndex = -1, isPlaying = false)
    }

    override fun onError(message: String) {
        snapshot.value = snapshot.value.copy(error = message)
    }

    var volumeLevel: Float = 1.0f
        set(value) {
            field = value
            MonoraEngine.setVolume(value)
        }
}
