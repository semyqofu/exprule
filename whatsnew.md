## v1.1.0

- **Stories & Comic Reader:**
  - Added a quick **Stories** filter chip in the top feed bar (`comic height:>2500 -video -animated`).
  - Added a full-width tiled reader (`BitmapRegionDecoder` + `LazyColumn`) for ultra-tall story strips (e.g. `1450×15900` and `1450×65000`) with sharp resolution and no black sidebars.
  - Added **first-slide previews** for stories in the feed and favorites, plus a compact `Story` badge.
  - Added **bookmarks** in the reader: save/update/remove a reading position, jump back with the floating `To bookmark • %` pill, and spot bookmarked stories with a card badge.
  - Upgraded tile loading with `RGB_565`, smaller tiles, per-tile disk JPEG cache, a single prioritized decode/prefetch worker, and a dynamic **full-story RAM cache up to 500 MB** for instant scrolling.
- **Viewer & System Bars:**
  - Added adaptive status/navigation bar icon colors (white icons on the dark viewer backdrop, restoring light/dark app theme colors on exit).
  - Enabled true immersive fullscreen: hiding the viewer chrome also hides the status and navigation bars (`BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`).
- **Feed & Settings:**
  - Feed now automatically scrolls back to the top when switching categories, sorts, ratings, or tags.
  - Replaced the theme selector with a **Material 3 Expressive connected toggle button group** (`Light / Dark / System` with icons).
  - Added a setting to hide the floating random-post button.
  - Matched the scroll-to-top button shape, size, and colors to the random-post FAB.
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
