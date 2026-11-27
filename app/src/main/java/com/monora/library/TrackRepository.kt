package com.monora.library

import android.content.Context
import com.monora.audio.NativeTrack
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object TrackRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val tracksFlow = MutableStateFlow<List<IndexedTrack>>(emptyList())
    val tracks: StateFlow<List<IndexedTrack>> = tracksFlow.asStateFlow()

    private val loadingFlow = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = loadingFlow.asStateFlow()

    private val albumIds = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val albumsMissingArt = java.util.concurrent.ConcurrentHashMap.newKeySet<Long>()

    fun load(context: Context) {
        if (loadingFlow.value) return
        loadingFlow.value = true
        val appContext = context.applicationContext
        scope.launch {
            val indexed = MediaStoreIndexer.loadTracks(appContext)
            albumIds.clear()
            indexed.forEach { albumIds[it.track.path] = it.albumId }
            val missing = MediaStoreIndexer.albumsMissingArt(appContext, albumIds.values.toSet())
            albumsMissingArt.clear()
            albumsMissingArt.addAll(missing)
            tracksFlow.value = indexed
            loadingFlow.value = false
        }
    }

    fun albumIdFor(path: String): Long = albumIds[path] ?: -1

    fun coverModel(path: String, albumId: Long): Any {
        val fallback = CoverFallback.uriFor(path)
        return when {
            albumId in albumsMissingArt && fallback != null -> fallback
            else -> MediaStoreIndexer.albumArtUri(albumId)
        }
    }

    fun play(context: Context, startIndex: Int) {
        val queue = tracksFlow.value.map { it.track }
        if (queue.isEmpty()) return
        PlayerState.initialize()
        PlayerState.setQueue(queue, startIndex)
        MonoraActions.startService(context)
    }
}
