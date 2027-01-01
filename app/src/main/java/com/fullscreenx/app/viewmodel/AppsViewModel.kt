package com.fullscreenx.app.viewmodel

import android.app.Application
import android.graphics.drawable.Drawable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fullscreenx.app.data.AppProfile
import com.fullscreenx.app.data.InstalledApp
import com.fullscreenx.app.data.InstalledAppsRepository
import com.fullscreenx.app.data.ProfileRepository
import com.fullscreenx.app.model.DisplayMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Drives the installed apps list: loading, search and saved modes. */
class AppsViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val profileRepo = ProfileRepository(application)

    private val _allApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _query = MutableStateFlow("")
    private val _loading = MutableStateFlow(true)

    val query: StateFlow<String> = _query.asStateFlow()
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    val visibleApps: StateFlow<List<InstalledApp>> =
        combine(_allApps, _query) { apps, rawQuery ->
            val needle = rawQuery.trim()
            if (needle.isEmpty()) {
                apps
            } else {
                apps.filter {
                    it.label.contains(needle, ignoreCase = true) ||
                        it.packageName.contains(needle, ignoreCase = true)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val profiles: StateFlow<Map<String, AppProfile>> =
        profileRepo.profiles.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    init {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) { appsRepo.loadLaunchableApps() }
            _allApps.value = apps
            _loading.value = false
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun iconFor(packageName: String): Drawable? = appsRepo.loadIcon(packageName)
}

/** Drives the settings screen for one app. */
class AppSettingsViewModel(
    application: Application,
    val packageName: String
) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val profileRepo = ProfileRepository(application)

    val appLabel: String = appsRepo.labelFor(packageName)

    val selectedMode: StateFlow<DisplayMode> =
        profileRepo.profiles
            .map { profiles -> profiles[packageName]?.mode ?: DisplayMode.NORMAL }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DisplayMode.NORMAL)

    fun select(mode: DisplayMode) {
        viewModelScope.launch {
            profileRepo.setMode(packageName, mode)
        }
    }

    fun restoreOriginal() = select(DisplayMode.NORMAL)
}

class AppSettingsViewModelFactory(
    private val application: Application,
    private val packageName: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AppSettingsViewModel(application, packageName) as T
}
