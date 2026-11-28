package com.monora.playback

import android.content.Context
import com.monora.AppContextHolder
import com.monora.audio.EngineListener
import com.monora.audio.MonoraEngine
import com.monora.audio.NativeTrack
import com.monora.library.LocalData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class PlayerBackend { Native, System }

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

    private val backendState = MutableStateFlow(PlayerBackend.Native)
    val backend: StateFlow<PlayerBackend> = backendState.asStateFlow()

    private var initialized = false

    private val prepareScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)

    fun initialize() {
        if (initialized) return
        initialized = true
        MonoraEngine.setListener(this)
        prepareScope.launch { stallMonitor() }
    }

    private suspend fun stallMonitor() {
        var lastPosition = -1L
        var stallTicks = 0
        while (true) {
            delay(650)
            val state = snapshot.value
            if (backendState.value == PlayerBackend.System) {
                snapshot.value = snapshot.value.copy(isPlaying = SystemPlayer.isPlaying())
            } else if (state.isPlaying && state.currentTrack != null) {
                val position = MonoraEngine.positionMs()
                if (position == lastPosition) stallTicks += 1 else stallTicks = 0
                lastPosition = position
                if (stallTicks >= 4) {
                    stallTicks = 0
                    switchToSystemPlayer(
                        reason = "Native audio output failed — switched to the system player so music always plays."
                    )
                }
            } else {
                stallTicks = 0
                lastPosition = -1
            }
        }
    }

    private fun switchToSystemPlayer(reason: String) {
        val state = snapshot.value
        backendState.value = PlayerBackend.System
        MonoraEngine.pause()
        SystemPlayer.onMediaItemChanged = { index ->
            snapshot.value = snapshot.value.copy(currentIndex = index, isPlaying = true)
            snapshot.value.currentTrack?.let { LocalData.recordPlay(it.path) }
        }
        SystemPlayer.playQueue(AppContextHolder.appContext, state.tracks, state.currentIndex.coerceAtLeast(0))
        snapshot.value = state.copy(isPlaying = true, error = reason)
    }

    private fun isSystemBackend(): Boolean = backendState.value == PlayerBackend.System

    fun setQueue(tracks: List<NativeTrack>, startIndex: Int) {
        snapshot.value = snapshot.value.copy(tracks = tracks, currentIndex = startIndex)
        prepareScope.launch {
            if (isSystemBackend()) {
                SystemPlayer.playQueue(AppContextHolder.appContext, tracks, startIndex)
            } else {
                MonoraEngine.prepare(tracks, startIndex)
                MonoraEngine.play()
            }
            snapshot.value = snapshot.value.copy(isPlaying = true)
        }
    }

    fun togglePlay() {
        if (isSystemBackend()) {
            SystemPlayer.playPause()
            snapshot.value = snapshot.value.copy(isPlaying = SystemPlayer.isPlaying())
        } else if (MonoraEngine.isPlaying()) {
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
        SystemPlayer.pause()
        snapshot.value = PlayerSnapshot()
    }

    override fun onTrackStarted(index: Int) {
        if (isSystemBackend()) return
        snapshot.value = snapshot.value.copy(currentIndex = index, isPlaying = true)
        MonoraEngine.setVolume(volumeLevel)
        snapshot.value.currentTrack?.let { LocalData.recordPlay(it.path) }
    }

    override fun onQueueEnded() {
        if (isSystemBackend()) return
        snapshot.value = snapshot.value.copy(currentIndex = -1, isPlaying = false)
    }

    override fun onError(message: String) {
        snapshot.value = snapshot.value.copy(error = message)
    }

    var volumeLevel: Float = 1.0f
        set(value) {
            field = value
            MonoraEngine.setVolume(value)
            SystemPlayer.setVolume(value)
        }

    fun positionMs(): Long {
        return if (isSystemBackend()) SystemPlayer.positionMs() else MonoraEngine.positionMs()
    }

    fun durationMs(): Long {
        if (isSystemBackend()) {
            return snapshot.value.currentTrack?.durationMs ?: SystemPlayer.durationMs()
        }
        return MonoraEngine.durationMs()
    }

    fun skipNext() {
        if (isSystemBackend()) {
            val state = snapshot.value
            val next = state.currentIndex + 1
            if (next < state.tracks.size) {
                snapshot.value = state.copy(currentIndex = next, isPlaying = true)
                SystemPlayer.playQueue(AppContextHolder.appContext, state.tracks, next)
                state.tracks.getOrNull(next)?.let { LocalData.recordPlay(it.path) }
            } else {
                snapshot.value = state.copy(isPlaying = false)
                SystemPlayer.pause()
            }
        } else {
            MonoraEngine.skipNext()
            snapshot.value = snapshot.value.copy(currentIndex = MonoraEngine.currentTrackIndex(), isPlaying = true)
            snapshot.value.currentTrack?.let { LocalData.recordPlay(it.path) }
        }
    }

    fun skipPrevious() {
        if (isSystemBackend()) {
            val state = snapshot.value
            val previous = state.currentIndex - 1
            if (previous >= 0) {
                snapshot.value = state.copy(currentIndex = previous, isPlaying = true)
                SystemPlayer.playQueue(AppContextHolder.appContext, state.tracks, previous)
                state.tracks.getOrNull(previous)?.let { LocalData.recordPlay(it.path) }
            } else {
                SystemPlayer.seek(0)
            }
        } else {
            MonoraEngine.skipPrevious()
            snapshot.value = snapshot.value.copy(currentIndex = MonoraEngine.currentTrackIndex(), isPlaying = true)
            snapshot.value.currentTrack?.let { LocalData.recordPlay(it.path) }
        }
    }

    fun seek(positionMs: Long) {
        if (isSystemBackend()) SystemPlayer.seek(positionMs) else MonoraEngine.seek(positionMs)
    }
}
