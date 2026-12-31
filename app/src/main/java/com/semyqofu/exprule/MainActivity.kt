package com.semyqofu.exprule

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.semyqofu.exprule.ui.AppTab
import com.semyqofu.exprule.ui.ExpruleUiState
import com.semyqofu.exprule.ui.ExpruleViewModel
import com.semyqofu.exprule.ui.UiEvent
import com.semyqofu.exprule.ui.ViewerSource
import com.semyqofu.exprule.ui.components.ExpruleMascotLogo
import com.semyqofu.exprule.ui.components.ExpressiveFloatingNavBar
import com.semyqofu.exprule.ui.components.FloatingNavItem
import com.semyqofu.exprule.ui.screens.ApiAuthScreen
import com.semyqofu.exprule.ui.screens.ExploreSearchScreen
import com.semyqofu.exprule.ui.screens.FavoritesScreen
import com.semyqofu.exprule.ui.screens.FeedScreen
import com.semyqofu.exprule.ui.screens.FullscreenViewerScreen
import com.semyqofu.exprule.ui.screens.OnboardingScreen
import com.semyqofu.exprule.ui.screens.SettingsScreen
import com.semyqofu.exprule.ui.theme.ExpruleTheme
import com.semyqofu.exprule.ui.theme.MdSpacing

class MainActivity : AppCompatActivity() {

    private val viewModel: ExpruleViewModel by viewModels()
    private val selectedLanguageTag = mutableStateOf("")

    private fun currentAppLanguageTag(): String =
        AppCompatDelegate.getApplicationLocales().toLanguageTags().substringBefore('-')

    private fun changeAppLanguage(tag: String) {
        if (selectedLanguageTag.value.equals(tag, ignoreCase = true)) return
        selectedLanguageTag.value = tag
        val nextLocales = if (tag.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(tag)
        }
        AppCompatDelegate.setApplicationLocales(nextLocales)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        selectedLanguageTag.value = currentAppLanguageTag()
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedLanguageTag.value = currentAppLanguageTag()
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val windowSizeClass = calculateWindowSizeClass(this)

            LaunchedEffect(state.settings.flagSecureEnabled) {
                if (state.settings.flagSecureEnabled) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            ExpruleTheme(
                themeMode = state.settings.themeMode,
                dynamicColor = state.settings.dynamicColor,
                palette = state.settings.palette,
                amoledDark = state.settings.amoledDark,
                forceDarkSystemBars = state.viewerSession != null
            ) {
                ExpruleAppRoot(
                    state = state,
                    widthSizeClass = windowSizeClass.widthSizeClass,
                    currentLanguageTag = selectedLanguageTag.value,
                    onChangeLanguage = ::changeAppLanguage,
                    viewModel = viewModel
                )
            }
        }
    }
}

