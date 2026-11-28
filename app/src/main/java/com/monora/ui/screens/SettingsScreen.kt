package com.monora.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monora.BuildConfig
import com.monora.library.LocalData
import com.monora.library.TrackRepository
import com.monora.playback.MonoraActions
import com.monora.ui.components.collectAsStateSafe
import com.monora.ui.theme.MonoraTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun SettingsScreen() {
    val colors = MonoraTheme.colors
    val context = LocalContext.current
    val themeMode by LocalData.themeMode.collectAsStateSafe()
    val tracks by TrackRepository.tracks.collectAsStateSafe()
    var updateDialog by remember { mutableStateOf<String?>(null) }

    val storageBytes by produceState(0L) {
        value = withContext(Dispatchers.IO) {
            val artwork = File(context.filesDir, "artwork")
            (artwork.walkBottomUp() + context.cacheDir.walkBottomUp())
                .filter { it.isFile }
                .sumOf { it.length() }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 20.dp, start = 20.dp, end = 20.dp, bottom = 180.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(bottom = 26.dp)
                ) {
                    Text(
                        text = "Settings",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            }

            item {
                SettingsCard(
                    icon = Icons.Filled.Tune,
                    title = "PLAYBACK",
                    subtitle = "5-band EQ · Gapless engine · Native DSP"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Equalizer",
                            fontSize = 14.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Open EQ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.accent,
                            modifier = Modifier.clickable { MonoraActions.navigate("equalizer") }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Speaker test (1 second tone)",
                            fontSize = 14.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "PLAY TONE",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.accent,
                            modifier = Modifier.clickable {
                                com.monora.audio.MonoraEngine.playTestTone()
                                updateDialog = "A test tone is playing for one second.\n\nHeard it? Audio output works.\nSilent? This device has an audio output problem."
                            }
                        )
                    }
                }
            }

            item {
                SettingsCard(
                    icon = Icons.Filled.Cloud,
                    title = "ONLINE CATALOGS",
                    subtitle = "YouTube · Audius · Jamendo catalogs",
                    onClick = { MonoraActions.navigate("explore") }
                ) {
                    val savedKey by LocalData.jamendoKey.collectAsStateSafe()
                    var keyInput by remember(savedKey) { mutableStateOf(savedKey) }
                    Text(
                        text = "Jamendo API key (free at developer.jamendo.com)",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.background)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            androidx.compose.foundation.text.BasicTextField(
                                value = keyInput,
                                onValueChange = { keyInput = it },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "SAVE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.accent,
                            modifier = Modifier.clickable { LocalData.setJamendoKey(keyInput.trim()) }
                        )
                    }
                }
            }

            item {
                SettingsCard(
                    icon = Icons.Filled.Folder,
                    title = "APPEARANCE",
                    subtitle = "Theme: ${themeMode.replaceFirstChar { it.uppercase() }}"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("system", "light", "dark").forEach { mode ->
                            val selected = themeMode == mode
                            Text(
                                text = mode.replaceFirstChar { it.uppercase() },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (selected) colors.onAccent else colors.textPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) colors.accent else colors.surfaceRaised)
                                    .clickable { LocalData.setThemeMode(mode) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            item {
                SettingsCard(
                    icon = Icons.Filled.Folder,
                    title = "LIBRARY",
                    subtitle = "${tracks.size} songs · Folder browser",
                    onClick = { MonoraActions.navigate("folders") }
                )
            }

            item {
                SettingsCard(
                    icon = Icons.Filled.Storage,
                    title = "STORAGE & CACHE",
                    subtitle = String.format("%.1f MB occupied", storageBytes / 1024f / 1024f)
                )
            }

            item {
                Text(
                    text = "ABOUT",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 26.dp, bottom = 12.dp, start = 8.dp)
                )
            }

            item {
                SettingsCard(
                    icon = Icons.Filled.Download,
                    title = "CHECK FOR UPDATES",
                    subtitle = "Version ${BuildConfig.VERSION_NAME}",
                    onClick = {
                        updateDialog =
                            "You are on version ${BuildConfig.VERSION_NAME}. New builds appear on monoramusic.vercel.app."
                    }
                )
            }

            item {
                Text(
                    text = "Monora · Local first. Nothing else.",
                    fontSize = 12.sp,
                    color = colors.textDisabled,
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        updateDialog?.let { message ->
            AlertDialog(
                onDismissRequest = { updateDialog = null },
                title = { Text("Updates", fontWeight = FontWeight.Bold) },
                text = { Text(message) },
                confirmButton = {
                    TextButton(onClick = { updateDialog = null }) { Text("OK") }
                },
                containerColor = colors.surface
            )
        }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    content: (@Composable () -> Unit)? = null
) {
    val colors = MonoraTheme.colors
    var cardExpanded by rememberSaveable(title) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface)
            .clickable {
                if (content != null) cardExpanded = !cardExpanded
                onClick?.invoke()
            }
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceRaised),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (content != null) {
                Icon(
                    Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (cardExpanded) "Collapse" else "Expand",
                    tint = colors.textSecondary
                )
            }
        }
        AnimatedVisibility(visible = content != null && cardExpanded) {
            Box(modifier = Modifier.padding(top = 12.dp, start = 58.dp, bottom = 4.dp)) {
                content?.invoke()
            }
        }
    }
}
