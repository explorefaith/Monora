package com.monora.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.HazeMaterials

private data class NavDestination(
    val route: String,
    val icon: ImageVector,
    val label: String
)

@Composable
fun GlassBottomNav(
    hazeState: HazeState,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val destinations = listOf(
        NavDestination("home", Icons.Filled.Home, "Home"),
        NavDestination("favorites", Icons.Filled.Favorite, "Favorites"),
        NavDestination("library", Icons.Filled.LibraryMusic, "Library"),
        NavDestination("settings", Icons.Filled.Settings, "Settings")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(34.dp))
            .hazeEffect(hazeState, style = HazeMaterials.thin(containerColor = Color(0xFFFBFAF7)))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        destinations.forEach { destination ->
            val selected = currentRoute == destination.route
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .then(
                        if (selected) Modifier.background(
                            Color.White.copy(alpha = 0.65f),
                            RoundedCornerShape(26.dp)
                        ) else Modifier
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onNavigate(destination.route) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    destination.icon,
                    contentDescription = destination.label,
                    tint = if (selected) Color(0xFF1A1915) else Color(0xFF9C9991),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
