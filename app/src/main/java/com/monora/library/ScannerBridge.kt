package com.monora.library

data class ScannedTrack(
    val path: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long
)

object ScannerBridge {
    init {
        System.loadLibrary("monora")
    }

    fun listDirectories(path: String): Array<String> = nativeListDirectories(path)
    fun listTracks(path: String): Array<ScannedTrack> = nativeListTracks(path)

    private external fun nativeListDirectories(path: String): Array<String>
    private external fun nativeListTracks(path: String): Array<ScannedTrack>
}
