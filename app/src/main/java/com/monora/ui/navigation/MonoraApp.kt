package com.monora.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.unit.sp
import com.monora.library.LocalData
import com.monora.playback.MonoraActions
import com.monora.playback.PlayerState
import com.monora.ui.components.GlassBottomNav
import com.monora.ui.components.VinylMiniPlayer
import com.monora.ui.screens.EqualizerScreen
import com.monora.ui.screens.ExploreScreen
import com.monora.ui.screens.FavoritesScreen
import com.monora.ui.screens.FoldersScreen
import com.monora.ui.screens.HomeScreen
import com.monora.ui.screens.LibraryScreen
import com.monora.ui.screens.NowPlayingOverlay
import com.monora.ui.screens.SettingsScreen
import com.monora.ui.theme.MonoraTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@Composable
fun MonoraApp() {
    val navController = rememberNavController()
    var currentTab by rememberSaveable { mutableStateOf("home") }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    val colors = MonoraTheme.colors
    val themeMode by LocalData.themeMode.collectAsState()
    val playerState by PlayerState.state.collectAsState()
    val hazeState = remember { HazeState() }

    LaunchedEffect(Unit) {
        MonoraActions.onOpenNowPlaying = { showNowPlaying = true }
        MonoraActions.onNavigate = { route ->
            currentTab = route
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val darkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }

    MonoraTheme(darkTheme = darkTheme) {
        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
            playerState.error?.let { message ->
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                        .background(colors.accent)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message,
                        fontSize = 12.sp,
                        color = Color.White,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "✕",
                        fontSize = 14.sp,
                        color = Color.White,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .clickable { PlayerState.setError(null) }
                    )
                }
            }
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState)
            ) {
                composable("home") { HomeScreen(onNavigate = { MonoraActions.onNavigate?.invoke(it) }) }
                composable("favorites") { FavoritesScreen() }
                composable("library") { LibraryScreen() }
                composable("explore") { ExploreScreen() }
                composable("settings") { SettingsScreen() }
                composable("equalizer") { EqualizerScreen() }
                composable("folders") { FoldersScreen(onOpenNowPlaying = { showNowPlaying = true }) }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (playerState.currentTrack != null) {
                    VinylMiniPlayer(hazeState)
                    Spacer(modifier = Modifier.height(10.dp))
                }
                GlassBottomNav(
                    hazeState = hazeState,
                    currentRoute = currentTab,
                    onNavigate = { route ->
                        currentTab = route
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }

        if (showNowPlaying) {
            NowPlayingOverlay(onDismiss = { showNowPlaying = false })
        }
    }
}
