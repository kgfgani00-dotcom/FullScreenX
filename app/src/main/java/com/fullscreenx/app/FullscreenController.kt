package com.fullscreenx.app

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object FullscreenController {

    fun applyFullscreen(packageName: String): Result<Unit> {
        if (!ShizukuManager.isAvailable()) {
            return Result.failure(IllegalStateException("Shizuku run aagala"))
        }
        if (!ShizukuManager.hasPermission()) {
            return Result.failure(IllegalStateException("Shizuku permission venum"))
        }
        return try {
            val command = "cmd overlay enable $packageName"
            val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            val exit = process.waitFor()
            if (exit == 0) Result.success(Unit)
            else Result.failure(IllegalStateException("Command fail aachu, exit $exit"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
