# Permissions

Version 0.1.0 requests no runtime permissions and does not declare the INTERNET permission.

| Item | Where | Why | Notes |
|---|---|---|---|
| Package visibility (`<queries>`) | AndroidManifest.xml | Lets the app list apps that have a launcher icon on Android 11 and later | Not `QUERY_ALL_PACKAGES`. Apps without a launcher icon are not listed. |
| Internet | Not declared | Not needed | The app makes no network requests. |
| Shizuku | Not requested | Reserved for a future version | Would be requested only when the user turns on that feature. |
| Root | Not requested | Optional and not planned for 0.1 | Would be a separate opt-in build or setting. |

## What the app reads

- The list of launchable apps, including names, package names and icons.
- This device's display size, density and refresh rate.
- Insets and cutout geometry for FullScreenX's own window.

## What the app stores

- One display mode per app you choose, in local DataStore on this device. Nothing is uploaded.

## Changing permissions

Open the FullScreenX page in system settings from the Permissions screen. Android shows any permissions the app has requested there.
