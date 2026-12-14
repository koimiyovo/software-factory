---
name: run-on-emulator
description: Install the app on an Android emulator and drive it (start, tap, type, screenshot, logs). Use when asked to run the app, see it working, or check a UI change in the real app, on the user's machine.
---

# Run the app on the emulator

Needs the Android SDK on the user's machine (Android Studio installs it in `~/Library/Android/sdk` on macOS, `~/Android/Sdk` on Linux). It does not work in CI or in a cloud session.

## 1. Start the emulator

```bash
S="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
$S/platform-tools/adb devices          # a line ending in "device" means one is already running
$S/emulator/emulator -list-avds
```

If no device is listed, start the first AVD in the background and wait for the boot to finish:

```bash
avd="$($S/emulator/emulator -list-avds | head -n 1)"
nohup $S/emulator/emulator -avd "$avd" -no-snapshot-save -no-audio > .scratch/emulator.log 2>&1 &
$S/platform-tools/adb wait-for-device
until [ "$($S/platform-tools/adb shell getprop sys.boot_completed | tr -d '\r')" = 1 ]; do sleep 3; done
```

If there is no AVD, ask the user to create one in Android Studio's Device Manager.

## 2. Install and launch

The package is the `applicationId` of `main/build.gradle.kts`.

```bash
./gradlew :main:installDebug
$S/platform-tools/adb shell monkey -p <applicationId> -c android.intent.category.LAUNCHER 1
```

## 3. Drive it and look

Always take a screenshot and read it: a blank frame means the launch failed.

```bash
$S/platform-tools/adb exec-out screencap -p > .scratch/shot.png
$S/platform-tools/adb shell uiautomator dump /sdcard/ui.xml && $S/platform-tools/adb shell cat /sdcard/ui.xml
$S/platform-tools/adb shell input tap X Y
$S/platform-tools/adb shell input text "hello"         # no spaces: use %s
$S/platform-tools/adb shell input keyevent KEYCODE_BACK
```

`uiautomator dump` gives the bounds of each element: use it to find where to tap instead of guessing from the screenshot. Keep screenshots and logs in `.scratch/` (ignored by git), never in the sources.

## 4. Crashes

```bash
$S/platform-tools/adb logcat -d -s AndroidRuntime:E | tail -40
```

## Stop

```bash
$S/platform-tools/adb emu kill
```
