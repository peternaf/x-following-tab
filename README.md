# X: Default to Following

<img src="extension/icons/icon128.png" width="64" align="right">

Opens **Following** instead of **For you** on X. You can still switch to "For you" manually.

- [`extension/`](extension): Chrome/Brave extension for x.com on desktop
- [`android/`](android): Android accessibility service for the X app (experimental)

## Browser extension

1. Download this repo (Code → Download ZIP) and unzip it.
2. Open `chrome://extensions` (or `brave://extensions`).
3. Enable **Developer mode**.
4. Click **Load unpacked** and select the `extension` folder.

## Android app

Experimental: not yet tested on a phone. Requires Android 7+ and the X app in English. For another language, change the labels in [`FollowingTabService.kt`](android/app/src/main/kotlin/io/github/peternaf/xfollowingtab/FollowingTabService.kt).

### Build

With JDK 17 and the Android SDK (`ANDROID_HOME` set), run this in `android/` (`gradlew.bat` on Windows):

```
./gradlew assembleDebug
```

The APK is created at `android/app/build/outputs/apk/debug/app-debug.apk`.

### Install

1. Copy the APK to your phone and install it. It has no app screen.
2. In Android's accessibility settings, turn on **X - Default to Following**.
3. If Android blocks it, open Settings → Apps → X - Default to Following → ⋮ → **Allow restricted settings**, then try again. Menu names vary by phone.

### How it works

It selects Following once each time X creates a new home window, or when X becomes active after 15 minutes without any screen updates. Quickly switching back to X usually won't trigger it.

### Privacy

- It receives accessibility events only from `com.twitter.android`. Before reading the screen, it checks which app is active and stops if it isn't X.
- This limit is in the app's settings and code. Android's accessibility permission itself is not limited to one app.
- It has no internet permission and does not save screen content.

Not affiliated with X.
