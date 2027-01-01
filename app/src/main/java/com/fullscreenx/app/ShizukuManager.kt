package com.fullscreenx.app

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuManager {

    const val REQUEST_CODE = 1001

    fun isAvailable(): Boolean =
        try {
            Shizuku.pingBinder()
        } catch (e: Throwable) {
            false
        }

    fun hasPermission(): Boolean =
        try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Throwable) {
            false
        }

    /** Current state, screen-la kaatta. */
    fun statusText(): String {
        val binder = if (isAvailable()) {
            "Shizuku connected"
        } else {
            "Shizuku connect aagala (app-la Start pannunga)"
        }
        val perm = if (hasPermission()) {
            "Permission ALLOWED"
        } else {
            "Permission illa"
        }
        return "$binder | $perm"
    }

    /** Real permission request. Screen-la kaatta message return pannum. */
    fun requestPermission(): String {
        if (!isAvailable()) {
            return "Shizuku run aagala. Shizuku app-la Start pannunga."
        }
        if (hasPermission()) {
            return "Permission already ALLOWED."
        }
        return try {
            Shizuku.requestPermission(REQUEST_CODE)
            "Shizuku popup anuppiyachu. Shizuku-la Allow pannunga."
        } catch (e: Throwable) {
            "Permission request fail: ${e.javaClass.simpleName} ${e.message}"
        }
    }
}
