package com.fullscreenx.app

import rikka.shizuku.Shizuku

object FullscreenController {

    /**
     * Runs a shell command through Shizuku.
     * Shizuku keeps newProcess private in this version, so it is called via reflection.
     * Not yet verified on a device.
     */
    private fun runShell(command: String): Int {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        val process = method.invoke(
            null,
            arrayOf("sh", "-c", command),
            null,
            null
        ) as Process
        return process.waitFor()
    }

    fun runTestCommand(): Result<String> {
        if (!ShizukuManager.isAvailable()) {
            return Result.failure(IllegalStateException("Shizuku run aagala"))
        }
        if (!ShizukuManager.hasPermission()) {
            return Result.failure(IllegalStateException("Shizuku permission venum"))
        }
        return try {
            val exit = runShell("wm size")
            if (exit == 0) Result.success("wm size command pass aachu")
            else Result.failure(IllegalStateException("Command fail aachu, exit $exit"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
