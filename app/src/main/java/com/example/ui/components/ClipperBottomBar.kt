package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricCyanSecondary
import com.example.ui.theme.NeonPurplePrimary
import com.example.ui.theme.SaASSurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Studio")
    object Editor : Screen("editor", "Canvas")
    object Library : Screen("library", "Clips")
    object AiHooks : Screen("ai_hooks", "Viral AI")
    object SaaSProfile : Screen("profile", "SaaS Pro")
}

@Composable
fun ClipperBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = SaASSurfaceDark,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple(Screen.Home, Icons.Filled.AutoFixHigh, Icons.Outlined.AutoFixHigh),
            Triple(Screen.Editor, Icons.Filled.ContentCut, Icons.Outlined.ContentCut),
            Triple(Screen.Library, Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
            Triple(Screen.AiHooks, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
            Triple(Screen.SaaSProfile, Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
        )

        items.forEach { (screen, activeIcon, inactiveIcon) ->
            val isSelected = currentRoute == screen.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(screen.route) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) activeIcon else inactiveIcon,
                        contentDescription = screen.title
                    )
                },
                label = {
                    Text(
                        text = screen.title,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TextWhite,
                    selectedTextColor = ElectricCyanSecondary,
                    indicatorColor = NeonPurplePrimary,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                )
            )
        }
    }
}
