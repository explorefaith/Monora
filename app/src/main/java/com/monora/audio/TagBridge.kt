package com.monora.audio

object TagBridge {
    init {
        System.loadLibrary("monora")
    }

    fun readTagTexts(path: String): Array<String> = nativeReadTagTexts(path)
    fun readTagStats(path: String): IntArray = nativeReadTagStats(path)
    fun extractArtwork(path: String): ByteArray? = nativeExtractArtwork(path)

    private external fun nativeReadTagTexts(path: String): Array<String>
    private external fun nativeReadTagStats(path: String): IntArray
    private external fun nativeExtractArtwork(path: String): ByteArray?
}
