package com.monora

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.monora.library.ArtworkStore
import com.monora.library.TrackRepository
import com.monora.playback.PlayerState
import com.monora.ui.navigation.MonoraApp
import com.monora.ui.screens.PermissionGate

class MainActivity : ComponentActivity() {

    private var permissionGranted by mutableStateOf(false)

    private val audioPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val audioAccepted = result.entries.any { it.key.startsWith("android.permission.READ") && it.value }
        val notificationsAccepted = result.entries.any { it.key == Manifest.permission.POST_NOTIFICATIONS && it.value }
        if (audioAccepted) {
            PlayerState.initialize()
            TrackRepository.load(this)
            permissionGranted = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ArtworkStore.initialize(this)
        if (hasAudioPermission()) {
            PlayerState.initialize()
            TrackRepository.load(this)
            permissionGranted = true
        }
        setContent {
            if (permissionGranted) {
                MonoraApp()
            } else {
                PermissionGate(onRequest = { requestNeededPermissions() })
            }
        }
    }

    private fun hasAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestNeededPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions += Manifest.permission.READ_MEDIA_AUDIO
            permissions += Manifest.permission.POST_NOTIFICATIONS
        } else {
            permissions += Manifest.permission.READ_EXTERNAL_STORAGE
        }
        audioPermission.launch(permissions.toTypedArray())
    }
}
