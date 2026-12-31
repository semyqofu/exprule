package com.semyqofu.exprule.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Rect
import android.os.Build
import android.util.LruCache
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.semyqofu.exprule.ExpruleApplication
import com.semyqofu.exprule.R
import com.semyqofu.exprule.data.model.MediaType
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.ui.theme.MdSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

private val CardCornerShape = RoundedCornerShape(20.dp)
private val CardBottomGradient = Brush.verticalGradient(
    listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
)
private val ScorePillBg = Color.Black.copy(alpha = 0.55f)
private val FavIdleBg = Color.Black.copy(alpha = 0.45f)

// Shared thumbnail cache & concurrency limiter for ultra-tall comic first-slide previews
private val comicThumbMemoryCache = object : LruCache<Long, Bitmap>(28 * 1024) {
    override fun sizeOf(key: Long, value: Bitmap): Int = value.byteCount / 1024
}
private val comicThumbSemaphore = Semaphore(permits = 3)

private suspend fun loadComicFirstSlideThumbnail(
    context: Context,
    post: Rule34Post
): Bitmap? = withContext(Dispatchers.IO) {
    comicThumbMemoryCache.get(post.id)?.takeUnless { it.isRecycled }?.let { return@withContext it }

    val comicsDir = File(context.cacheDir, "viewer_comics").apply { mkdirs() }
    val thumbFile = File(comicsDir, "thumb_${post.id}.jpg")

    // 1. Instant hit: previously extracted first-slide thumbnail on disk
    if (thumbFile.exists() && thumbFile.length() > 0L) {
        val cached = runCatching {
            BitmapFactory.decodeFile(
                thumbFile.absolutePath,
                BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.RGB_565 }
            )
        }.getOrNull()
        if (cached != null) {
            comicThumbMemoryCache.put(post.id, cached)
            return@withContext cached
        }
    }

    comicThumbSemaphore.withPermit {
        comicThumbMemoryCache.get(post.id)?.takeUnless { it.isRecycled }?.let { return@withPermit it }

        val localComic = File(comicsDir, "comic_${post.id}.${post.fileExtension}")
        val okHttp = (context.applicationContext as ExpruleApplication).sharedOkHttpClient

        // 2. Ensure comic file exists locally (preferring fileUrl so the reader also opens instantaneously)
        if (!localComic.exists() || localComic.length() == 0L) {
            val targetUrl = post.fileUrl.ifBlank { post.sampleUrl.ifBlank { post.previewUrl } }
            if (targetUrl.isBlank()) return@withPermit null

            val downloaded = runCatching {
                val req = Request.Builder().url(targetUrl).get().build()
                okHttp.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use false
                    val body = resp.body
                    val len = body.contentLength()
                    // Skip caching insanely huge (> 35 MB) originals during passive grid scrolling
                    if (len > 35L * 1024L * 1024L) return@use false
                    val tmp = File(comicsDir, "${localComic.name}.thumbtmp")
                    FileOutputStream(tmp).use { out ->
                        body.byteStream().copyTo(out)
                        out.flush()
                    }
                    if (localComic.exists()) localComic.delete()
                    if (!tmp.renameTo(localComic)) {
                        tmp.copyTo(localComic, overwrite = true)
                        tmp.delete()
                    }
                    true
                }
            }.getOrDefault(false)

            if (!downloaded) {
                return@withPermit null
            }
        }

        // 3. Slice ONLY the first slide (top region) into a crisp ~540px wide preview
        val topBmp = runCatching {
            val decoder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                BitmapRegionDecoder.newInstance(localComic.absolutePath)
            } else {
                @Suppress("DEPRECATION")
                BitmapRegionDecoder.newInstance(localComic.absolutePath, false)
            }
            try {
                val imgW = decoder.width
                val imgH = decoder.height
                if (imgW <= 0 || imgH <= 0) return@runCatching null

                val sliceHeight = minOf(imgH, (imgW * 1.95f).toInt().coerceAtLeast(1))
                var sampleSize = 1
                while (imgW / (sampleSize * 2) >= 540) {
                    sampleSize *= 2
                }
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                decoder.decodeRegion(Rect(0, 0, imgW, sliceHeight), opts)
            } finally {
                runCatching { decoder.recycle() }
            }
        }.getOrNull()

        if (topBmp != null) {
            runCatching {
                FileOutputStream(thumbFile).use { out ->
                    topBmp.compress(Bitmap.CompressFormat.JPEG, 86, out)
                }
            }
            comicThumbMemoryCache.put(post.id, topBmp)
        }
        topBmp
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PostGridCard(
    post: Rule34Post,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    hasBookmark: Boolean = false,
    showSourceBadge: Boolean = false,
    staggered: Boolean,
    showBadges: Boolean,
    privacyBlur: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "cardPressScale"
    )

    val cookie7Shape = MaterialShapes.Cookie7Sided.toShape()
    val favShape = if (isFavorite) cookie7Shape else CircleShape
    val ratio = if (staggered) post.aspectRatio else 0.78f

    val placeholderColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val placeholderPainter = remember(placeholderColor) { ColorPainter(placeholderColor) }

    val blurModifier = if (privacyBlur) Modifier.blur(20.dp) else Modifier

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ratio)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CardCornerShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        if (post.isTallComic) {
            var comicThumb by remember(post.id) {
                mutableStateOf(comicThumbMemoryCache.get(post.id)?.takeUnless { it.isRecycled })
            }
            var fallbackToCoil by remember(post.id) { mutableStateOf(false) }

            LaunchedEffect(post.id) {
                if (comicThumb == null) {
                    val loaded = loadComicFirstSlideThumbnail(context, post)
                    if (loaded != null) {
                        comicThumb = loaded
                    } else {
                        fallbackToCoil = true
                    }
                }
            }

            val bmp = comicThumb
            when {
                bmp != null && !bmp.isRecycled -> {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_story_post, post.id),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(blurModifier)
                    )
                }

                fallbackToCoil -> {
                    val fallbackUrl = post.previewUrl.ifBlank { post.sampleUrl.ifBlank { post.fileUrl } }
                    val fallbackRequest = remember(post.id, fallbackUrl, context) {
                        ImageRequest.Builder(context)
                            .data(fallbackUrl)
                            .crossfade(150)
                            .build()
                    }
                    AsyncImage(
                        model = fallbackRequest,
                        contentDescription = stringResource(R.string.cd_story_post, post.id),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        placeholder = placeholderPainter,
                        error = placeholderPainter,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(blurModifier)
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(placeholderColor)
                    )
                }
            }
        } else {
            val imageRequest = remember(post.id, post.gridThumbnailUrl, context) {
                ImageRequest.Builder(context)
                    .data(post.gridThumbnailUrl)
                    .crossfade(150)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = stringResource(R.string.cd_regular_post, post.id),
                contentScale = ContentScale.Crop,
                alignment = if (post.height > post.width * 1.3f) Alignment.TopCenter else Alignment.Center,
                placeholder = placeholderPainter,
                error = placeholderPainter,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
            )
        }

        // Soft bottom gradient for readable badges
        if (showBadges) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(CardBottomGradient)
                    .padding(horizontal = MdSpacing.xs, vertical = MdSpacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (post.score > 0) {
                            Surface(
                                color = ScorePillBg,
                                shape = CircleShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD54F),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = post.score.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        if (isDownloaded) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                                shape = CircleShape
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = stringResource(R.string.cd_downloaded),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .padding(3.dp)
                                        .size(14.dp)
                                )
                            }
                        }
                    }

                    // Quick Favorite button with expressive morph shape
                    Surface(
                        onClick = onToggleFavorite,
                        shape = favShape,
                        color = if (isFavorite) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            FavIdleBg
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(
                                    if (isFavorite) R.string.cd_favorite_remove else R.string.cd_favorite_add
                                ),
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }

        // Saved comic bookmark badge or subtle source badge (when multiple sources enabled)
        if (hasBookmark || (showSourceBadge && showBadges)) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(MdSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showSourceBadge && showBadges) {
                    Surface(
                        color = ScorePillBg,
                        shape = CircleShape
                    ) {
                        Text(
                            text = post.contentSource.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (hasBookmark) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.94f),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = stringResource(R.string.cd_has_bookmark),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(14.dp)
                        )
                    }
                }
            }
        }

        // Media Type badge (GIF / VIDEO / STORY)
        when {
            post.mediaType != MediaType.IMAGE -> {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.94f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(MdSpacing.xs)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (post.mediaType == MediaType.VIDEO) Icons.Rounded.PlayArrow else Icons.Rounded.GifBox,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = post.mediaType.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            post.isTallComic -> {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.94f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(MdSpacing.xs)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.badge_story),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}