private val PrimaryDestinations = listOf(
    FloatingNavItem(AppTab.FEED, Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    FloatingNavItem(AppTab.EXPLORE, Icons.Rounded.Explore, Icons.Outlined.Explore),
    FloatingNavItem(AppTab.FAVORITES, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    FloatingNavItem(AppTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
private fun ExpruleAppRoot(
    state: ExpruleUiState,
    widthSizeClass: WindowWidthSizeClass,
    currentLanguageTag: String,
    onChangeLanguage: (String) -> Unit,
    viewModel: ExpruleViewModel
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.openUri != null) context.getString(R.string.action_open) else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.openUri != null) {
                        runCatching {
                            val openIntent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(event.openUri, event.mimeType ?: "image/*")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(openIntent)
                        }
                    }
                }

                is UiEvent.ShareFile -> {
                    runCatching {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = event.mimeType
                            putExtra(Intent.EXTRA_STREAM, event.uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(
                            Intent.createChooser(shareIntent, context.getString(R.string.share_post_chooser, event.postId))
                        )
                    }
                }
            }
        }
    }

    val useRail = widthSizeClass != WindowWidthSizeClass.Compact
    val adaptiveColumnBoost = when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> 0
        WindowWidthSizeClass.Medium -> 1
        else -> 2
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Main Edge-to-Edge Content Area (scrolls smoothly behind the floating nav pill)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        header = {
                            ExpruleMascotLogo(
                                size = 44.dp,
                                modifier = Modifier.padding(top = MdSpacing.sm, bottom = MdSpacing.sm)
                            )
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        PrimaryDestinations.forEach { dest ->
                            val selected = state.selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    RailTabIcon(
                                        dest = dest,
                                        selected = selected,
                                        favoritesCount = state.favorites.size
                                    )
                                },
                                label = { Text(stringResource(dest.tab.labelRes)) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                AnimatedContent(
                    targetState = state.selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "mainTabTransition"
                ) { tab ->
                    when (tab) {
                        AppTab.FEED -> FeedScreen(
                            state = state,
                            adaptiveColumnBoost = adaptiveColumnBoost,
                            hasFloatingBottomBar = !useRail,
                            onOpenSearchTab = { viewModel.selectTab(AppTab.EXPLORE) },
                            onOpenAuth = { viewModel.openAuthScreen() },
                            onRefresh = { viewModel.loadFeed(reset = true, isPullRefresh = true) },
                            onLoadMore = { viewModel.loadFeed(reset = false) },
                            onPostClick = { index -> viewModel.openViewer(ViewerSource.FEED, index) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onSelectSort = { viewModel.setSort(it) },
                            onSelectRating = { viewModel.setRatingFilter(it) },
                            onSelectMedia = { viewModel.setMediaFilter(it) },
                            onRemoveTag = { viewModel.removeActiveTag(it) },
                            onToggleTagNegation = { viewModel.toggleTagNegation(it) },
                            onClearTags = { viewModel.clearAllTags() },
                            onSaveCollection = { viewModel.saveCurrentQueryAsCollection(it) },
                            onTogglePrivacyBlur = { viewModel.togglePrivacyBlur() },
                            onToggleStaggeredGrid = {
                                viewModel.updateSettings { s -> s.copy(staggeredGrid = !s.staggeredGrid) }
                            },
                            onLuckyClick = { viewModel.triggerLuckyPost() }
                        )

                        AppTab.EXPLORE -> ExploreSearchScreen(
                            state = state,
                            onSearchInputChange = { viewModel.updateSearchInput(it) },
                            onSubmitSearch = { viewModel.applySearchString(it, switchToFeed = true) },
                            onAddTag = { tag, exclude ->
                                viewModel.addTagToQuery(tag, exclude = exclude, switchToFeed = false)
                            },
                            onRemoveActiveTag = { viewModel.removeActiveTag(it) },
                            onToggleActiveTagNegation = { viewModel.toggleTagNegation(it) },
                            onApplyCollection = { col -> viewModel.applySearchString(col.tags, switchToFeed = true) },
                            onDeleteCollection = { viewModel.deleteCollection(it) },
                            onApplyHistory = { viewModel.applySearchString(it, switchToFeed = true) },
                            onRemoveHistory = { viewModel.removeHistoryItem(it) },
                            onClearHistory = { viewModel.clearSearchHistory() }
                        )

                        AppTab.FAVORITES -> FavoritesScreen(
                            state = state,
                            adaptiveColumnBoost = adaptiveColumnBoost,
                            onQueryChange = { viewModel.updateFavoritesQuery(it) },
                            onToggleSort = { viewModel.toggleFavoritesSort() },
                            onPostClick = { index -> viewModel.openViewer(ViewerSource.FAVORITES, index) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) }
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            state = state,
                            currentLanguageTag = currentLanguageTag,
                            onChangeLanguage = onChangeLanguage,
                            onOpenAuth = { viewModel.openAuthScreen() },
                            onLogout = { viewModel.logoutApi() },
                            onToggleSource = { viewModel.toggleSource(it) },
                            onConfirmNsfwAndEnableSource = { viewModel.confirmNsfwAndEnableSource(it) },
                            onSaveGelbooruCredentials = { uid, key -> viewModel.saveGelbooruCredentials(uid, key) },
                            onUpdateSettings = { viewModel.updateSettings(it) },
                            onAddBlacklistTag = { viewModel.addBlacklistTag(it) },
                            onRemoveBlacklistTag = { viewModel.removeBlacklistTag(it) },
                            onClearCache = { viewModel.clearImageCache() }
                        )
                    }
                }
            }

            // Material 3 Expressive Floating Navigation Bar (Compact screens)
            AnimatedVisibility(
                visible = !useRail && state.viewerSession == null && !state.showAuthScreen && !state.showOnboarding,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = MdSpacing.md, vertical = MdSpacing.sm)
            ) {
                ExpressiveFloatingNavBar(
                    items = PrimaryDestinations,
                    selectedTab = state.selectedTab,
                    favoritesCount = state.favorites.size,
                    onSelectTab = { viewModel.selectTab(it) }
                )
            }

            // Fullscreen Media Viewer Overlay
            val viewerSession = state.viewerSession
            AnimatedVisibility(
                visible = viewerSession != null,
                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                exit = fadeOut() + scaleOut(targetScale = 0.94f)
            ) {
                if (viewerSession != null) {
                    val livePosts = when (viewerSession.source) {
                        ViewerSource.FEED -> state.posts
                        ViewerSource.FAVORITES -> viewerSession.snapshotPosts
                    }
                    FullscreenViewerScreen(
                        posts = livePosts,
                        initialIndex = viewerSession.initialIndex,
                        favoriteIds = state.favoriteIds,
                        downloadedIds = state.downloadedIds,
                        comicBookmarks = state.comicBookmarks,
                        downloadProgress = state.downloadProgress,
                        isPreparingShare = state.isPreparingShare,
                        commentsByPost = state.commentsByPost,
                        loadingCommentsPostId = state.loadingCommentsPostId,
                        settings = state.settings,
                        onClose = { viewModel.closeViewer() },
                        onLoadMore = {
                            if (viewerSession.source == ViewerSource.FEED) {
                                viewModel.loadFeed(reset = false)
                            }
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onSaveComicBookmark = { viewModel.saveComicBookmark(it) },
                        onRemoveComicBookmark = { viewModel.removeComicBookmark(it) },
                        onDownload = { viewModel.downloadPost(it) },
                        onShareMedia = { viewModel.sharePostMedia(it) },
                        onLoadComments = { viewModel.loadCommentsForPost(it) },
                        onSearchTag = { viewModel.searchSingleTag(it) },
                        onAddTag = { tag, exclude -> viewModel.addTagToQuery(tag, exclude, switchToFeed = true) },
                        onBlacklistTag = { viewModel.addBlacklistTag(it) },
                        onShowMessage = { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            // First-run Feed Setup Onboarding Screen
            AnimatedVisibility(
                visible = state.showOnboarding,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                OnboardingScreen(
                    initialNsfwConfirmed = state.settings.nsfwConfirmed,
                    hasRule34Keys = state.credentials.isConfigured,
                    hasGelbooruKeys = state.gelbooruCredentials.isConfigured,
                    onComplete = { sources, confirmed ->
                        viewModel.completeOnboarding(sources, confirmed)
                    },
                    onOpenRule34Auth = { sources, confirmed ->
                        viewModel.openRule34AuthFromOnboarding(sources, confirmed)
                    }
                )
            }

            // API Authentication Overlay Screen
            AnimatedVisibility(
                visible = state.showAuthScreen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ApiAuthScreen(
                    existingCredentials = state.credentials,
                    isValidating = state.authValidating,
                    errorMessage = state.authError,
                    canClose = state.credentials.isConfigured || state.posts.isNotEmpty() || state.favorites.isNotEmpty(),
                    onAuthenticate = { userId, apiKey -> viewModel.authenticateWithApi(userId, apiKey) },
                    onSkipOrClose = { viewModel.dismissAuthScreen(continueWithoutAuth = true) }
                )
            }

            // Global SnackbarHost floating cleanly above the floating nav bar & viewer toolbar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (viewerSession != null) 92.dp else 88.dp)
            )
        }
    }
}

@Composable
private fun RailTabIcon(
    dest: FloatingNavItem,
    selected: Boolean,
    favoritesCount: Int
) {
    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
    val tabLabel = stringResource(dest.tab.labelRes)
    if (dest.tab == AppTab.FAVORITES && favoritesCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (favoritesCount > 99) "99+" else favoritesCount.toString())
                }
            }
        ) {
            Icon(iconVector, contentDescription = tabLabel)
        }
    } else {
        Icon(iconVector, contentDescription = tabLabel)
    }
}
