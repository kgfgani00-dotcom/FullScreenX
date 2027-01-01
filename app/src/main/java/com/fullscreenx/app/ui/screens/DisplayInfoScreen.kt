package com.fullscreenx.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.fullscreenx.app.data.DisplayInfoProvider
import com.fullscreenx.app.data.LiveInsets
import com.fullscreenx.app.ui.components.BodyText
import com.fullscreenx.app.ui.components.FxCard
import com.fullscreenx.app.ui.components.InfoRow
import com.fullscreenx.app.ui.components.ScreenHeader
import com.fullscreenx.app.ui.components.SectionTitle
import kotlinx.coroutines.delay

@Composable
fun DisplayInfoScreen() {
    val context = LocalContext.current
    val view = LocalView.current
    val configuration = LocalConfiguration.current

    val report = remember(configuration) { DisplayInfoProvider.read(context) }
    var insets by remember { mutableStateOf<LiveInsets?>(null) }

    // Insets are only available once the view is attached, so retry briefly,
    // and re-read whenever the configuration (for example rotation) changes.
    LaunchedEffect(configuration) {
        repeat(20) {
            val read = DisplayInfoProvider.readInsets(view)
            if (read != null) {
                insets = read
                return@LaunchedEffect
            }
            delay(100)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenHeader("Display information", "Measured from the FullScreenX window.") }

        item {
            FxCard {
                SectionTitle("Screen")
                InfoRow("Resolution", "${report.widthPx} × ${report.heightPx} px")
                InfoRow("Density", "${report.densityDpi} dpi")
                InfoRow("Refresh rate", "%.0f Hz".format(report.refreshRate))
                InfoRow("Aspect ratio", report.aspectRatio)
                InfoRow("Android API level", report.apiLevel.toString())
            }
        }

        item {
            FxCard {
                SectionTitle("Cutout and system bars")
                val current = insets
                if (current == null) {
                    BodyText("Reading window insets...")
                } else {
                    InfoRow(
                        "Cutout insets (L, T, R, B)",
                        "${current.cutout.left}, ${current.cutout.top}, ${current.cutout.right}, ${current.cutout.bottom} px"
                    )
                    InfoRow("Status bar height", "${current.statusBarTopPx} px")
                    InfoRow("Navigation bar height", "${current.navigationBarBottomPx} px")
                    InfoRow(
                        "Safe area (L, T, R, B)",
                        "${current.safeArea.left}, ${current.safeArea.top}, ${current.safeArea.right}, ${current.safeArea.bottom} px"
                    )
                    if (current.cutoutRects.isEmpty()) {
                        BodyText("No cutout reported on this screen.")
                    }
                    current.cutoutRects.forEachIndexed { index, rect ->
                        InfoRow(
                            "Cutout area ${index + 1}",
                            "${rect.left}, ${rect.top}, ${rect.right}, ${rect.bottom} px"
                        )
                    }
                }
            }
        }

        item {
            FxCard {
                BodyText("Navigation bar height depends on the navigation mode: gesture navigation reports a smaller value than three-button navigation. Other apps can use a different area than this screen measures.")
            }
        }
    }
}
