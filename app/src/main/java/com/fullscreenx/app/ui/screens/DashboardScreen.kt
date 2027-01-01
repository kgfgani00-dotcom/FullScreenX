package com.fullscreenx.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fullscreenx.app.ui.components.BodyText
import com.fullscreenx.app.ui.components.FxCard
import com.fullscreenx.app.ui.components.ScreenHeader
import com.fullscreenx.app.ui.components.SectionTitle
import com.fullscreenx.app.viewmodel.AppsViewModel

@Composable
fun DashboardScreen(
    onOpenApps: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenAdvanced: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenAbout: () -> Unit,
    appsViewModel: AppsViewModel = viewModel()
) {
    val profiles by appsViewModel.profiles.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenHeader("FullScreenX", "Per-app display settings for Android") }

        item {
            FxCard(onClick = onOpenApps) {
                SectionTitle("Installed apps")
                BodyText("Pick an app to view or save its display mode. Apps with a saved mode: ${profiles.size}.")
            }
        }
        item {
            FxCard(onClick = onOpenDisplay) {
                SectionTitle("Display information")
                BodyText("Resolution, density, aspect ratio, cutout position and system bar sizes.")
            }
        }
        item {
            FxCard(onClick = onOpenAdvanced) {
                SectionTitle("Advanced")
                BodyText("Shizuku, ADB and root options, and what each one can and cannot do.")
            }
        }
        item {
            FxCard(onClick = onOpenPermissions) {
                SectionTitle("Permissions")
                BodyText("Which permissions FullScreenX uses, and why.")
            }
        }
        item {
            FxCard(onClick = onOpenAbout) {
                SectionTitle("About and help")
                BodyText("What works, what does not, and why.")
            }
        }
        item {
            FxCard {
                SectionTitle("Version 0.1")
                BodyText("This version saves your per-app choices and explains each mode. It does not yet change how other apps are drawn.")
            }
        }
    }
}
