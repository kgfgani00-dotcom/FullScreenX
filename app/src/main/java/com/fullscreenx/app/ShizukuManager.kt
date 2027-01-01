package com.fullscreenx.app

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuManager {

    const val REQUEST_CODE = 1001

    @Volatile
    private var lastEvent: String = "App start aagiduchu, Shizuku event innum varala"

    @Volatile
    private var initialized: Boolean = false

    /** MainActivity.onCreate-la call aagum. Shizuku connect events-ah keakkum. */
    fun init() {
        if (initialized) return
        initialized = true
        try {
            Shizuku.addBinderReceivedListenerSticky {
                lastEvent = "Binder received: Shizuku connect aagiduchu"
            }
            Shizuku.addBinderDeadListener {
                lastEvent = "Binder dead: Shizuku stop aagiduchu"
            }
            Shizuku.addRequestPermissionResultListener { requestCode, grantResult ->
                lastEvent = if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    "Permission ALLOWED (request $requestCode)"
                } else {
                    "Permission DENIED (request $requestCode)"
                }
            }
        } catch (e: Throwable) {
            lastEvent = "Init error: ${e.javaClass.simpleName} ${e.message}"
        }
    }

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

    /** Screen-la kaattura full status. */
    fun statusText(): String {
        val alive = isAvailable()
        val sb = StringBuilder()
        sb.append("Binder: ").append(if (alive) "OK" else "NO").append('\n')
        sb.append("Permission: ").append(if (hasPermission()) "ALLOWED" else "illa").append('\n')
        if (alive) {
            val version = try {
                Shizuku.getVersion().toString()
            } catch (e: Throwable) {
                "error ${e.javaClass.simpleName}"
            }
            sb.append("Shizuku version: ").append(version).append('\n')
        }
        sb.append("Last event: ").append(lastEvent)
        return sb.toString()
    }

    /** Permission request. Result screen-la varum. */
    fun requestPermission(): String {
        if (!isAvailable()) {
            return "Binder NO. Shizuku Running-ah irukka paarunga. Irundha FullScreenX-ah Force stop panni thirumba open pannunga."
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
