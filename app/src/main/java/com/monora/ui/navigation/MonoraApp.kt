package com.monora.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.monora.ui.screens.EqualizerScreen
import com.monora.ui.screens.FoldersScreen
import com.monora.ui.screens.LibraryScreen
import com.monora.ui.screens.NowPlayingOverlay
import com.monora.ui.screens.SettingsScreen
import com.monora.ui.theme.MonoraTheme

@Composable
fun MonoraApp() {
    val navController = rememberNavController()
    var currentTab by rememberSaveable { mutableStateOf("library") }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    val colors = MonoraTheme.colors

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        NavHost(
            navController = navController,
            startDestination = currentTab,
            modifier = Modifier.fillMaxSize()
        ) {
            composable("library") {
                LibraryScreen(onOpenNowPlaying = { showNowPlaying = true })
            }
            composable("folders") {
                FoldersScreen(onOpenNowPlaying = { showNowPlaying = true })
            }
            composable("equalizer") {
                EqualizerScreen()
            }
            composable("settings") {
                SettingsScreen()
            }
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = !showNowPlaying,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            NavigationBar(containerColor = colors.surface, tonalElevation = 0.dp) {
                val items = listOf(
                    Triple("library", Icons.Filled.MusicNote, "TRACKS"),
                    Triple("folders", Icons.Filled.Folder, "FOLDERS"),
                    Triple("equalizer", Icons.Filled.GraphicEq, "EQ"),
                    Triple("settings", Icons.Filled.Settings, "SETUP")
                )
                items.forEach { (route, icon, label) ->
                    NavigationBarItem(
                        selected = currentTab == route,
                        onClick = {
                            currentTab = route
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, contentDescription = label, tint = colors.textSecondary) },
                        label = {
                            Text(text = label, style = MonoraTheme.typography.labelSmall, color = colors.textSecondary)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.accent,
                            selectedTextColor = colors.textPrimary,
                            indicatorColor = colors.surfaceRaised
                        )
                    )
                }
            }
        }
    }

    if (showNowPlaying) {
        NowPlayingOverlay(onDismiss = { showNowPlaying = false })
    }
}
