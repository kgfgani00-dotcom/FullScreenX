package com.fullscreenx.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fullscreenx.app.model.DisplayMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private val Context.profileStore by preferencesDataStore(name = "fullscreenx_profiles")

data class AppProfile(val packageName: String, val mode: DisplayMode)

/**
 * Stores one display mode per package name on this device.
 * Choosing NORMAL removes the profile, which is how "restore original" works.
 */
class ProfileRepository(context: Context) {

    private val store = context.applicationContext.profileStore
    private val profilesKey = stringPreferencesKey("profiles_json")

    val profiles: Flow<Map<String, AppProfile>> = store.data.map { prefs ->
        decode(prefs[profilesKey].orEmpty())
    }

    suspend fun setMode(packageName: String, mode: DisplayMode) {
        store.edit { prefs ->
            val current = decode(prefs[profilesKey].orEmpty()).toMutableMap()
            if (mode == DisplayMode.NORMAL) {
                current.remove(packageName)
            } else {
                current[packageName] = AppProfile(packageName, mode)
            }
            prefs[profilesKey] = encode(current.values)
        }
    }

    suspend fun restoreOriginal(packageName: String) {
        setMode(packageName, DisplayMode.NORMAL)
    }

    private fun encode(profiles: Collection<AppProfile>): String {
        val array = JSONArray()
        profiles.forEach { profile ->
            array.put(
                JSONObject()
                    .put("package", profile.packageName)
                    .put("mode", profile.mode.name)
            )
        }
        return array.toString()
    }

    private fun decode(json: String): Map<String, AppProfile> {
        if (json.isBlank()) return emptyMap()
        return try {
            val array = JSONArray(json)
            val result = LinkedHashMap<String, AppProfile>()
            for (index in 0 until array.length()) {
                val obj = array.getJSONObject(index)
                val mode = runCatching { DisplayMode.valueOf(obj.getString("mode")) }
                    .getOrNull() ?: continue
                val packageName = obj.getString("package")
                result[packageName] = AppProfile(packageName, mode)
            }
            result
        } catch (e: JSONException) {
            emptyMap()
        }
    }
}
