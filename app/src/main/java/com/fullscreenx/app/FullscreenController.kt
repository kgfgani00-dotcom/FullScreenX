package com.fullscreenx.app

import rikka.shizuku.Shizuku

object FullscreenController {

    private fun runShell(command: String): Int {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.setAccessible(true)
        val process = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
        return process.waitFor()
    }

    fun applyImmersive(packageName: String): Result<String> {
        if (!ShizukuManager.isAvailable()) {
            return Result.failure(IllegalStateException("Shizuku run aagala. Shizuku app-la Start pannunga."))
        }
        if (!ShizukuManager.hasPermission()) {
            return Result.failure(IllegalStateException("Shizuku permission illa."))
        }
        return try {
            val exit = runShell("settings put global policy_control immersive.full=$packageName")
            if (exit == 0) Result.success("Apply aachu. Game-ah open pannunga.")
            else Result.failure(IllegalStateException("Command fail, exit $exit"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun restoreOriginal(): Result<String> {
        if (!ShizukuManager.isAvailable()) {
            return Result.failure(IllegalStateException("Shizuku run aagala."))
        }
        if (!ShizukuManager.hasPermission()) {
            return Result.failure(IllegalStateException("Shizuku permission illa."))
        }
        return try {
            val exit = runShell("settings delete global policy_control")
            if (exit == 0) Result.success("Restore aachu.")
            else Result.failure(IllegalStateException("Command fail, exit $exit"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
