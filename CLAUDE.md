# Robin's File Ticker - Android App

## Overview
Android file browser that lets the user pick a folder and view its files sorted by date (parsed from filenames). Files can be opened in external apps. The app tracks which files have been opened with a tick mark, with per-folder tick storage across multiple folders.

## Project Structure
- **Package**: `com.example.robinfileviewer`
- **Single module**: `app/`
- **Language**: Kotlin
- **Min SDK**: 26 (Android 8.0), Target/Compile SDK: 35

## Key Source Files
| File | Purpose |
|------|---------|
| `MainActivity.kt` | Entry point; handles folder selection via `OpenDocumentTree`, date extraction + sorting, options menu, persists selected folder URI in SharedPreferences |
| `FileAdapter.kt` | RecyclerView adapter; handles file display, tap-to-open (via `Intent.ACTION_VIEW`), long-press to reset tick mark, MIME type detection, per-folder-safe persistence of opened-file state |
| `FileData.kt` | Simple data class: `name: String`, `uri: Uri`, `hasBeenOpened: Boolean` |
| `ui/theme/` | Compose theme files (Color, Type, Theme) — generated boilerplate, not used in the main UI |

## Architecture & Patterns
- **Traditional View-based UI** (XML layouts + RecyclerView), not Compose (Compose is a build dependency but not used in the main UI)
- No ViewModel or LiveData — state lives directly in `MainActivity` (`fileList`) and the adapter
- **Theme**: `Theme.MaterialComponents.DayNight.NoActionBar` with a `MaterialToolbar` embedded in the layout (avoids Android 15 edge-to-edge overlap issues)
- **Persistence**: SharedPreferences (`FileBrowserPrefs`) stores:
  - `SELECTED_FOLDER_URI` — last selected folder, reloaded on launch
  - `opened_files` — JSON array of `{uri, hasBeenOpened}` objects, merged on save so multiple folders' tick state coexists

## Sorting
Files are sorted in `loadFilesFromFolder` after loading:
1. Files with a parseable date in the filename — ascending by date
2. Files without a date — alphabetically

Date regex: `(\d{1,2})(?:st|nd|rd|th)?\s+(January|...|December)\s+(\d{4})` (case-insensitive). Parsed with `java.time.LocalDate` (safe since min SDK 26).

## Layouts
- `activity_main.xml`: Vertical `LinearLayout` (with `fitsSystemWindows="true"`) containing a `MaterialToolbar` + `FrameLayout`. The FrameLayout holds either the "Select Folder" empty-state button (centred, shown when no folder selected) or the `RecyclerView` (shown when a folder is loaded)
- `item_file.xml`: Horizontal LinearLayout with a bold TextView (filename) + ImageView (tick mark, hidden by default)

## Menu (`res/menu/main_menu.xml`)
- **Select folder** — opens the folder picker
- **Untick all** — calls `adapter.resetAllFiles()`, clears all ticks in current folder

## Permissions
- `READ_EXTERNAL_STORAGE` — requested at runtime for Android M+
- `MANAGE_EXTERNAL_STORAGE` — declared in manifest
- Uses `FileProvider` (authority: `com.example.robinfileviewer.provider`) for URI sharing
- Persists URI access via `takePersistableUriPermission`

## Dependencies (notable)
- `androidx.recyclerview:recyclerview:1.3.1`
- `androidx.appcompat:appcompat:1.6.1`
- `com.google.android.material:material:1.9.0`
- Compose BOM `2024.09.00` + Material3 (declared but not used in main UI)
- AGP 8.9.0, Kotlin 2.0.21

## Supported File Types (MIME mapping in FileAdapter)
PDF, JPG/JPEG, PNG, TXT, MP4, MP3, M4A, WAV, HTML, DOC/DOCX, XLS/XLSX, PPT/PPTX; falls back to `*/*`

## Build
```bash
./build.sh   # outputs to app/build/outputs/apk/debug/app-debug.apk
```
- Uses Android Studio's bundled JDK (`/Applications/Android Studio.app/Contents/jbr/Contents/Home`)
- Version catalog (`gradle/libs.versions.toml`), Kotlin DSL `build.gradle.kts`, Java 11 compatibility
