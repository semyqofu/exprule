## v2.0.0

- **Multi-Source Booru Viewer:**
  - Exprule is now a multi-source Booru viewer supporting **Zerochan**, **Alcy**, **yande.re**, **Konachan**, **Danbooru**, **waifu.im**, **Gelbooru**, and **Rule34**.
  - Mix one or several sources in a unified feed (round-robin interleaving, parallel loading, per-host `Referer`/`User-Agent`, collision-free post IDs, and source badges).
  - Most sources work without logging in; optional **Gelbooru** API keys can be configured in Settings.
  - Added an **`18+`** badge above NSFW sources with a one-time age confirmation dialog.
- **New Start Screen (Onboarding):**
  - Replaced the mandatory login screen with an M3E feed setup screen (*"Let's set up your feed"*) to pick SFW and optional 18+ sources right away.
  - Simplified the main search bar hint to **Search tags**.
- **Viewer & Player:**
  - Added a **YouTube-style single bottom bar** for video playback in landscape mode (full-width seekbar + unified playback and post actions).
  - Added separate fullscreen swipe direction settings for **Photos** and **Video / GIF** (`Horizontal` / `Vertical`), keeping tall stories on horizontal switching so vertical reading stays smooth.
- **Stories Reader, Localization & Polish:**
  - Upgraded the story reader with async JPEG disk writes, parallel lock-free disk workers, instant scroll wakeup, low-res preview strip fallback, screen-width downscaling, `prepareToDraw()`, and `meta.txt` fast reopen.
  - Added full **English** and **Russian** localization with a flicker-free in-app language switcher (`no activity recreation`).
  - Matched the width and height of the **Smart paste** and **Open site** buttons on the API login screen.

---

## v1.1.0

- **Stories & Comic Reader:**
  - Added a quick **Stories** filter chip in the top feed bar (`comic height:>2500 -video -animated`).
  - Added a full-width tiled reader (`BitmapRegionDecoder` + `LazyColumn`) for ultra-tall story strips (e.g. `1450×15900` and `1450×65000`) with sharp resolution and no black sidebars.
  - Added **first-slide previews** for stories in the feed and favorites, plus a compact `Story` badge.
  - Added **bookmarks** in the reader: save/update/remove a reading position, jump back with the floating `To bookmark • %` pill, and spot bookmarked stories with a card badge.
  - Upgraded tile loading with `RGB_565`, smaller tiles, native screen-width downscaling, async JPEG disk writer (`Channel`), parallel lock-free disk workers, instant scroll wakeup, low-res preview strip fallback, `prepareToDraw()`, `meta.txt` fast reopen without `BitmapRegionDecoder`, and a dynamic **full-story RAM cache up to 500 MB** for smooth scrolling.
- **Localization:**
  - Added full **English** localization alongside Russian (`values/` default + `values-ru/`, `locales_config.xml`, `localeFilters`).
  - Added an in-app **Language** selector (`System / English / Русский`) in Settings that switches smoothly without recreating the activity or flickering.
- **Viewer & System Bars:**
  - Added adaptive status/navigation bar icon colors (white icons on the dark viewer backdrop, restoring light/dark app theme colors on exit).
  - Enabled true immersive fullscreen: hiding the viewer chrome also hides the status and navigation bars (`BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`).
- **Feed, Login & Settings:**
  - Feed now automatically scrolls back to the top when switching categories, sorts, ratings, or tags.
  - Replaced the theme selector with a **Material 3 Expressive connected toggle button group** (`Light / Dark / System` with icons).
  - Added a setting to hide the floating random-post button.
  - Matched the scroll-to-top button shape, size, and colors to the random-post FAB.
  - Matched the width and height of the **Smart paste** and **Open site** buttons on the API login screen.
- **Performance:**
  - Replaced `SubcomposeAsyncImage` with lightweight `AsyncImage` in grids, marked models `@Immutable`, and added `contentType` for smoother scrolling.
  - Configured R8 minification, resource shrinking, and Gson ProGuard rules for the signed release APK.

---

## v1.0.0

- First release of Exprule (`com.semyqofu.exprule`) built with Kotlin, Jetpack Compose, and Material 3 Expressive.
- API login (`user_id` + `api_key`) with smart paste and `EncryptedSharedPreferences`.
- Masonry/uniform feed with infinite pagination, pull-to-refresh, tag autocomplete (`+tag` / `-tag`), filters, history, and collections.
- Fullscreen pager viewer with pinch-to-zoom, `SD / HD` toggle, GIF/WebP support, custom Media3 ExoPlayer video player, slideshow, tags, and comments.
- Local favorites, MediaStore downloads, direct file sharing, global tag blacklist, quick privacy blur, `FLAG_SECURE`, and Pixel themed monochrome icon.
