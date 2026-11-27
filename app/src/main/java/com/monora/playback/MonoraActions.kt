package com.monora.playback

import android.content.Context
import android.content.Intent
import com.monora.audio.MonoraEngine

object MonoraActions {
    fun skipNext() {
        MonoraEngine.skipNext()
    }

    fun skipPrevious() {
        MonoraEngine.skipPrevious()
    }

    fun startService(context: Context) {
        val intent = Intent(context, PlaybackService::class.java)
        context.startForegroundService(intent)
    }
}
