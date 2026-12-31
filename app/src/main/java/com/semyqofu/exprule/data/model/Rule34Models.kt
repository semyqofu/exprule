package com.semyqofu.exprule.data.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.google.gson.annotations.SerializedName
import com.semyqofu.exprule.R
import com.semyqofu.exprule.ui.theme.ThemeMode
import com.semyqofu.exprule.ui.theme.ThemePalette

enum class MediaType(val badge: String) {
    IMAGE("IMG"),
    GIF("GIF"),
    VIDEO("VID")
}

@Immutable
data class Rule34Post(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("preview_url") val previewUrl: String = "",
    @SerializedName("sample_url") val sampleUrl: String = "",
    @SerializedName("file_url") val fileUrl: String = "",
    @SerializedName("width") val width: Int = 0,
    @SerializedName("height") val height: Int = 0,
    @SerializedName("sample_width") val sampleWidth: Int = 0,
    @SerializedName("sample_height") val sampleHeight: Int = 0,
    @SerializedName("score") val score: Int = 0,
    @SerializedName("rating") val rating: String = "e",
    @SerializedName("tags") val tags: String = "",
    @SerializedName("owner") val owner: String = "",
    @SerializedName("source") val source: String = "",
    @SerializedName("hash") val hash: String = "",
    @SerializedName("md5") val md5: String = "",
    @SerializedName("change") val change: Long = 0L,
    @SerializedName("status") val status: String = "active",
    @SerializedName("comment_count") val commentCount: Int = 0
) {
    val tagList: List<String>
        get() = tags.trim().split(Regex("\\s+")).filter { it.isNotBlank() }

    val fileExtension: String
        get() {
            val clean = fileUrl.substringBefore('?').lowercase()
            return clean.substringAfterLast('.', "jpg").takeIf { it.length <= 5 } ?: "jpg"
        }

    val mediaType: MediaType
        get() = when (fileExtension) {
            "mp4", "webm", "mov", "m4v" -> MediaType.VIDEO
            "gif" -> MediaType.GIF
            else -> MediaType.IMAGE
        }

    val isTallComic: Boolean
        get() = mediaType == MediaType.IMAGE && width > 0 && height > 0 &&
            (height.toFloat() / width.toFloat()) >= 2.6f

    val aspectRatio: Float
        get() = if (width > 0 && height > 0) {
            (width.toFloat() / height.toFloat()).coerceIn(0.45f, 2.2f)
        } else {
            0.85f
        }

    val gridThumbnailUrl: String
        get() = when {
            mediaType == MediaType.VIDEO -> previewUrl.ifBlank { sampleUrl }
            sampleUrl.isNotBlank() -> sampleUrl
            previewUrl.isNotBlank() -> previewUrl
            else -> fileUrl
        }

    fun viewerImageUrl(preferOriginal: Boolean): String = when {
        mediaType == MediaType.GIF -> fileUrl.ifBlank { sampleUrl.ifBlank { previewUrl } }
        preferOriginal -> fileUrl.ifBlank { sampleUrl.ifBlank { previewUrl } }
        else -> sampleUrl.ifBlank { fileUrl.ifBlank { previewUrl } }
    }

    val resolvedMd5: String
        get() = md5.ifBlank { hash }

    val ratingLabel: String
        get() = when (rating.lowercase()) {
            "s", "safe" -> "Safe"
            "q", "questionable" -> "Quest."
            else -> "Explicit"
        }

    val postWebUrl: String
        get() = "https://rule34.xxx/index.php?page=post&s=view&id=$id"
}

data class TagSuggestion(
    val value: String,
    val label: String,
    val count: Int? = null
)

data class Rule34Comment(
    val id: Long,
    val creator: String,
    val body: String,
    val createdAt: String
)

data class ApiCredentials(
    val userId: String = "",
    val apiKey: String = ""
) {
    val isConfigured: Boolean
        get() = userId.isNotBlank() && apiKey.isNotBlank()
}

enum class FeedSort(@StringRes val labelRes: Int, val tagToken: String) {
    NEWEST(R.string.sort_newest, ""),
    TOP_SCORE(R.string.sort_top, "sort:score:desc"),
    MOST_UPDATED(R.string.sort_updated, "sort:updated:desc"),
    RANDOM(R.string.sort_random, "sort:random")
}

enum class RatingFilter(@StringRes val labelRes: Int, val tagToken: String) {
    ALL(R.string.rating_all, ""),
    SAFE(R.string.rating_safe, "rating:safe"),
    QUESTIONABLE(R.string.rating_questionable, "rating:questionable"),
    EXPLICIT(R.string.rating_explicit, "rating:explicit")
}

enum class MediaFilter(@StringRes val labelRes: Int, val tagToken: String) {
    ALL(R.string.media_all, ""),
    IMAGES(R.string.media_images, "-video -animated"),
    STORIES(R.string.media_stories, "comic height:>2500 -video -animated"),
    ANIMATED(R.string.media_animated, "animated"),
    VIDEO(R.string.media_video, "video")
}

@Immutable
data class SavedCollection(
    val id: String,
    val name: String,
    val tags: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
data class ComicBookmark(
    val postId: Long,
    val tileIndex: Int,
    val scrollOffsetPx: Int,
    val progressPercent: Int,
    val totalTiles: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Immutable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val palette: ThemePalette = ThemePalette.COOKIE_MINT,
    val amoledDark: Boolean = false,
    val gridColumns: Int = 2,
    val staggeredGrid: Boolean = true,
    val preferOriginalInViewer: Boolean = false,
    val autoPlayVideo: Boolean = true,
    val videoMutedByDefault: Boolean = false,
    val showCardBadges: Boolean = true,
    val hideRandomFab: Boolean = false,
    val privacyBlurEnabled: Boolean = false,
    val flagSecureEnabled: Boolean = false,
    val slideshowIntervalSeconds: Int = 4,
    val blacklistTags: List<String> = listOf("gore", "scat")
)
