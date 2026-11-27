package com.monora.lyrics

data class ParsedLrcLine(
    val timeMs: Long,
    val text: String
)

object LrcBridge {
    init {
        System.loadLibrary("monora")
    }

    fun parse(content: String): Array<ParsedLrcLine> = nativeParseLrc(content)

    private external fun nativeParseLrc(content: String): Array<ParsedLrcLine>
}
