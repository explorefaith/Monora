package com.monora

import android.app.Application
import com.monora.library.ArtworkStore
import com.monora.library.CoverFallback
import com.monora.library.LocalData
import com.monora.AppContextHolder
import com.monora.playback.PlayerState

class MonoraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ArtworkStore.initialize(this)
        CoverFallback.initialize(this)
        LocalData.initialize(this)
        AppContextHolder.initialize(this)
        PlayerState.initialize()
    }
}
