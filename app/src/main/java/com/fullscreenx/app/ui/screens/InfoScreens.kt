package com.fullscreenx.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fullscreenx.app.ui.components.BackRow
import com.fullscreenx.app.ui.components.BodyText
import com.fullscreenx.app.ui.components.FxCard
import com.fullscreenx.app.ui.components.ScreenHeader
import com.fullscreenx.app.ui.components.SectionTitle

@Composable
fun AdvancedScreen() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenHeader("Advanced", "Optional routes to other apps. None is active in version 0.1.") }
        item {
            FxCard {
                SectionTitle("Shizuku")
                BodyText("Not connected. Shizuku support is not built into version 0.1, so this app runs no shell commands.")
            }
        }
        item {
            FxCard {
                SectionTitle("ADB")
                BodyText("Not used. Shell commands over ADB need a computer or wireless debugging. Version 0.1 does not run them.")
            }
        }
        item {
            FxCard {
                SectionTitle("Root")
                BodyText("Not used. Root access is optional and would only be considered after Shizuku support.")
            }
        }
        item {
            FxCard {
                SectionTitle("Limits")
                BodyText("Android lets an app change only its own window. Changing another app's display needs one of the routes above, and most of those settings apply to the whole screen rather than one app.")
            }
        }
    }
}

@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { BackRow(onBack) }
        item { ScreenHeader("Permissions", "Version 0.1 asks for no runtime permissions.") }
        item {
            FxCard {
                SectionTitle("App visibility")
                BodyText("A queries entry in the manifest lets the app list launchable apps on Android 11 and later. It does not grant access to other apps' data. FullScreenX does not use QUERY_ALL_PACKAGES.")
            }
        }
        item {
            FxCard {
                SectionTitle("Internet")
                BodyText("Not requested. FullScreenX does not connect to the network.")
            }
        }
        item {
            FxCard {
                SectionTitle("Shizuku")
                BodyText("Not requested in version 0.1. A future version would ask Shizuku for access only when you turn on that feature.")
            }
        }
        item {
            OutlinedButton(
                onClick = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open FullScreenX in system settings")
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { BackRow(onBack) }
        item { ScreenHeader("About and help", "FullScreenX 0.1.0 · MIT license") }
        item {
            FxCard {
                SectionTitle("What FullScreenX does now")
                BodyText("It lists launchable apps, saves one display mode for each app on this device, and shows screen, cutout and system bar measurements.")
            }
        }
        item {
            FxCard {
                SectionTitle("Why it cannot force fullscreen on other apps")
                BodyText("Android lets an app control only its own window. Changing another app's cutout or system bars needs shell access such as Shizuku, ADB or root. Those tools mostly change settings for the whole screen rather than one app. Some games also choose their own layout in their settings, which no outside app can override.")
            }
        }
        item {
            FxCard {
                SectionTitle("Help")
                BodyText("See README.md and docs/TROUBLESHOOTING.md in the project.")
            }
        }
    }
}
