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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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

@Composable
fun AppSettingsScreen(packageName: String, onBack: () -> Unit) {
    val application = LocalContext.current.applicationContext as Application
    val vm = viewModel<AppSettingsViewModel>(
        key = packageName,
        factory = AppSettingsViewModelFactory(application, packageName)
    )
    val selected by vm.selectedMode.collectAsStateWithLifecycle()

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
            OutlinedButton(
                onClick = vm::restoreOriginal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restore original settings")
            }
        }

        item {
            FxCard {
                BodyText("Your choice is saved on this device. Version 0.1 does not change how this app is drawn. The About screen explains why.")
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
