# Robin's File Ticker

An Android app for browsing a folder of files and tracking which ones you've opened.

## What it does

- **Pick a folder** from your device storage
- **Lists all files** in that folder, sorted by date if the filename contains one (e.g. `The Now Show Friday 19th November 2010-abc123.mp3`), with undated files sorted alphabetically at the end
- **Tap a file** to open it in the appropriate app (media player, PDF viewer, etc.)
- **Tick marks** appear next to files you've opened, so you can see what you've already listened to / watched / read
- **Long-press** a file to reset its tick mark
- **Untick all** via the three-dot menu to reset the whole folder at once
- **Change folder** at any time via the three-dot menu
- **Multiple folders** are supported — tick state is stored separately per folder

## Building

Requires the Android SDK (via Android Studio) to be installed at `~/Library/Android/sdk`.

```bash
./build.sh
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Requirements

- Android 8.0 (API 26) or later
- Storage permission (requested on first use)
