# Troubleshooting

## Installing the APK on a phone

- **"Install blocked" or "For your security..."**: allow installs from the app you opened the APK with (browser or file manager). Android shows this option when you tap Install.
- **Play Protect warning**: this is expected for apps not from the Play Store. Choose "Install anyway" only if you downloaded the APK from the project's own GitHub page.
- **"App not installed"**: an older build with the same package name may be installed. Uninstall FullScreenX and try again.

## Building

- **"SDK location not found"**: open the project in Android Studio and let it download the Android SDK, or create `local.properties` with `sdk.dir=/path/to/Android/Sdk`.
- **Gradle sync fails with a Java version error**: use JDK 17. Android Studio's bundled JDK (Settings, Build Tools, Gradle, Gradle JDK) is suitable.
- **`gradle-wrapper.jar` is missing**: run `gradle wrapper --gradle-version 8.9` in the project folder, with Gradle installed. Android Studio can also create it when it syncs.
- **Cloud build fails on GitHub**: open the failed run in the Actions tab and read the first red error line. Send that line when asking for help.

## In the app

- **The app list is empty or missing apps**: only apps with a launcher icon are listed. Background services and some system components are not shown by design.
- **Icons show grey boxes**: some apps do not provide a drawable icon. The name and package still appear.
- **Display information says "Reading window insets...")**: leave the screen open for a moment, or rotate the phone to trigger a re-read.
- **Cutout shows zero**: the phone may not have a cutout, or the value is zero in the current orientation.
- **Choosing a mode does not change the other app**: this is expected in version 0.1. See About, and the Advanced screen for why. The mode is saved so that a future version with a supported method can use it.
- **A game still does not fill the screen**: many games control their own layout in their settings. Check the game's display or aspect ratio options first.
