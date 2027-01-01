package com.fullscreenx.app.data

import android.content.Context
import android.graphics.Rect
import android.os.Build
import android.util.DisplayMetrics
import android.view.Display
import android.view.View
import android.view.WindowManager
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

data class DisplayReport(
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val refreshRate: Float,
    val aspectRatio: String,
    val apiLevel: Int
)

/** Insets and cutout geometry measured from a view's window. All values are pixels. */
data class LiveInsets(
    val cutout: Insets,
    val statusBarTopPx: Int,
    val navigationBarBottomPx: Int,
    val safeArea: Insets,
    val cutoutRects: List<Rect>
)

object DisplayInfoProvider {

    /** Reads the physical display. Needs no permissions. */
    fun read(context: Context): DisplayReport {
        val display: Display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(WindowManager::class.java).defaultDisplay
        }
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        display.getRealMetrics(metrics)

        return DisplayReport(
            widthPx = metrics.widthPixels,
            heightPx = metrics.heightPixels,
            densityDpi = metrics.densityDpi,
            refreshRate = display.refreshRate,
            aspectRatio = aspectRatio(metrics.widthPixels, metrics.heightPixels),
            apiLevel = Build.VERSION.SDK_INT
        )
    }

    /**
     * Returns null until the view is attached and has window insets.
     * These values describe FullScreenX's own window, not other apps.
     */
    fun readInsets(view: View): LiveInsets? {
        val compat = ViewCompat.getRootWindowInsets(view) ?: return null
        @Suppress("DEPRECATION")
        val cutoutRects: List<Rect> = view.rootWindowInsets?.displayCutout?.boundingRects ?: emptyList()
        val cutout = compat.getInsets(WindowInsetsCompat.Type.displayCutout())
        val systemBars = compat.getInsets(WindowInsetsCompat.Type.systemBars())
        return LiveInsets(
            cutout = cutout,
            statusBarTopPx = compat.getInsets(WindowInsetsCompat.Type.statusBars()).top,
            navigationBarBottomPx = compat.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom,
            safeArea = Insets.max(systemBars, cutout),
            cutoutRects = cutoutRects
        )
    }

    private fun aspectRatio(width: Int, height: Int): String {
        val larger = maxOf(width, height)
        val smaller = minOf(width, height)
        if (smaller <= 0) return "unknown"
        val divisor = gcd(larger, smaller)
        return "${larger / divisor}:${smaller / divisor}"
    }

    private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
}
