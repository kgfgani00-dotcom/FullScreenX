package com.fullscreenx.app.model

/**
 * How a mode can be applied. Stored profiles are recorded in every case,
 * but only DEFAULT changes nothing. The others are explained to the user
 * because Android does not let a normal app change another app's window.
 */
enum class ApplyStatus(val summary: String) {
    DEFAULT("Android's default. Nothing is changed."),
    NEEDS_SHELL_ACCESS("Needs shell access (Shizuku, ADB or root). Not implemented in version 0.1."),
    NOT_SUPPORTED("No supported Android method exists for this on other apps.")
}

enum class DisplayMode(
    val label: String,
    val explanation: String,
    val status: ApplyStatus
) {
    NORMAL(
        label = "Normal",
        explanation = "The app keeps the layout Android gives it: status bar and navigation bar visible, no cutout area used.",
        status = ApplyStatus.DEFAULT
    ),
    FULLSCREEN(
        label = "Fullscreen",
        explanation = "Hides the status bar and navigation bar. An app can only do this for its own window, so FullScreenX cannot apply it to another app without shell access.",
        status = ApplyStatus.NEEDS_SHELL_ACCESS
    ),
    IMMERSIVE(
        label = "Immersive",
        explanation = "Hides system bars, which reappear briefly when you swipe from an edge. It has the same limit as Fullscreen.",
        status = ApplyStatus.NEEDS_SHELL_ACCESS
    ),
    DISPLAY_CUTOUT(
        label = "Display cutout",
        explanation = "Lets content extend into the notch or punch-hole area. Android sets this per window, so other apps need shell access, and results vary by device.",
        status = ApplyStatus.NEEDS_SHELL_ACCESS
    ),
    EDGE_TO_EDGE(
        label = "Edge-to-edge",
        explanation = "Draws content behind the status bar and navigation bar. Apps choose this themselves, so it cannot be forced on another app from outside.",
        status = ApplyStatus.NEEDS_SHELL_ACCESS
    ),
    CUSTOM_HALF_SCREEN(
        label = "Half-screen / custom",
        explanation = "Would limit an app to part of the display. Android offers this through split-screen or freeform windows, which an app must support, so it is not available here.",
        status = ApplyStatus.NOT_SUPPORTED
    )
}
