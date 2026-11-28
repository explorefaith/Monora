package com.monora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.monora.audio.MonoraEngine
import com.monora.ui.components.VerticalSlider
import com.monora.ui.theme.MonoraTheme

data class EqualizerPreset(
    val name: String,
    val gains: List<Float>
)

object EqualizerPresets {
    val all = listOf(
        EqualizerPreset("FLAT", listOf(0f, 0f, 0f, 0f, 0f)),
        EqualizerPreset("BASS", listOf(7f, 5f, 1f, 0f, 0f)),
        EqualizerPreset("VOCAL", listOf(-2f, 1f, 5f, 3f, 0f)),
        EqualizerPreset("TREBLE", listOf(0f, 0f, 1f, 4f, 7f)),
        EqualizerPreset("ROCK", listOf(5f, 3f, -1f, 3f, 5f)),
        EqualizerPreset("ELECTRO", listOf(6f, 4f, 1f, 3f, 6f))
    )
}

private val bandLabels = listOf("60", "230", "910", "3.6K", "14K")

@Composable
fun EqualizerScreen() {
    val colors = MonoraTheme.colors
    var enabled by rememberSaveable { mutableStateOf(true) }
    var gains by remember { mutableStateOf(listOf(0f, 0f, 0f, 0f, 0f)) }
    var selectedPreset by rememberSaveable { mutableStateOf("FLAT") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "EQUALIZER",
            style = MonoraTheme.typography.displaySmall,
            color = colors.textPrimary,
            modifier = Modifier.padding(top = 24.dp)
        )
        Text(
            text = "5 BANDS NATIVE DSP",
            style = MonoraTheme.typography.labelMedium,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ACTIVE",
                style = MonoraTheme.typography.labelLarge,
                color = if (enabled) colors.textPrimary else colors.textDisabled
            )
            Switch(
                checked = enabled,
                onCheckedChange = {
                    enabled = it
                    MonoraEngine.setEqualizerEnabled(it)
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = colors.accent,
                    checkedThumbColor = colors.onAccent,
                    uncheckedTrackColor = colors.surfaceRaised,
                    uncheckedThumbColor = colors.textSecondary
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            gains.forEachIndexed { band, gain ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    VerticalSlider(
                        value = gain,
                        onValueChange = { value ->
                            val updated = gains.toMutableList()
                            updated[band] = value
                            gains = updated
                            selectedPreset = "CUSTOM"
                            MonoraEngine.setEqualizerBand(band, value)
                        },
                        valueRange = -12f..12f
                    )
                    Text(
                        text = bandLabels[band],
                        style = MonoraTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = if (gain > 0f) "+%.0f".format(gain) else "%.0f".format(gain),
                        style = MonoraTheme.typography.labelSmall,
                        color = if (gain != 0f) colors.accent else colors.textDisabled
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "PRESETS",
            style = MonoraTheme.typography.labelLarge,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EqualizerPresets.all.take(4).forEach { preset ->
                PresetChip(
                    label = preset.name,
                    selected = selectedPreset == preset.name,
                    onSelect = {
                        gains = preset.gains
                        selectedPreset = preset.name
                        preset.gains.forEachIndexed { band, value -> MonoraEngine.setEqualizerBand(band, value) }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EqualizerPresets.all.drop(4).forEach { preset ->
                PresetChip(
                    label = preset.name,
                    selected = selectedPreset == preset.name,
                    onSelect = {
                        gains = preset.gains
                        selectedPreset = preset.name
                        preset.gains.forEachIndexed { band, value -> MonoraEngine.setEqualizerBand(band, value) }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(190.dp))
    }
}

@Composable
private fun PresetChip(label: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MonoraTheme.colors
    Box(
        modifier = modifier
            .height(38.dp)
            .background(
                if (selected) colors.accent else colors.surface,
                RoundedCornerShape(4.dp)
            )
            .clickable { onSelect() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MonoraTheme.typography.labelSmall,
            color = if (selected) colors.onAccent else colors.textSecondary
        )
    }
}
