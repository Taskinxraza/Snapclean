# SnapClean X — complete companion source (v1.1)

This is a native Android companion app source project, not a prebuilt APK.

## Features
- Native dashboard and Snapchat launch shortcut
- Accessibility permission shortcut
- Accessibility service restricted to Snapchat's package
- Reads visible accessibility text and stores it locally
- Displays unique visible text entries
- Guided session start/pause
- User-confirmed removal counter
- Local activity log (last 40 entries)
- No Shizuku dependency, no credentials, no network calls

## Important scope
This build is a scanner and user-directed removal tracker. It does not automatically tap Snapchat controls or perform unattended bulk removals. Accessibility text is not a stable identity source and can contain navigation labels, buttons, or unrelated content. The user must perform each removal in Snapchat and then confirm it in SnapClean X.

## Build later from Termux
This project uses Android Gradle Plugin 8.7.3 and compileSdk 35. A compatible Android SDK and JDK are required. On Android-only devices, Gradle/Android SDK setup can be cumbersome; a Linux environment with Android SDK is the most reliable option.

From the project root:
```bash
gradle assembleDebug
```
If using the Gradle wrapper, generate it first with a compatible Gradle installation:
```bash
gradle wrapper
./gradlew assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Install/test
1. Install the debug APK.
2. Open SnapClean X > Enable Accessibility Service.
3. Enable "SnapClean X scanner" in Android Accessibility settings.
4. Open Snapchat and navigate to the friends screen.
5. Return to SnapClean X and refresh the scan.
6. Start a guided session. After you personally remove and verify a friend in Snapchat, tap "I removed the selected friend" to update the counter.

All captured screen text and logs remain on-device in private app preferences.

## APK online build (PC/Termux ke bina)
1. GitHub pe naya repo banao, is folder ki saari files upload karo (.github folder ke saath).
2. Repo > Actions > "Build APK" > Run workflow.
3. 3-5 min baad run khologe to Artifacts me `SnapCleanX-debug-apk` milega. Download karke install karo.
