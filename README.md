# FullScreenX

FullScreenX is an Android app for reviewing and saving display settings for installed apps and games, including cutout and fullscreen preferences, with a built-in display information screen.

**Status: version 0.1.0.** The project has not yet been compiled or run on a device. The first cloud build or Android Studio build is the first real check.

## What works in 0.1.0

- Lists installed apps that have a launcher icon, with search.
- Saves one display mode per app on the device, with "restore original settings".
- Explains each mode: Normal, Fullscreen, Immersive, Display cutout, Edge-to-edge, and Half-screen / custom.
- Display information: resolution, density, refresh rate, aspect ratio, cutout insets and area, and system bar sizes.
- Permissions and About screens.

## What does not work, and why

FullScreenX cannot currently change how another app is drawn. Android does not offer a public API for that:

- **Fullscreen, Immersive, Display cutout and Edge-to-edge for another app**: these APIs apply only to an app's own window. Changing another app's window needs shell access (Shizuku, ADB or root). Even then, most settings apply to the whole screen, not one app, and no documented per-app command was found. Each command would need testing on a real device before it could be claimed to work.
- **Automatic configuration when an app launches**: there is no public API to detect another app starting or to change its window.
- **Half-screen / custom**: requires the app to support split-screen or freeform windows.
- **Shizuku, ADB and root integration**: not implemented in 0.1.0. The Advanced screen explains them.

Some games, including eFootball, also choose their own layout in their settings. Those settings can sometimes fix cropping, but an outside app cannot change them.

## Build and run

### Option A: Android Studio (needs a computer)

1. Install Android Studio (Koala or newer) and let it install the Android SDK.
2. Open the `FullScreenX` folder as a project.
3. Wait for Gradle sync. If it asks, accept the suggested Gradle wrapper.
4. Choose Build, then Build App Bundle(s) / APK(s), then Build APK(s). Or press Run with a phone connected over USB with USB debugging enabled.

### Option B: GitHub Actions (no computer needed for building)

1. Create a GitHub repository and upload the project files to its `main` branch.
2. Open the repository's Actions tab and run the **Android build** workflow, or push a change.
3. When the run finishes, open it and download the `FullScreenX-debug-apk` artifact.

## Install on a phone

1. Download the APK to the phone.
2. Open it from the browser or file manager. Allow installs from that app when asked.
3. Tap Install. See [docs/TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md) if Android blocks it.

## Permissions

FullScreenX requests no runtime permissions and does not use the internet. See [docs/PERMISSIONS.md](docs/PERMISSIONS.md).

## Troubleshooting

See [docs/TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md).

## Project layout

```
app/src/main/java/com/fullscreenx/app/
  MainActivity.kt          entry point
  model/DisplayMode.kt     modes and their explanations
  data/                    DataStore profiles, installed apps, display measurements
  viewmodel/               app list and per-app settings view models
  ui/FullScreenXApp.kt     navigation and bottom tabs
  ui/screens/              splash, dashboard, apps, app settings, display, advanced, permissions, about
  ui/components/           shared cards, headers and rows
  ui/theme/                dark AMOLED Material 3 theme
```

## Roadmap

- Test the display information screen on a range of devices and fix any differences.
- Evaluate specific Shizuku commands on real devices. Add only the ones that are verified.
- Add profile export and import.

## License

MIT. See [LICENSE](LICENSE).
