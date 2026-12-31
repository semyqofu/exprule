package com.semyqofu.exprule.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import coil.size.Dimension
import coil.size.Size
import com.semyqofu.exprule.ExpruleApplication
import com.semyqofu.exprule.data.model.AppSettings
import com.semyqofu.exprule.data.model.ComicBookmark
import com.semyqofu.exprule.data.model.MediaType
import com.semyqofu.exprule.data.model.Rule34Comment
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.data.remote.Rule34ApiClient
import com.semyqofu.exprule.ui.theme.MdSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

private val ViewerFloatingBarWidth = 320.dp

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class
)
@Composable
fun FullscreenViewerScreen(
    posts: List<Rule34Post>,
    initialIndex: Int,
    favoriteIds: Set<Long>,
    downloadedIds: Set<Long>,
    comicBookmarks: Map<Long, ComicBookmark>,
    downloadProgress: Map<Long, Float>,
    isPreparingShare: Boolean,
    commentsByPost: Map<Long, List<Rule34Comment>>,
    loadingCommentsPostId: Long?,
    settings: AppSettings,
    onClose: () -> Unit,
    onLoadMore: () -> Unit,
    onToggleFavorite: (Rule34Post) -> Unit,
    onSaveComicBookmark: (ComicBookmark) -> Unit,
    onRemoveComicBookmark: (Long) -> Unit,
    onDownload: (Rule34Post) -> Unit,
    onShareMedia: (Rule34Post) -> Unit,
    onLoadComments: (Long) -> Unit,
    onSearchTag: (String) -> Unit,
    onAddTag: (String, Boolean) -> Unit,
    onBlacklistTag: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onClose)

    if (posts.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    val safeStart = initialIndex.coerceIn(0, posts.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeStart) { posts.size }
    var showChrome by remember { mutableStateOf(true) }
    var forceOriginalHd by remember { mutableStateOf(settings.preferOriginalInViewer) }
    var slideshowActive by remember { mutableStateOf(false) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var selectedTagAction by remember { mutableStateOf<String?>(null) }
    val comicSnapshots = remember { mutableStateMapOf<Long, ComicBookmark>() }

    // Manage system bars inside the viewer:
    // - Chrome visible: show system bars with white icons on dark viewer backdrop
    // - Chrome hidden (immersive fullscreen): hide status & navigation bars
    // - On exit: restore system bars
    val view = LocalView.current
    val activityWindow = (view.context as? Activity)?.window
    LaunchedEffect(showChrome, activityWindow) {
        if (activityWindow == null) return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(activityWindow, view)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (showChrome) {
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
            controller.show(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
    }
    DisposableEffect(activityWindow) {
        onDispose {
            if (activityWindow != null) {
                WindowCompat.getInsetsController(activityWindow, view).show(
                    WindowInsetsCompat.Type.systemBars()
                )
            }
        }
    }

    val currentPost = posts.getOrNull(pagerState.currentPage) ?: posts.first()
    val isFav = currentPost.id in favoriteIds
    val isDownloaded = currentPost.id in downloadedIds
    val currentProgress = downloadProgress[currentPost.id]

    // Auto-load next page when swiping close to end
    LaunchedEffect(pagerState.currentPage, posts.size) {
        if (pagerState.currentPage >= posts.size - 5) {
            onLoadMore()
        }
    }

    // Slideshow auto-advance
    LaunchedEffect(slideshowActive, pagerState.currentPage, posts.size) {
        if (slideshowActive && posts.size > 1) {
            delay(settings.slideshowIntervalSeconds * 1000L)
            val next = if (pagerState.currentPage < posts.lastIndex) pagerState.currentPage + 1 else 0
            pagerState.animateScrollToPage(next)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        HorizontalPager(
            state = pagerState,
            key = { posts[it].id },
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            val post = posts[pageIndex]
            val isActivePage = pagerState.currentPage == pageIndex

            if (post.mediaType == MediaType.VIDEO) {
                VideoViewerPage(
                    post = post,
                    isActivePage = isActivePage,
                    showChrome = showChrome,
                    autoPlay = settings.autoPlayVideo,
                    mutedByDefault = settings.videoMutedByDefault,
                    onToggleChrome = { showChrome = !showChrome }
                )
            } else if (post.isTallComic) {
                TallComicImagePage(
                    post = post,
                    showChrome = showChrome,
                    bookmark = comicBookmarks[post.id],
                    onPositionChanged = { snapshot -> comicSnapshots[post.id] = snapshot },
                    onToggleChrome = { showChrome = !showChrome }
                )
            } else {
                ZoomableImagePage(
                    post = post,
                    preferOriginal = forceOriginalHd,
                    onToggleChrome = { showChrome = !showChrome }
                )
            }
        }

        // Top Bar overlay
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.78f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = MdSpacing.sm, vertical = MdSpacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        Surface(
                            onClick = onClose,
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.52f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Назад",
                                    tint = Color.White
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "#${currentPost.id}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "${pagerState.currentPage + 1} / ${posts.size}" +
                                    if (currentPost.width > 0) " • ${currentPost.width}×${currentPost.height}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        // Original HD toggle for regular images; badge + bookmark toggle for tall comics
                        if (currentPost.isTallComic) {
                            val savedBookmark = comicBookmarks[currentPost.id]
                            val isBookmarked = savedBookmark != null
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "Лента • HD",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                onClick = {
                                    val snap = comicSnapshots[currentPost.id]
                                    if (snap == null) {
                                        onShowMessage("Дождись загрузки истории")
                                    } else if (savedBookmark != null && abs(savedBookmark.tileIndex - snap.tileIndex) <= 1) {
                                        onRemoveComicBookmark(currentPost.id)
                                        onShowMessage("Закладка удалена")
                                    } else {
                                        onSaveComicBookmark(snap)
                                        val verb = if (isBookmarked) "обновлена" else "сохранена"
                                        onShowMessage("Закладка $verb (${snap.progressPercent}%)")
                                    }
                                },
                                shape = CircleShape,
                                color = if (isBookmarked) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Black.copy(alpha = 0.52f)
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = if (isBookmarked) "Обновить или удалить закладку" else "Поставить закладку",
                                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else Color.White
                                    )
                                }
                            }
                        } else if (currentPost.mediaType == MediaType.IMAGE && currentPost.sampleUrl.isNotBlank()) {
                            Surface(
                                onClick = {
                                    forceOriginalHd = !forceOriginalHd
                                    onShowMessage(if (forceOriginalHd) "Режим оригинала (HD)" else "Режим быстрого сжатия")
                                },
                                shape = CircleShape,
                                color = if (forceOriginalHd) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Black.copy(alpha = 0.52f)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Hd,
                                        contentDescription = "HD Оригинал",
                                        tint = if (forceOriginalHd) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (forceOriginalHd) "HD" else "SD",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (forceOriginalHd) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else Color.White
                                    )
                                }
                            }
                        }

                        // Slideshow button
                        Surface(
                            onClick = {
                                slideshowActive = !slideshowActive
                                onShowMessage(if (slideshowActive) "Слайд-шоу запущено" else "Слайд-шоу остановлено")
                            },
                            shape = CircleShape,
                            color = if (slideshowActive) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                Color.Black.copy(alpha = 0.52f)
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (slideshowActive) Icons.Rounded.Pause else Icons.Rounded.Slideshow,
                                    contentDescription = "Слайд-шоу",
                                    tint = if (slideshowActive) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Expressive Floating Pill Toolbar
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = MdSpacing.md, start = MdSpacing.md, end = MdSpacing.md)
        ) {
            val favScale by animateFloatAsState(
                targetValue = if (isFav) 1.12f else 1f,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "viewerFavScale"
            )
            val favShape = if (isFav) MaterialShapes.Cookie7Sided.toShape() else CircleShape

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .widthIn(max = ViewerFloatingBarWidth)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MdSpacing.sm, vertical = MdSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Favorite
                    Surface(
                        onClick = { onToggleFavorite(currentPost) },
                        shape = favShape,
                        color = if (isFav) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .scale(favScale)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Избранное",
                                tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Download original
                    Surface(
                        onClick = { onDownload(currentPost) },
                        shape = CircleShape,
                        color = if (isDownloaded) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = MdSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                        ) {
                            when {
                                currentProgress != null -> {
                                    CircularProgressIndicator(
                                        progress = { currentProgress },
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.5.dp,
                                        color = if (isDownloaded) {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        } else MaterialTheme.colorScheme.onPrimary
                                    )
                                    Text(
                                        text = "${(currentProgress * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isDownloaded) {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        } else MaterialTheme.colorScheme.onPrimary
                                    )
                                }

                                isDownloaded -> {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Скачано",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Скачано",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }

                                else -> {
                                    Icon(
                                        Icons.Rounded.Download,
                                        contentDescription = "Скачать",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Скачать",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Share actual file
                    FilledTonalIconButton(
                        onClick = { onShareMedia(currentPost) },
                        enabled = !isPreparingShare,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (isPreparingShare) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Share, contentDescription = "Поделиться")
                        }
                    }

                    // Info, Tags & Comments Sheet
                    FilledTonalIconButton(
                        onClick = {
                            onLoadComments(currentPost.id)
                            showInfoSheet = true
                        },
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = "Теги и информация")
                    }
                }
            }
        }
    }

    // Post Details, Tags & Comments ModalBottomSheet
    if (showInfoSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        val context = LocalContext.current
        val clipboard = LocalClipboardManager.current
        val comments = commentsByPost[currentPost.id].orEmpty()
        val loadingComments = loadingCommentsPostId == currentPost.id

        ModalBottomSheet(
            onDismissRequest = { showInfoSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MdSpacing.lg)
                    .padding(bottom = MdSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Пост #${currentPost.id}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = currentPost.score.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Metadata chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                ) {
                    MetaPill(currentPost.ratingLabel)
                    MetaPill(currentPost.fileExtension.uppercase())
                    if (currentPost.width > 0 && currentPost.height > 0) {
                        MetaPill("${currentPost.width} × ${currentPost.height}")
                    }
                    if (currentPost.owner.isNotBlank()) {
                        MetaPill("by ${currentPost.owner}")
                    }
                }

                // Quick actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                ) {
                    FilledTonalButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(currentPost.postWebUrl)))
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("На сайте")
                    }

                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(currentPost.postWebUrl))
                            onShowMessage("Ссылка скопирована")
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ссылка")
                    }
                }

                if (currentPost.source.startsWith("http", ignoreCase = true)) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(currentPost.source)))
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Источник: ${currentPost.source}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Tags Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Теги (${currentPost.tagList.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(currentPost.tags))
                            onShowMessage("Все теги скопированы")
                        }
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Копировать все")
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                ) {
                    currentPost.tagList.forEach { tag ->
                        AssistChip(
                            onClick = { selectedTagAction = tag },
                            label = { Text(tag) },
                            shape = CircleShape
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Comments Section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Comment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Комментарии (${comments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                when {
                    loadingComments -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(MdSpacing.md),
                            contentAlignment = Alignment.Center
                        ) {
                            ContainedLoadingIndicator()
                        }
                    }

                    comments.isEmpty() -> {
                        Text(
                            text = "Комментариев пока нет",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                            comments.forEach { comment ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(MdSpacing.sm),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = comment.creator,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = comment.createdAt,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = comment.body,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Tag Action Dialog
    selectedTagAction?.let { tag ->
        val clipboard = LocalClipboardManager.current
        AlertDialog(
            onDismissRequest = { selectedTagAction = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text(tag, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                    FilledTonalButton(
                        onClick = {
                            selectedTagAction = null
                            showInfoSheet = false
                            onSearchTag(tag)
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(MdSpacing.xs))
                        Text("Искать только этот тег")
                    }
                    OutlinedButton(
                        onClick = {
                            selectedTagAction = null
                            showInfoSheet = false
                            onClose()
                            onAddTag(tag, false)
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(MdSpacing.xs))
                        Text("Добавить к текущему поиску")
                    }
                    OutlinedButton(
                        onClick = {
                            selectedTagAction = null
                            showInfoSheet = false
                            onClose()
                            onAddTag(tag, true)
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(MdSpacing.xs))
                        Text("Исключить (-$tag)")
                    }
                    OutlinedButton(
                        onClick = {
                            selectedTagAction = null
                            onBlacklistTag(tag)
                        },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(MdSpacing.xs))
                        Text("В чёрный список навсегда")
                    }
                    TextButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(tag))
                            onShowMessage("Тег скопирован")
                            selectedTagAction = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Скопировать название")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTagAction = null }) {
                    Text("Закрыть")
                }
            }
        )
    }
}

@Composable
private fun MetaPill(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

private data class ComicTileSpec(
    val topPx: Int,
    val heightPx: Int
)

private const val MAX_COMIC_RAM_CACHE_BYTES = 500L * 1024L * 1024L // 500 MB hard ceiling

private class ComicRegionSession(
    private val decoder: BitmapRegionDecoder,
    private val tilesDir: File,
    val imageWidth: Int,
    val imageHeight: Int,
    val sampleSize: Int,
    val tiles: List<ComicTileSpec>,
    val ramCacheBudgetBytes: Long
) {
    private val lock = Any()
    private var recycled = false
    private val tileCache = object : LruCache<Int, Bitmap>(
        (ramCacheBudgetBytes / 1024L).toInt().coerceAtLeast(32 * 1024)
    ) {
        override fun sizeOf(key: Int, value: Bitmap): Int = value.byteCount / 1024
    }

    val fitsEntireStoryInRam: Boolean
        get() {
            val decodedW = (imageWidth / sampleSize).coerceAtLeast(1)
            val decodedH = (imageHeight / sampleSize).coerceAtLeast(1)
            return decodedW.toLong() * decodedH.toLong() * 2L <= ramCacheBudgetBytes
        }

    fun getCachedTile(index: Int): Bitmap? = synchronized(lock) {
        tileCache.get(index)?.takeUnless { it.isRecycled }
    }

    fun decodeTile(index: Int): Bitmap? {
        val spec = tiles.getOrNull(index) ?: return null
        getCachedTile(index)?.let { return it }

        // Fast path: load previously sliced JPEG tile from disk (~3-5 ms even for 65000px PNGs)
        val diskTile = File(tilesDir, "t_${index}.jpg")
        if (diskTile.exists() && diskTile.length() > 0L) {
            val fastBmp = try {
                BitmapFactory.decodeFile(
                    diskTile.absolutePath,
                    BitmapFactory.Options().apply {
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                )
            } catch (_: OutOfMemoryError) {
                synchronized(lock) { tileCache.trimToSize(tileCache.maxSize() / 2) }
                null
            } catch (_: Throwable) {
                null
            }
            if (fastBmp != null) {
                synchronized(lock) {
                    if (recycled) return null
                    tileCache.put(index, fastBmp)
                }
                return fastBmp
            }
        }

        val rect = Rect(0, spec.topPx, imageWidth, (spec.topPx + spec.heightPx).coerceAtMost(imageHeight))
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }

        val decoded = synchronized(lock) {
            if (recycled) return@synchronized null
            tileCache.get(index)?.takeUnless { it.isRecycled }?.let { return@synchronized it }
            try {
                decoder.decodeRegion(rect, options)?.also { bmp ->
                    tileCache.put(index, bmp)
                }
            } catch (_: OutOfMemoryError) {
                tileCache.trimToSize(tileCache.maxSize() / 2)
                null
            } catch (_: Throwable) {
                null
            }
        } ?: return null

        // Persist decoded tile to disk cache so future reopens are instant
        runCatching {
            if (!tilesDir.exists()) tilesDir.mkdirs()
            val tmp = File(tilesDir, "t_${index}.tmp")
            FileOutputStream(tmp).use { out ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            if (!tmp.renameTo(diskTile)) {
                tmp.copyTo(diskTile, overwrite = true)
                tmp.delete()
            }
        }

        return decoded
    }

    fun release() {
        synchronized(lock) {
            if (!recycled) {
                recycled = true
                tileCache.evictAll()
                runCatching { decoder.recycle() }
            }
        }
    }
}

private sealed interface ComicLoadState {
    data class Downloading(val progress: Float?) : ComicLoadState
    data class Ready(val session: ComicRegionSession) : ComicLoadState
    data object FallbackFullWidth : ComicLoadState
    data class Error(val message: String) : ComicLoadState
}

/**
 * Full-width tiled vertical reader for ultra-tall story/comic strips
 * (e.g. 1450x15900 or 1450x65000) using BitmapRegionDecoder + RGB_565 +
 * per-tile disk cache + prioritized prefetch queue + bookmarks.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TallComicImagePage(
    post: Rule34Post,
    showChrome: Boolean,
    bookmark: ComicBookmark?,
    onPositionChanged: (ComicBookmark) -> Unit,
    onToggleChrome: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.roundToPx() }
        .coerceAtLeast(720)

    var loadState by remember(post.id) { mutableStateOf<ComicLoadState>(ComicLoadState.Downloading(null)) }
    var retryKey by remember(post.id) { mutableLongStateOf(0L) }
    var scale by remember(post.id) { mutableFloatStateOf(1f) }
    var offset by remember(post.id) { mutableStateOf(Offset.Zero) }
    var jumpBannerDismissed by remember(post.id) { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "comicZoomScale"
    )

    val currentSession = (loadState as? ComicLoadState.Ready)?.session
    DisposableEffect(currentSession) {
        onDispose {
            currentSession?.release()
        }
    }

    LaunchedEffect(post.id, retryKey, screenWidthPx) {
        loadState = ComicLoadState.Downloading(null)
        val url = post.fileUrl.ifBlank { post.sampleUrl.ifBlank { post.previewUrl } }
        if (url.isBlank()) {
            loadState = ComicLoadState.Error("Нет ссылки на изображение")
            return@LaunchedEffect
        }

        val okHttp = (context.applicationContext as ExpruleApplication).sharedOkHttpClient
        val comicsDir = File(context.cacheDir, "viewer_comics").apply { mkdirs() }
        val localFile = File(comicsDir, "comic_${post.id}.${post.fileExtension}")
        val tilesDir = File(comicsDir, "tiles_${post.id}")

        val downloadResult = withContext(Dispatchers.IO) {
            runCatching {
                trimComicCache(comicsDir, maxBytes = 250L * 1024L * 1024L, keepFile = localFile)
                if (!localFile.exists() || localFile.length() == 0L) {
                    val tempFile = File(comicsDir, "${localFile.name}.tmp")
                    val req = Request.Builder().url(url).get().build()
                    okHttp.newCall(req).execute().use { response ->
                        if (!response.isSuccessful) error("HTTP ${response.code}")
                        val body = response.body
                        val total = body.contentLength()
                        var written = 0L
                        var lastReported = -1
                        FileOutputStream(tempFile).use { out ->
                            val buf = ByteArray(16 * 1024)
                            body.byteStream().use { input ->
                                var read: Int
                                while (input.read(buf).also { read = it } != -1) {
                                    out.write(buf, 0, read)
                                    written += read
                                    if (total > 0L) {
                                        val pct = ((written * 100L) / total).toInt().coerceIn(0, 100)
                                        if (pct != lastReported && (pct % 3 == 0 || pct == 100)) {
                                            lastReported = pct
                                            val frac = written.toFloat() / total.toFloat()
                                            withContext(Dispatchers.Main) {
                                                loadState = ComicLoadState.Downloading(frac)
                                            }
                                        }
                                    }
                                }
                            }
                            out.flush()
                        }
                    }
                    if (localFile.exists()) localFile.delete()
                    if (!tempFile.renameTo(localFile)) {
                        tempFile.copyTo(localFile, overwrite = true)
                        tempFile.delete()
                    }
                    // New file downloaded — clear any stale tiles
                    tilesDir.deleteRecursively()
                }
                localFile
            }
        }

        val file = downloadResult.getOrElse {
            loadState = ComicLoadState.FallbackFullWidth
            return@LaunchedEffect
        }

        val session = withContext(Dispatchers.IO) {
            runCatching {
                val decoder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    BitmapRegionDecoder.newInstance(file.absolutePath)
                } else {
                    @Suppress("DEPRECATION")
                    BitmapRegionDecoder.newInstance(file.absolutePath, false)
                }

                val imgW = decoder.width
                val imgH = decoder.height
                if (imgW <= 0 || imgH <= 0) {
                    decoder.recycle()
                    return@runCatching null
                }

                // Keep decoded tile width matched to screen width for sharp text & fast decode
                val targetDecodeWidth = screenWidthPx.coerceAtLeast(1080)
                var sampleSize = 1
                while (imgW / (sampleSize * 2) >= targetDecodeWidth) {
                    sampleSize *= 2
                }

                // Smaller tiles decode much faster and avoid long black pauses while scrolling
                val tileHeightSrc = (imgW * 0.8f).toInt().coerceIn(640, 1200)
                val tiles = buildList {
                    var y = 0
                    while (y < imgH) {
                        val h = minOf(tileHeightSrc, imgH - y)
                        add(ComicTileSpec(topPx = y, heightPx = h))
                        y += h
                    }
                }
                // Size RAM cache to fit the entire story in memory, capped at 500 MB
                val decodedW = (imgW / sampleSize).coerceAtLeast(1)
                val decodedH = (imgH / sampleSize).coerceAtLeast(1)
                val estimatedFullBytes = decodedW.toLong() * decodedH.toLong() * 2L
                val cacheBudgetBytes = (estimatedFullBytes + 4L * 1024L * 1024L)
                    .coerceIn(32L * 1024L * 1024L, MAX_COMIC_RAM_CACHE_BYTES)

                val created = ComicRegionSession(
                    decoder = decoder,
                    tilesDir = tilesDir,
                    imageWidth = imgW,
                    imageHeight = imgH,
                    sampleSize = sampleSize,
                    tiles = tiles,
                    ramCacheBudgetBytes = cacheBudgetBytes
                )
                // Immediately warm the first two visible tiles so frame 0 renders right away
                created.decodeTile(0)
                if (tiles.size > 1) created.decodeTile(1)
                created
            }.getOrNull()
        }

        loadState = if (session != null) {
            ComicLoadState.Ready(session)
        } else {
            ComicLoadState.FallbackFullWidth
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(post.id) {
                detectTapGestures(
                    onTap = { onToggleChrome() },
                    onDoubleTap = {
                        if (scale > 1.15f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.2f
                        }
                    }
                )
            }
            .pointerInput(post.id) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        if (pointerCount >= 2 || scale > 1.02f) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroidSize = event.calculateCentroidSize(useCurrent = false)
                            if (pointerCount >= 2 || (scale > 1.02f && abs(panChange.x) + abs(panChange.y) > 0f)) {
                                val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                                scale = nextScale
                                if (nextScale <= 1.02f) {
                                    offset = Offset.Zero
                                } else {
                                    val maxX = (size.width * (nextScale - 1f)) / 2f
                                    val maxY = (size.height * (nextScale - 1f)) / 2f
                                    offset = Offset(
                                        x = (offset.x + panChange.x).coerceIn(-maxX, maxX),
                                        y = (offset.y + panChange.y).coerceIn(-maxY, maxY)
                                    )
                                }
                                if (pointerCount >= 2 || centroidSize > 0f || scale > 1.02f) {
                                    event.changes.forEach { change ->
                                        if (change.positionChanged()) change.consume()
                                    }
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        when (val s = loadState) {
            is ComicLoadState.Downloading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
                ) {
                    if (s.progress != null) {
                        CircularProgressIndicator(
                            progress = { s.progress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Открываем историю… ${(s.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    } else {
                        ContainedLoadingIndicator()
                        Text(
                            text = "Загружаем оригинал (${post.width}×${post.height})…",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            is ComicLoadState.Ready -> {
                val session = s.session
                val tileBitmaps = remember(session) {
                    mutableStateMapOf<Int, Bitmap>().apply {
                        session.getCachedTile(0)?.let { put(0, it) }
                        session.getCachedTile(1)?.let { put(1, it) }
                    }
                }

                // Track current visible tile indices cleanly
                var visibleIndices by remember(session) { mutableStateOf(listOf(0, 1).filter { it < session.tiles.size }) }
                LaunchedEffect(listState, session) {
                    snapshotFlow {
                        listState.layoutInfo.visibleItemsInfo.map { it.index }
                    }.collect { indices ->
                        if (indices.isNotEmpty()) {
                            visibleIndices = indices
                        }
                    }
                }

                // Single prioritized decode + full-story prefetch worker:
                // 1. Currently visible tiles first (closest to viewport center)
                // 2. Forward tiles all the way to end (if full story fits in <= 500 MB budget)
                // 3. Earlier tiles back to top so jumping anywhere in the story is instantaneous
                LaunchedEffect(session) {
                    val fullPreload = session.fitsEntireStoryInRam
                    while (true) {
                        val visible = visibleIndices
                        val firstVis = visible.firstOrNull() ?: 0
                        val lastVis = visible.lastOrNull() ?: firstVis
                        val center = (firstVis + lastVis) / 2

                        val priority = buildList {
                            addAll(visible.sortedBy { abs(it - center) })
                            if (fullPreload) {
                                for (idx in (lastVis + 1)..session.tiles.lastIndex) {
                                    add(idx)
                                }
                                for (idx in (firstVis - 1) downTo 0) {
                                    add(idx)
                                }
                            } else {
                                for (d in 1..10) {
                                    val next = lastVis + d
                                    if (next in session.tiles.indices) add(next)
                                }
                                for (d in 1..4) {
                                    val prev = firstVis - d
                                    if (prev in session.tiles.indices) add(prev)
                                }
                            }
                        }

                        var nextToDecode: Int? = null
                        for (idx in priority) {
                            if (tileBitmaps[idx] == null) {
                                val cached = session.getCachedTile(idx)
                                if (cached != null) {
                                    tileBitmaps[idx] = cached
                                } else if (nextToDecode == null) {
                                    nextToDecode = idx
                                }
                            }
                        }

                        // Only drop Compose references when the story exceeds the 500 MB RAM budget
                        if (!fullPreload) {
                            val keepMin = firstVis - 10
                            val keepMax = lastVis + 16
                            val staleKeys = tileBitmaps.keys.filter { it < keepMin || it > keepMax }
                            staleKeys.forEach { tileBitmaps.remove(it) }
                        }

                        if (nextToDecode != null) {
                            val targetIdx = nextToDecode
                            val bmp = withContext(Dispatchers.IO) {
                                session.decodeTile(targetIdx)
                            }
                            if (bmp != null && !bmp.isRecycled) {
                                tileBitmaps[targetIdx] = bmp
                            }
                        } else {
                            delay(120)
                        }
                    }
                }

                val progressPercent by remember(session) {
                    derivedStateOf {
                        val lastIdx = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                        if (session.tiles.isEmpty()) 0 else (((lastIdx + 1) * 100) / session.tiles.size).coerceIn(0, 100)
                    }
                }

                // Report current reading snapshot up to top-bar Bookmark button
                LaunchedEffect(listState, session, progressPercent) {
                    snapshotFlow {
                        Triple(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset, progressPercent)
                    }.collect { (tileIdx, scrollOff, pct) ->
                        onPositionChanged(
                            ComicBookmark(
                                postId = post.id,
                                tileIndex = tileIdx,
                                scrollOffsetPx = scrollOff,
                                progressPercent = pct,
                                totalTiles = session.tiles.size
                            )
                        )
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = animatedScale
                            scaleY = animatedScale
                            translationX = offset.x
                            translationY = offset.y
                        }
                ) {
                    itemsIndexed(
                        items = session.tiles,
                        key = { index, _ -> "${post.id}_tile_$index" }
                    ) { index, spec ->
                        val bmp = tileBitmaps[index] ?: session.getCachedTile(index)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(session.imageWidth.toFloat() / spec.heightPx.toFloat())
                                .background(Color(0xFF101010)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null && !bmp.isRecycled) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Фрагмент ${index + 1} поста #${post.id}",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Subtle reading progress pill when chrome is visible
                AnimatedVisibility(
                    visible = showChrome && session.tiles.size > 1,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 66.dp, end = MdSpacing.sm)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.62f)
                    ) {
                        Text(
                            text = "$progressPercent%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Jump-to-bookmark floating pill when a bookmark exists far from current scroll position
                val showJumpToBookmark = bookmark != null &&
                    !jumpBannerDismissed &&
                    bookmark.tileIndex in session.tiles.indices &&
                    abs(listState.firstVisibleItemIndex - bookmark.tileIndex) > 1

                AnimatedVisibility(
                    visible = showJumpToBookmark && showChrome,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 86.dp)
                ) {
                    if (bookmark != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.96f),
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 4.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        jumpBannerDismissed = true
                                        scope.launch {
                                            listState.scrollToItem(
                                                bookmark.tileIndex.coerceIn(0, session.tiles.lastIndex),
                                                bookmark.scrollOffsetPx.coerceAtLeast(0)
                                            )
                                        }
                                    },
                                    shape = CircleShape,
                                    color = Color.Transparent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = MdSpacing.sm, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Bookmark,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "К закладке • ${bookmark.progressPercent}%",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { jumpBannerDismissed = true },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Скрыть",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ComicLoadState.FallbackFullWidth -> {
                val url = post.fileUrl.ifBlank { post.sampleUrl.ifBlank { post.previewUrl } }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .graphicsLayer {
                            scaleX = animatedScale
                            scaleY = animatedScale
                            translationX = offset.x
                            translationY = offset.y
                        }
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(url)
                            .size(Size(screenWidthPx, Dimension.Undefined))
                            .crossfade(200)
                            .build(),
                        contentDescription = "Пост #${post.id}",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth(),
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(420.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ContainedLoadingIndicator()
                            }
                        },
                        error = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(420.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Не удалось загрузить изображение", color = Color.White.copy(alpha = 0.75f))
                            }
                        }
                    )
                }
            }

            is ComicLoadState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
                ) {
                    Icon(
                        Icons.Rounded.BrokenImage,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(s.message, color = Color.White.copy(alpha = 0.8f))
                    FilledTonalButton(
                        onClick = { retryKey++ },
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Повторить")
                    }
                }
            }
        }
    }
}

private fun trimComicCache(dir: File, maxBytes: Long, keepFile: File) {
    val entries = dir.listFiles()?.filter { it.absolutePath != keepFile.absolutePath && it.name != "tiles_${keepFile.nameWithoutExtension.removePrefix("comic_")}" } ?: return
    var total = entries.sumOf { f -> if (f.isFile) f.length() else f.walkTopDown().filter { it.isFile }.sumOf { it.length() } }
    if (total <= maxBytes) return
    entries.sortedBy { it.lastModified() }.forEach { f ->
        if (total <= maxBytes / 2) return
        val len = if (f.isFile) f.length() else f.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        val deleted = if (f.isFile) f.delete() else f.deleteRecursively()
        if (deleted) total -= len
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ZoomableImagePage(
    post: Rule34Post,
    preferOriginal: Boolean,
    onToggleChrome: () -> Unit
) {
    var scale by remember(post.id) { mutableFloatStateOf(1f) }
    var offset by remember(post.id) { mutableStateOf(Offset.Zero) }

    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "zoomScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(post.id) {
                detectTapGestures(
                    onTap = { onToggleChrome() },
                    onDoubleTap = {
                        if (scale > 1.15f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.6f
                        }
                    }
                )
            }
            .pointerInput(post.id) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        if (pointerCount >= 2 || scale > 1.02f) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val centroidSize = event.calculateCentroidSize(useCurrent = false)
                            if (pointerCount >= 2 || (scale > 1.02f && abs(panChange.x) + abs(panChange.y) > 0f)) {
                                val nextScale = (scale * zoomChange).coerceIn(1f, 5f)
                                scale = nextScale
                                if (nextScale <= 1.02f) {
                                    offset = Offset.Zero
                                } else {
                                    val maxX = (size.width * (nextScale - 1f)) / 2f
                                    val maxY = (size.height * (nextScale - 1f)) / 2f
                                    offset = Offset(
                                        x = (offset.x + panChange.x).coerceIn(-maxX, maxX),
                                        y = (offset.y + panChange.y).coerceIn(-maxY, maxY)
                                    )
                                }
                                if (pointerCount >= 2 || centroidSize > 0f || scale > 1.02f) {
                                    event.changes.forEach { change ->
                                        if (change.positionChanged()) change.consume()
                                    }
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val url = post.viewerImageUrl(preferOriginal)
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(url)
                .crossfade(250)
                .build(),
            contentDescription = "Пост #${post.id}",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = animatedScale
                    scaleY = animatedScale
                    translationX = offset.x
                    translationY = offset.y
                },
            loading = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ContainedLoadingIndicator()
                }
            },
            error = {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        Icon(
                            Icons.Rounded.BrokenImage,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text("Не удалось загрузить изображение", color = Color.White.copy(alpha = 0.75f))
                    }
                }
            }
        )
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VideoViewerPage(
    post: Rule34Post,
    isActivePage: Boolean,
    showChrome: Boolean,
    autoPlay: Boolean,
    mutedByDefault: Boolean,
    onToggleChrome: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isMuted by remember(post.id) { mutableStateOf(mutedByDefault) }
    var isPlaying by remember(post.id) { mutableStateOf(autoPlay) }
    var isBuffering by remember(post.id) { mutableStateOf(true) }
    var hasError by remember(post.id) { mutableStateOf(false) }
    var isLooping by remember(post.id) { mutableStateOf(true) }
    var playbackSpeed by remember(post.id) { mutableFloatStateOf(1f) }

    var positionMs by remember(post.id) { mutableLongStateOf(0L) }
    var durationMs by remember(post.id) { mutableLongStateOf(0L) }
    var isScrubbing by remember(post.id) { mutableStateOf(false) }
    var scrubPositionMs by remember(post.id) { mutableFloatStateOf(0f) }

    var seekFeedback by remember(post.id) { mutableStateOf<String?>(null) }

    val exoPlayer = remember(post.id) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(Rule34ApiClient.USER_AGENT)
            .setDefaultRequestProperties(mapOf("Referer" to "https://rule34.xxx/"))
            .setAllowCrossProtocolRedirects(true)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(post.fileUrl))
                repeatMode = Player.REPEAT_MODE_ONE
                volume = if (mutedByDefault) 0f else 1f
                prepare()
            }
    }

    // Listen to player state changes
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    hasError = false
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                hasError = true
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Pause cleanly when app goes to background
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Poll progress smoothly
    LaunchedEffect(exoPlayer, isActivePage) {
        while (true) {
            if (!isScrubbing && isActivePage) {
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration
                if (dur > 0L) durationMs = dur
            }
            delay(150)
        }
    }

    LaunchedEffect(seekFeedback) {
        if (seekFeedback != null) {
            delay(650)
            seekFeedback = null
        }
    }

    LaunchedEffect(isActivePage, autoPlay) {
        if (isActivePage && autoPlay) {
            exoPlayer.play()
        } else {
            exoPlayer.pause()
        }
    }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(isLooping) {
        exoPlayer.repeatMode = if (isLooping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
    }

    fun seekBy(deltaMs: Long) {
        val maxPos = if (durationMs > 0L) durationMs else Long.MAX_VALUE
        val target = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, maxPos)
        exoPlayer.seekTo(target)
        positionMs = target
        seekFeedback = if (deltaMs < 0) "${deltaMs / 1000}с" else "+${deltaMs / 1000}с"
    }

    fun togglePlayPause() {
        if (exoPlayer.playbackState == Player.STATE_ENDED) {
            exoPlayer.seekTo(0L)
            exoPlayer.play()
        } else if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            exoPlayer.play()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(post.id) {
                detectTapGestures(
                    onTap = { onToggleChrome() },
                    onDoubleTap = { tapOffset ->
                        val third = size.width / 3f
                        when {
                            tapOffset.x < third -> seekBy(-5_000L)
                            tapOffset.x > third * 2f -> seekBy(5_000L)
                            else -> togglePlayPause()
                        }
                    }
                )
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Buffering or Error indicator
        when {
            hasError -> {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(
                        modifier = Modifier.padding(MdSpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
                    ) {
                        Icon(
                            Icons.Rounded.BrokenImage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Не удалось воспроизвести видео",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FilledTonalButton(
                            onClick = {
                                hasError = false
                                isBuffering = true
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            shape = CircleShape
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Повторить")
                        }
                    }
                }
            }

            isBuffering -> {
                ContainedLoadingIndicator(modifier = Modifier.align(Alignment.Center))
            }

            showChrome || !isPlaying -> {
                val playShape = if (isPlaying) CircleShape else MaterialShapes.Cookie9Sided.toShape()
                Surface(
                    onClick = { togglePlayPause() },
                    shape = playShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Пауза" else "Воспроизвести",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }

        // Double-tap seek feedback pill
        AnimatedVisibility(
            visible = seekFeedback != null,
            enter = fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.85f),
            exit = fadeOut() + androidx.compose.animation.scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 72.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.94f)
            ) {
                Text(
                    text = seekFeedback.orEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = MdSpacing.md, vertical = MdSpacing.xs)
                )
            }
        }

        // Custom Material 3 Expressive Video Control Pill (cleanly above bottom toolbar)
        AnimatedVisibility(
            visible = showChrome && !hasError,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = MdSpacing.md, end = MdSpacing.md, bottom = 84.dp)
        ) {
            val safeDuration = durationMs.coerceAtLeast(1L).toFloat()
            val sliderValue = if (isScrubbing) scrubPositionMs else positionMs.toFloat().coerceIn(0f, safeDuration)

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .widthIn(max = ViewerFloatingBarWidth)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = MdSpacing.md, vertical = MdSpacing.xs)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        Text(
                            text = formatMediaTime(sliderValue.toLong()),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Slider(
                            value = sliderValue,
                            onValueChange = { newVal ->
                                isScrubbing = true
                                scrubPositionMs = newVal
                            },
                            onValueChangeFinished = {
                                exoPlayer.seekTo(scrubPositionMs.toLong())
                                positionMs = scrubPositionMs.toLong()
                                isScrubbing = false
                            },
                            valueRange = 0f..safeDuration,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatMediaTime(durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = { seekBy(-5_000L) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Replay5,
                                    contentDescription = "Назад 5 сек",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { togglePlayPause() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Пауза / Воспроизвести",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            IconButton(
                                onClick = { seekBy(5_000L) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Forward5,
                                    contentDescription = "Вперёд 5 сек",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                        ) {
                            // Playback speed cycle pill
                            Surface(
                                onClick = {
                                    playbackSpeed = when (playbackSpeed) {
                                        0.5f -> 1f
                                        1f -> 1.5f
                                        1.5f -> 2f
                                        else -> 0.5f
                                    }
                                },
                                shape = CircleShape,
                                color = if (playbackSpeed != 1f) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Speed,
                                        contentDescription = "Скорость",
                                        tint = if (playbackSpeed != 1f) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (playbackSpeed % 1f == 0f) "${playbackSpeed.toInt()}×" else "${playbackSpeed}×",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (playbackSpeed != 1f) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Loop toggle
                            IconButton(
                                onClick = { isLooping = !isLooping },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLooping) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = "Повтор",
                                    tint = if (isLooping) {
                                        MaterialTheme.colorScheme.primary
                                    } else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Mute / Unmute
                            IconButton(
                                onClick = { isMuted = !isMuted },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isMuted) {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    },
                                    contentDescription = "Звук",
                                    tint = if (isMuted) {
                                        MaterialTheme.colorScheme.error
                                    } else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMediaTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format("%d:%02d", mins, secs)
}
