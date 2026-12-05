# CodeRead IDE

**CodeRead IDE** is an all-in-one Android programming PDF study reader and multi-language code compiler built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **Retrofit/Moshi**, and **Android PdfRenderer + WebView**.

## Features

1. **Offline PDF Library & Reader**
   - Bundled multi-page PDF study guides in `app/src/main/assets/pdfs/` organized by **Python**, **Go (Golang)**, **HTML**, and an expandable section for **C++**, **Java**, and **JavaScript**.
   - Search, category filtering, **Recently Read**, **Bookmarks** (book-level & page-level), and local PDF import via Android Storage Access Framework (`OpenDocument`, zero storage permissions required).
   - Built-in offline `PdfRenderer` viewer with pinch-to-zoom, double-tap zoom, page scrubber slider, **Night Reading Mode** color inversion, and a floating **"Try Code"** button to jump straight into the IDE.

2. **Multi-Language Code Editor & Compiler**
   - Syntax highlighting (`CodeSyntaxVisualTransformation`), synchronized line numbers gutter, active-line indicator, Enter auto-indentation, and an IME-docked quick-access symbol toolbar (`TAB`, `{`, `}`, `(`, `)`, `[`, `]`, `<`, `>`, `/`, `=`, `"`, `'`, `;`, `:`, `_`, `#`, `&`, `|`, `!`, `+`, `-`, `*`).
   - Starter "Hello World" templates for **Python**, **Go**, **HTML/CSS/JS**, **C++**, **Java**, and **JavaScript**.
   - **HTML/CSS/JS**: Executes **100% offline** in an embedded sandboxed Android `WebView` with `WebChromeClient` console log capture.
   - **Python, Go, C++, Java, JavaScript**: Executes via configurable online compiler engines — **Wandbox Public API** (default, no API key required), **Judge0 CE / RapidAPI**, or **Piston v2** — with `stdin` input, loading indicator, 25s timeout handling, and separate compiler/stdout/stderr panels.

3. **Offline Code Snippet Saver (Room Database)**
   - Save, search, filter by language, rename/annotate, reopen in editor, and delete practice programs locally in SQLite via Room (`coderead_ide.db`).

## Project Structure

```text
app/src/main/
├── AndroidManifest.xml                   # INTERNET & ACCESS_NETWORK_STATE permissions
├── assets/pdfs/                          # 9 bundled offline programming PDF guides
├── java/com/example/
│   ├── CodeReadApplication.kt            # AppContainer & Room/Network initialization
│   ├── MainActivity.kt                   # Adaptive NavigationBar/NavigationRail & NavHost
│   ├── model/                            # LanguageSpec, PdfBook, ExecutionResult, CompilerSettings
│   ├── data/
│   │   ├── catalog/LibraryCatalog.kt     # Bundled PDF metadata & Try Code samples
│   │   ├── local/                        # Room Entities, DAOs, CodeReadDatabase, SettingsDataStore
│   │   ├── remote/                       # WandboxApi, Judge0Api, PistonApi, CodeExecutionRepository
│   │   └── repository/                   # LibraryRepository, SnippetRepository
│   ├── viewmodel/                        # LibraryViewModel, PdfReaderViewModel, EditorViewModel, SnippetsViewModel
│   └── ui/
│       ├── theme/                        # Obsidian Dark & Daylight Material 3 Color, Type, Theme
│       ├── components/                   # SyntaxHighlighter, AutoIndentHelper, CodeEditorPanel, SymbolToolbar, HtmlPreviewWebView
│       └── screens/                      # LibraryScreen, PdfReaderScreen, CodeEditorScreen, SnippetsScreen, SettingsSheet
└── res/
    ├── drawable/                         # Adaptive icon foreground/background + hero illustration
    ├── font/                             # Space Grotesk, Plus Jakarta Sans, JetBrains Mono
    └── mipmap-*/                         # Custom adaptive & legacy launcher icons
```

## Key Dependencies & Permissions

- **UI**: Jetpack Compose BOM, Material 3, Material Icons Extended, Navigation Compose (`androidx.navigation:navigation-compose`)
- **Persistence**: Room (`room-runtime`, `room-ktx`, `room-compiler` via KSP), Preferences DataStore (`datastore-preferences`)
- **Networking**: Retrofit 2, OkHttp 4 + Logging Interceptor, Moshi (`moshi-kotlin`, `moshi-kotlin-codegen` via KSP)
- **Permissions**:
  - `android.permission.INTERNET` (online code compilation)
  - `android.permission.ACCESS_NETWORK_STATE`

## Setup Instructions

1. Build & install the app directly with Gradle (`gradle assembleDebug` / `gradle bundleDebug`).
2. Prebuilt `.apk` and `.aab` artifacts are also placed in the `app/src/` directory.
3. To use **Judge0 CE / RapidAPI** or a self-hosted **Piston** server instead of the default **Wandbox Public API**, tap the **Settings** gear icon in the top bar of the Library or Editor screen and enter your endpoint URL and optional API key.
