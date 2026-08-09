package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ClipperBottomBar
import com.example.ui.components.Screen
import com.example.ui.screens.AiHookStudioScreen
import com.example.ui.screens.ClipEditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SaaSProfileScreen
import com.example.ui.theme.ClipperProTheme
import com.example.ui.viewmodel.ClipperViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClipperProTheme {
                ClipperProApp()
            }
        }
    }
}

@Composable
fun ClipperProApp() {
    val navController = rememberNavController()
    val viewModel: ClipperViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            ClipperBottomBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    if (route != currentRoute) {
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToCanvas = {
                        navController.navigate(Screen.Editor.route)
                    }
                )
            }
            composable(Screen.Editor.route) {
                ClipEditorScreen(
                    viewModel = viewModel
                )
            }
            composable(Screen.Library.route) {
                LibraryScreen(
                    viewModel = viewModel,
                    onNavigateToCanvas = {
                        navController.navigate(Screen.Editor.route)
                    }
                )
            }
            composable(Screen.AiHooks.route) {
                AiHookStudioScreen(
                    viewModel = viewModel,
                    onNavigateToCanvas = {
                        navController.navigate(Screen.Editor.route)
                    }
                )
            }
            composable(Screen.SaaSProfile.route) {
                SaaSProfileScreen(
                    viewModel = viewModel
                )
            }
        }
    }
}
