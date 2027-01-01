package com.fullscreenx.app.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fullscreenx.app.FullscreenController
import com.fullscreenx.app.ShizukuManager
import com.fullscreenx.app.model.ApplyStatus
import com.fullscreenx.app.model.DisplayMode
import com.fullscreenx.app.ui.components.BackRow
import com.fullscreenx.app.ui.components.BodyText
import com.fullscreenx.app.ui.components.FxCard
import com.fullscreenx.app.ui.components.ScreenHeader
import com.fullscreenx.app.ui.components.SectionTitle
import com.fullscreenx.app.ui.theme.FxWarn
import com.fullscreenx.app.viewmodel.AppSettingsViewModel
import com.fullscreenx.app.viewmodel.AppSettingsViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AppSettingsScreen(packageName: String, onBack: () -> Unit) {
    val application = LocalContext.current.applicationContext as Application
    val vm = viewModel<AppSettingsViewModel>(
        key = packageName,
        factory = AppSettingsViewModelFactory(application, packageName)
    )
    val selected by vm.selectedMode.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var shizukuStatus by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { BackRow(onBack) }
        item { ScreenHeader(vm.appLabel, packageName) }

        items(DisplayMode.entries) { mode ->
            ModeCard(
                mode = mode,
                selected = mode == selected,
                onSelect = { vm.select(mode) }
            )
        }

        item {
            FxCard {
                SectionTitle("Shizuku (test)")
                BodyText("Step 1: Permission kelu, Shizuku popup-la Allow pannunga. Step 2: Apply pannunga.")

                Button(
                    onClick = {
                        shizukuStatus = when {
                            !ShizukuManager.isAvailable() ->
                                "Shizuku run aagala. Shizuku app-la Start pannunga."
                            ShizukuManager.hasPermission() ->
                                "Permission already irukku. Apply pannunga."
                            else -> {
                                runCatching { ShizukuManager.requestPermission() }
                                "Shizuku-la popup varum. Allow pannitu thirumba vaanga."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("1. Shizuku permission kelu")
                }

                Button(
                    onClick = {
                        busy = true
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                FullscreenController.applyImmersive(packageName)
                            }
                            shizukuStatus = result.fold(
                                onSuccess = { it },
                                onFailure = { "Fail: ${it.message}" }
                            )
                            busy = false
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (busy) "Wait pannunga..." else "2. Apply (Shizuku)")
                }

                OutlinedButton(
                    onClick = {
                        busy = true
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                FullscreenController.restoreOriginal()
                            }
                            shizukuStatus = result.fold(
                                onSuccess = { it },
                                onFailure = { "Fail: ${it.message}" }
                            )
                            busy = false
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Restore (Shizuku)")
                }

                if (shizukuStatus.isNotEmpty()) {
                    BodyText(shizukuStatus)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = vm::restoreOriginal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restore original settings")
            }
        }

        item {
            FxCard {
                BodyText("Your choice is saved on this device. Apply (Shizuku) thaan screen-ah maathum.")
            }
        }
    }
}

@Composable
private fun ModeCard(mode: DisplayMode, selected: Boolean, onSelect: () -> Unit) {
    FxCard(onClick = onSelect) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(4.dp))
            SectionTitle(mode.label)
        }
        BodyText(mode.explanation)
        val statusColor = if (mode.status == ApplyStatus.DEFAULT) {
            MaterialTheme.colorScheme.primary
        } else {
            FxWarn
        }
        Text(
            text = mode.status.summary,
            style = MaterialTheme.typography.labelMedium,
            color = statusColor
        )
    }
}
