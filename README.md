# Exprule

Android viewer for **Rule34** built with **Kotlin**, **Jetpack Compose**, and **Material 3 Expressive**.

## Features

- **Material 3 Expressive UI**: `MaterialExpressiveTheme`, spring physics (`MotionScheme.expressive()`), `LoadingIndicator` / `ContainedLoadingIndicator`, `MaterialShapes.Cookie9Sided` / `Cookie7Sided`, expressive floating navigation capsule on phones, and adaptive `NavigationRail` on tablets and foldables.
- **Themes & Palettes**: **Material You** dynamic colors (Android 12+), connected M3E theme selector (`Light / Dark / System`), **AMOLED Pure Black**, and 4 built-in palettes.
- **Adaptive & Pixel Themed Icon**: sky-blue `UwU` face on a lime-green background, plus a `<monochrome>` layer for Pixel themed icons (Android 13+).
- **Rule34 API Login**: authenticates with `User ID` and `API Key`, supports smart paste of the full `&api_key=...&user_id=...` string from `Account → Options`, and stores credentials in `EncryptedSharedPreferences`.
- **Feed & Tag Search**: masonry or uniform grid (2–4 columns), infinite pagination, pull-to-refresh, auto-scroll to top on filter changes, live tag autocomplete, `+tag` / `-tag` filtering, sort/rating/media filters (including **Stories**), search history, and saved collections.
- **Fullscreen Viewer & Story Reader**:
  - Swipe pager (`HorizontalPager`), pinch-to-zoom, double-tap zoom, `SD / HD` toggle, adaptive status bar colors, and true immersive fullscreen hiding system bars.
  - **Ultra-tall Story / Comic Reader**: full-width tiled rendering (`BitmapRegionDecoder` + `LazyColumn`) with first-slide previews in the feed, `RGB_565` decoding, per-tile disk cache, prioritized prefetch, dynamic full-story RAM cache (up to 500 MB), and persistent **bookmarks**.
  - **GIF/WebP & Video**: Coil animation decoding and a custom M3E Media3 ExoPlayer video player with seek slider, double-tap `-5s / +5s`, speed cycling (`0.5×–2×`), loop, and mute controls.
  - Slideshow mode, details sheet with clickable tags, and Rule34 comments.
- **Favorites, Downloads & Privacy**: local favorites with search and sorting, MediaStore downloads (`Pictures/Exprule`, `Movies/Exprule`), direct file sharing, global tag blacklist, optional random-post FAB toggle, quick privacy blur, `FLAG_SECURE`, and cache cleanup.

## API Setup

1. Sign in to `rule34.xxx` and open **Account → Options**.
2. Under **API Access Credentials**, copy the `&api_key=...&user_id=...` string.
3. In **Exprule**, tap **Smart paste** to fill both fields automatically.
   *(If only the key is shown, your `user_id` is in your profile URL as `id=...`.)*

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
- AndroidX Media3 ExoPlayer, Security Crypto (`EncryptedSharedPreferences`)
- Package: `com.semyqofu.exprule`
