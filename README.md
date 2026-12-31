# Exprule

Multi-source **Booru viewer** for Android built with **Kotlin**, **Jetpack Compose**, and **Material 3 Expressive**.

## Supported Sources

Pick one or several sources to mix into a single unified feed (most work without signing in):

- **SFW / General:** `Zerochan`, `Alcy`
- **NSFW (`18+`, age confirmation required once):**
  - No login required: `yande.re`, `Konachan`, `Danbooru`, `waifu.im`
  - API keys required: `Rule34`, `Gelbooru`

## Features

- **Material 3 Expressive UI**: `MaterialExpressiveTheme`, spring physics (`MotionScheme.expressive()`), `LoadingIndicator` / `ContainedLoadingIndicator`, `MaterialShapes.Cookie9Sided` / `Cookie7Sided`, expressive floating navigation capsule on phones, and adaptive `NavigationRail` on tablets and foldables.
- **First-Run Onboarding**: friendly M3E setup screen (*"Let's set up your feed"*) letting you choose sources right away without mandatory login.
- **Themes & Languages**: **Material You** dynamic colors (Android 12+), connected M3E theme selector (`Light / Dark / System`), **AMOLED Pure Black**, 4 built-in palettes, and **English / Russian** localization with flicker-free in-app switching.
- **Adaptive & Pixel Themed Icon**: sky-blue `UwU` face on a lime-green background, plus a `<monochrome>` layer for Pixel themed icons (Android 13+).
- **Feed & Tag Search**: masonry or uniform grid (2–4 columns), infinite pagination, pull-to-refresh, auto-scroll to top on filter changes, live tag autocomplete (Rule34 + Danbooru fallback), `+tag` / `-tag` filtering, sort/rating/media filters (including **Stories**), search history, and saved collections.
- **Fullscreen Viewer & Story Reader**:
  - Configurable swipe direction separately for **Photos** and **Video / GIF** (`Horizontal` / `Vertical`), pinch-to-zoom, double-tap zoom, `SD / HD` toggle, adaptive status bar colors, and true immersive fullscreen hiding system bars.
  - **Ultra-tall Story / Comic Reader**: full-width tiled rendering (`BitmapRegionDecoder` + `LazyColumn`), first-slide previews in the feed, `RGB_565`, native-width downscaling, async JPEG disk cache, parallel lock-free disk workers, low-res preview strip fallback, `meta.txt` fast reopen, dynamic full-story RAM cache (up to 500 MB), and persistent **bookmarks**.
  - **GIF/WebP & Video**: Coil animation decoding and a custom M3E Media3 ExoPlayer video player with a **YouTube-style single bottom bar in landscape mode**, seek slider, double-tap `-5s / +5s`, speed cycling (`0.5×–2×`), loop, and mute controls.
  - Slideshow mode, details sheet with clickable tags, source attribution, and comments (`Rule34`, `Gelbooru`).
- **Favorites, Downloads & Privacy**: local favorites with search and sorting, MediaStore downloads (`Pictures/Exprule`, `Movies/Exprule`), direct file sharing, global tag blacklist, optional random-post FAB toggle, quick privacy blur, `FLAG_SECURE`, and cache cleanup.

## Optional API Keys (Rule34 / Gelbooru)

Most sources work immediately with no account. To enable **Rule34** or **Gelbooru**:

1. Sign in on `rule34.xxx` or `gelbooru.com` and open **Account → Options**.
2. Copy the `&api_key=...&user_id=...` string.
3. Paste it into **Exprule** (smart paste fills both fields automatically). Credentials are stored in `EncryptedSharedPreferences`.

## Build

Requirements: JDK 17+ (or Android Studio JBR), Android SDK (`compileSdk 37.1`, `minSdk 24`).

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (R8 + resource shrinking)
./gradlew assembleRelease

# Unit tests
./gradlew testDebugUnitTest
```

## Tech Stack

- Kotlin 2.4, Jetpack Compose, Material 3 Expressive (`compose-bom:2026.11.01`)
- OkHttp 5, Gson, Coil 2 (`coil-compose`, `coil-gif`)
- AndroidX Media3 ExoPlayer, AppCompat per-app locales, Security Crypto (`EncryptedSharedPreferences`)
- Package: `com.semyqofu.exprule`
