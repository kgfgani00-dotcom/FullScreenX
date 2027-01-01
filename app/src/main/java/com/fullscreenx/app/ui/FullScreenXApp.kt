package com.fullscreenx.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fullscreenx.app.ui.screens.AboutScreen
import com.fullscreenx.app.ui.screens.AdvancedScreen
import com.fullscreenx.app.ui.screens.AppSettingsScreen
import com.fullscreenx.app.ui.screens.DashboardScreen
import com.fullscreenx.app.ui.screens.DisplayInfoScreen
import com.fullscreenx.app.ui.screens.InstalledAppsScreen
import com.fullscreenx.app.ui.screens.PermissionsScreen
import com.fullscreenx.app.ui.screens.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val APPS = "apps"
    const val APP_SETTINGS = "app_settings"
    const val DISPLAY = "display"
    const val ADVANCED = "advanced"
    const val PERMISSIONS = "permissions"
    const val ABOUT = "about"
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.DASHBOARD, "Home", Icons.Filled.Dashboard),
    TabItem(Routes.APPS, "Apps", Icons.Filled.Apps),
    TabItem(Routes.DISPLAY, "Display", Icons.Filled.DisplaySettings),
    TabItem(Routes.ADVANCED, "Advanced", Icons.Filled.Tune)
)

/** Switches between the four bottom tabs without stacking duplicates. */
private fun NavHostController.openTab(route: String) {
    navigate(route) {
        popUpTo(Routes.DASHBOARD) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun FullScreenXApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTabs = tabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showTabs) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navController.openTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(onFinished = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                })
            }
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onOpenApps = { navController.openTab(Routes.APPS) },
                    onOpenDisplay = { navController.openTab(Routes.DISPLAY) },
                    onOpenAdvanced = { navController.openTab(Routes.ADVANCED) },
                    onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) }
                )
            }
            composable(Routes.APPS) {
                InstalledAppsScreen(
                    onOpenApp = { packageName ->
                        navController.navigate("${Routes.APP_SETTINGS}/$packageName")
                    }
                )
            }
            composable(
                route = "${Routes.APP_SETTINGS}/{package}",
                arguments = listOf(navArgument("package") { type = NavType.StringType })
            ) { entry ->
                AppSettingsScreen(
                    packageName = entry.arguments?.getString("package").orEmpty(),
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.DISPLAY) { DisplayInfoScreen() }
            composable(Routes.ADVANCED) { AdvancedScreen() }
            composable(Routes.PERMISSIONS) {
                PermissionsScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ABOUT) {
                AboutScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
