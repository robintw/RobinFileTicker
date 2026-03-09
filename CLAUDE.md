# RobinFileViewer - Android App

## Overview
A simple Android file browser app that lets the user pick a folder and view its files in a list. Files can be opened in external apps. The app tracks which files have been opened and shows a tick mark next to them.

## Project Structure
- **Package**: `com.example.robinfileviewer`
- **Single module**: `app/`
- **Language**: Kotlin
- **Min SDK**: 26 (Android 8.0), Target/Compile SDK: 35

## Key Source Files
| File | Purpose |
|------|---------|
| `MainActivity.kt` | Entry point; handles folder selection via `OpenDocumentTree`, loads file list, persists selected folder URI in SharedPreferences |
| `FileAdapter.kt` | RecyclerView adapter; handles file display, tap-to-open (via `Intent.ACTION_VIEW`), long-press to reset tick mark, MIME type detection, persisting opened-file state |
| `FileData.kt` | Simple data class: `name: String`, `uri: Uri`, `hasBeenOpened: Boolean` |
| `ui/theme/` | Compose theme files (Color, Type, Theme) — generated boilerplate, not actively used in the main UI |

## Architecture & Patterns
- **Traditional View-based UI** (XML layouts + RecyclerView), not Compose (Compose is declared as a build feature but not used in the main UI)
- No ViewModel or LiveData — state lives directly in `MainActivity` (`fileList`) and the adapter
- **Persistence**: SharedPreferences (`FileBrowserPrefs`) stores:
  - `SELECTED_FOLDER_URI` — last selected folder, reloaded on launch
  - `opened_files` — JSON array of `{uri, hasBeenOpened}` objects

## Layouts
- `activity_main.xml`: LinearLayout with a "Select Folder" Button + RecyclerView
- `item_file.xml`: Horizontal LinearLayout with a bold TextView (filename) + ImageView (tick mark, hidden by default)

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
- Uses version catalog (`gradle/libs.versions.toml`)
- `build.gradle.kts` (Kotlin DSL)
- Java 11 compatibility
