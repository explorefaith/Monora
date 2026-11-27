package com.monora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.monora.BuildConfig
import com.monora.R
import com.monora.audio.MonoraEngine
import com.monora.playback.PlayerState
import com.monora.ui.theme.MonoraTheme

@Composable
fun SettingsScreen() {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    var volume by remember { mutableFloatStateOf(PlayerState.volumeLevel) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "SETUP",
            style = MonoraTheme.typography.displaySmall,
            color = colors.textPrimary,
            modifier = Modifier.padding(top = 24.dp)
        )
        Text(
            text = "PLAYBACK AND ENGINE",
            style = MonoraTheme.typography.labelMedium,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "OUTPUT VOLUME",
            style = MonoraTheme.typography.labelLarge,
            color = colors.textPrimary
        )
        Slider(
            value = volume,
            onValueChange = {
                volume = it
                PlayerState.volumeLevel = it
            },
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.surfaceRaised
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "ENGINE INFO",
            style = MonoraTheme.typography.labelLarge,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row {
            Text(
                text = MonoraEngine.engineVersion(),
                style = MonoraTheme.typography.labelMedium,
                color = colors.textPrimary
            )
        }
        Row {
            Text(
                text = "AAUDIO OUTPUT - MEDIACODEC DECODE - TAGLIB METADATA - LRCLIB LYRICS",
                style = MonoraTheme.typography.bodySmall,
                color = colors.textDisabled
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AsyncImage(
                model = R.drawable.ic_launcher_foreground,
                contentDescription = null,
                modifier = Modifier.size(96.dp)
            )
        }
        Text(
            text = "MONORA ${BuildConfig.VERSION_NAME}",
            style = MonoraTheme.typography.labelLarge,
            color = colors.textPrimary,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
        )
        Text(
            text = "LOCAL FIRST. NOTHING ELSE.",
            style = MonoraTheme.typography.labelMedium,
            color = colors.textSecondary,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp, bottom = 96.dp)
        )
    }
}
