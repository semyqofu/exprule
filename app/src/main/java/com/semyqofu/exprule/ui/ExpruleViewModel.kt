package com.semyqofu.exprule.ui

import android.app.Application
import android.content.res.Configuration
import android.net.Uri
import android.os.LocaleList
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.Coil
import com.semyqofu.exprule.ExpruleApplication
import com.semyqofu.exprule.R
import com.semyqofu.exprule.data.download.DownloadOutcome
import com.semyqofu.exprule.data.download.MediaDownloader
import com.semyqofu.exprule.data.local.ExpruleStorage
import com.semyqofu.exprule.data.model.ApiCredentials
import com.semyqofu.exprule.data.model.AppSettings
import com.semyqofu.exprule.data.model.ComicBookmark
import com.semyqofu.exprule.data.model.ContentSource
import com.semyqofu.exprule.data.model.FeedSort
import com.semyqofu.exprule.data.model.MediaFilter
import com.semyqofu.exprule.data.model.RatingFilter
import com.semyqofu.exprule.data.model.Rule34Comment
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.data.model.SavedCollection
import com.semyqofu.exprule.data.model.TagSuggestion
import com.semyqofu.exprule.data.remote.MultiSourceApiClient
import com.semyqofu.exprule.data.remote.Rule34ApiClient
import com.semyqofu.exprule.data.remote.Rule34AuthException
import com.semyqofu.exprule.data.remote.SourceQuery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class AppTab(@StringRes val labelRes: Int) {
    FEED(R.string.tab_feed),
    EXPLORE(R.string.tab_explore),
    FAVORITES(R.string.tab_favorites),
    SETTINGS(R.string.tab_settings)
}

enum class ViewerSource {
    FEED,
    FAVORITES
}

data class ViewerSession(
    val source: ViewerSource,
    val initialIndex: Int,
    val snapshotPosts: List<Rule34Post>
)

sealed interface UiEvent {
    data class Snackbar(val message: String, val openUri: Uri? = null, val mimeType: String? = null) : UiEvent
    data class ShareFile(val uri: Uri, val mimeType: String, val postId: Long) : UiEvent
}

data class ExpruleUiState(
    val selectedTab: AppTab = AppTab.FEED,
    val credentials: ApiCredentials = ApiCredentials(),
    val gelbooruCredentials: ApiCredentials = ApiCredentials(),
    val showOnboarding: Boolean = false,
    val showAuthScreen: Boolean = false,
    val authValidating: Boolean = false,
    val authError: String? = null,

    // Feed state
    val posts: List<Rule34Post> = emptyList(),
    val currentPage: Int = 0,
    val feedResetToken: Int = 0,
    val isLoadingFeed: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val feedError: String? = null,
    val feedRequiresAuth: Boolean = false,

    // Active query & filters
    val activeTags: List<String> = emptyList(),
    val sort: FeedSort = FeedSort.NEWEST,
    val ratingFilter: RatingFilter = RatingFilter.ALL,
    val mediaFilter: MediaFilter = MediaFilter.ALL,

    // Search & Explore
    val searchInput: String = "",
    val suggestions: List<TagSuggestion> = emptyList(),
    val isSearchingTags: Boolean = false,
    val searchHistory: List<String> = emptyList(),
    val collections: List<SavedCollection> = emptyList(),

    // Favorites
    val favorites: List<Rule34Post> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val favoritesQuery: String = "",
    val favoritesSortByScore: Boolean = false,
    val comicBookmarks: Map<Long, ComicBookmark> = emptyMap(),

    // Viewer
    val viewerSession: ViewerSession? = null,
    val commentsByPost: Map<Long, List<Rule34Comment>> = emptyMap(),
    val loadingCommentsPostId: Long? = null,

    // Downloads
    val downloadProgress: Map<Long, Float> = emptyMap(),
    val downloadedIds: Set<Long> = emptySet(),
    val isPreparingShare: Boolean = false,

    // Settings & Cache
    val settings: AppSettings = AppSettings(),
    val cacheSizeBytes: Long = 0L
) {
    val activeQueryDisplay: String
        get() = activeTags.joinToString(" ")

    val filteredFavorites: List<Rule34Post>
        get() {
            val q = favoritesQuery.trim().lowercase()
            val list = if (q.isBlank()) {
                favorites
            } else {
                favorites.filter { post ->
                    post.tags.lowercase().contains(q) || post.id.toString().contains(q)
                }
            }
            return if (favoritesSortByScore) list.sortedByDescending { it.score } else list
        }
}

class ExpruleViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ExpruleApplication
    private val storage = ExpruleStorage(application)
    private val api = Rule34ApiClient(
        okHttpClient = app.sharedOkHttpClient,
        errorMessage = { resId, args -> getStr(resId, *args) }
    )
    private val multiApi = MultiSourceApiClient(
        okHttpClient = app.sharedOkHttpClient,
        rule34Api = api
    )
    private val downloader = MediaDownloader(application, app.sharedOkHttpClient)

    private fun getStr(@StringRes id: Int, vararg args: Any): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        val res = if (!locales.isEmpty) {
            val cfg = Configuration(app.resources.configuration).apply {
                setLocales(LocaleList.forLanguageTags(locales.toLanguageTags()))
            }
            app.createConfigurationContext(cfg).resources
        } else {
            app.resources
        }
        return if (args.isEmpty()) res.getString(id) else res.getString(id, *args)
    }

    private val _uiState = MutableStateFlow(ExpruleUiState())
    val uiState: StateFlow<ExpruleUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var feedJob: Job? = null
    private var autocompleteJob: Job? = null

    init {
        val creds = storage.loadCredentials()
        val gelbooruCreds = storage.loadGelbooruCredentials()
        val favs = storage.loadFavorites()
        val collections = storage.loadCollections()
        val history = storage.loadSearchHistory()
        val downloaded = storage.loadDownloadedIds()
        val bookmarks = storage.loadComicBookmarks()
        val settings = storage.loadSettings()

        val activeSources = settings.enabledSources.mapNotNull { ContentSource.fromId(it) }
        val hasUsableSourceWithoutAuth = activeSources.any { !it.requiresAuth } ||
            (ContentSource.GELBOORU in activeSources && gelbooruCreds.isConfigured)
        val isReturningUser = settings.onboardingCompleted ||
            creds.isConfigured ||
            gelbooruCreds.isConfigured ||
            favs.isNotEmpty()

        _uiState.update {
            it.copy(
                credentials = creds,
                gelbooruCredentials = gelbooruCreds,
                showOnboarding = !isReturningUser,
                showAuthScreen = isReturningUser && !creds.isConfigured && !hasUsableSourceWithoutAuth,
                favorites = favs,
                favoriteIds = favs.map { p -> p.id }.toSet(),
                collections = collections,
                searchHistory = history,
                downloadedIds = downloaded,
                comicBookmarks = bookmarks,
                settings = settings
            )
        }
        refreshCacheSize()
        if (isReturningUser && (creds.isConfigured || hasUsableSourceWithoutAuth)) {
            loadFeed(reset = true)
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        if (tab == AppTab.SETTINGS) {
            refreshCacheSize()
        }
    }

    fun completeOnboarding(selectedSources: List<ContentSource>, nsfwConfirmed: Boolean) {
        val nextIds = selectedSources.map { it.id }.distinct().ifEmpty { listOf(ContentSource.ZEROCHAN.id) }
        val updatedSettings = _uiState.value.settings.copy(
            enabledSources = nextIds,
            nsfwConfirmed = _uiState.value.settings.nsfwConfirmed || nsfwConfirmed,
            onboardingCompleted = true
        )
        storage.saveSettings(updatedSettings)
        _uiState.update {
            it.copy(
                settings = updatedSettings,
                showOnboarding = false,
                showAuthScreen = false
            )
        }
        loadFeed(reset = true)
    }

    fun openRule34AuthFromOnboarding(selectedSources: List<ContentSource>, nsfwConfirmed: Boolean) {
        val nextIds = (selectedSources + ContentSource.RULE34).map { it.id }.distinct()
        val updatedSettings = _uiState.value.settings.copy(
            enabledSources = nextIds,
            nsfwConfirmed = _uiState.value.settings.nsfwConfirmed || nsfwConfirmed,
            onboardingCompleted = true
        )
        storage.saveSettings(updatedSettings)
        _uiState.update {
            it.copy(
                settings = updatedSettings,
                showOnboarding = false,
                showAuthScreen = true,
                authError = null
            )
        }
    }

    fun openAuthScreen() {
        _uiState.update { it.copy(showAuthScreen = true, authError = null) }
    }

    fun dismissAuthScreen(continueWithoutAuth: Boolean = false) {
        _uiState.update { it.copy(showAuthScreen = false, authError = null) }
        if (continueWithoutAuth && _uiState.value.posts.isEmpty()) {
            loadFeed(reset = true)
        }
    }

    fun authenticateWithApi(userId: String, apiKey: String) {
        val creds = ApiCredentials(userId = userId.trim(), apiKey = apiKey.trim())
        viewModelScope.launch {
            _uiState.update { it.copy(authValidating = true, authError = null) }
            val result = api.verifyCredentials(creds)
            result.fold(
                onSuccess = {
                    storage.saveCredentials(creds)
                    _uiState.update {
                        it.copy(
                            credentials = creds,
                            authValidating = false,
                            authError = null,
                            showAuthScreen = false,
                            feedRequiresAuth = false
                        )
                    }
                    _events.tryEmit(UiEvent.Snackbar(getStr(R.string.msg_api_connected)))
                    loadFeed(reset = true)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            authValidating = false,
                            authError = error.message ?: getStr(R.string.msg_api_verify_failed)
                        )
                    }
                }
            )
        }
    }

    fun saveGelbooruCredentials(userId: String, apiKey: String) {
        val creds = ApiCredentials(userId = userId.trim(), apiKey = apiKey.trim())
        if (creds.isConfigured) {
            storage.saveGelbooruCredentials(creds)
        } else {
            storage.clearGelbooruCredentials()
        }
        _uiState.update { it.copy(gelbooruCredentials = creds) }
        _events.tryEmit(
            UiEvent.Snackbar(
                getStr(if (creds.isConfigured) R.string.msg_gelbooru_saved else R.string.msg_gelbooru_cleared)
            )
        )
        if (ContentSource.GELBOORU.id in _uiState.value.settings.enabledSources) {
            loadFeed(reset = true)
        }
    }

    fun toggleSource(source: ContentSource) {
        val currentIds = _uiState.value.settings.enabledSources
        val alreadyEnabled = source.id in currentIds
        val nextIds = if (alreadyEnabled) {
            if (currentIds.size <= 1) {
                _events.tryEmit(UiEvent.Snackbar(getStr(R.string.msg_source_min_one)))
                return
            }
            currentIds.filterNot { it == source.id }
        } else {
            currentIds + source.id
        }
        updateSettings { it.copy(enabledSources = nextIds) }
        loadFeed(reset = true)
    }

    fun confirmNsfwAndEnableSource(source: ContentSource) {
        val currentIds = _uiState.value.settings.enabledSources
        val nextIds = if (source.id in currentIds) currentIds else currentIds + source.id
        updateSettings { it.copy(nsfwConfirmed = true, enabledSources = nextIds) }
        loadFeed(reset = true)
    }

    fun logoutApi() {
        storage.clearCredentials()
        val activeSources = _uiState.value.settings.enabledSources.mapNotNull { ContentSource.fromId(it) }
        val hasOtherSource = activeSources.any {
            it != ContentSource.RULE34 && (!it.requiresAuth || (it == ContentSource.GELBOORU && _uiState.value.gelbooruCredentials.isConfigured))
        }
        _uiState.update {
            it.copy(
                credentials = ApiCredentials(),
                posts = if (hasOtherSource) it.posts else emptyList(),
                showAuthScreen = !hasOtherSource,
                feedRequiresAuth = !hasOtherSource,
                authError = null
            )
        }
        _events.tryEmit(UiEvent.Snackbar(getStr(R.string.msg_api_logged_out)))
        if (hasOtherSource) {
            loadFeed(reset = true)
        }
    }

    private fun buildEffectiveQuery(state: ExpruleUiState): String {
        val tokens = mutableListOf<String>()
        tokens.addAll(state.activeTags.filter { it.isNotBlank() })

        if (state.ratingFilter.tagToken.isNotBlank() &&
            tokens.none { it.startsWith("rating:", ignoreCase = true) }
        ) {
            tokens.add(state.ratingFilter.tagToken)
        }

        if (state.mediaFilter.tagToken.isNotBlank()) {
            tokens.addAll(state.mediaFilter.tagToken.split(" ").filter { it.isNotBlank() })
        }

        if (state.sort.tagToken.isNotBlank() &&
            tokens.none { it.startsWith("sort:", ignoreCase = true) }
        ) {
            tokens.add(state.sort.tagToken)
        }

        // Apply user global blacklist unless tag is explicitly requested
        val explicitPositive = tokens.filter { !it.startsWith("-") }.map { it.lowercase() }.toSet()
        state.settings.blacklistTags.forEach { blocked ->
            val clean = blocked.trim().lowercase().removePrefix("-")
            if (clean.isNotBlank() && clean !in explicitPositive && "-$clean" !in tokens) {
                tokens.add("-$clean")
            }
        }

        return tokens.distinct().joinToString(" ")
    }

    fun loadFeed(reset: Boolean = true, isPullRefresh: Boolean = false) {
        val current = _uiState.value
        if (!reset && (current.isLoadingFeed || current.isLoadingMore || !current.hasMore)) return

        feedJob?.cancel()
        val nextPage = if (reset) 0 else current.currentPage + 1

        feedJob = viewModelScope.launch {
            _uiState.update {
                val isFilterReset = reset && !isPullRefresh
                it.copy(
                    posts = if (isFilterReset) emptyList() else it.posts,
                    currentPage = if (isFilterReset) 0 else it.currentPage,
                    feedResetToken = if (isFilterReset) it.feedResetToken + 1 else it.feedResetToken,
                    isLoadingFeed = isFilterReset,
                    isRefreshing = isPullRefresh,
                    isLoadingMore = !reset,
                    feedError = null,
                    feedRequiresAuth = false
                )
            }

            val snapshot = _uiState.value
            val sources = snapshot.settings.enabledSources
                .mapNotNull { ContentSource.fromId(it) }
                .ifEmpty { listOf(ContentSource.RULE34) }
            val perSourceLimit = if (sources.size == 1) 40 else (42 / sources.size).coerceIn(10, 24)
            val sourceQuery = SourceQuery(
                activeTags = snapshot.activeTags,
                sort = snapshot.sort,
                rating = snapshot.ratingFilter,
                media = snapshot.mediaFilter,
                blacklistTags = snapshot.settings.blacklistTags
            )

            try {
                val outcomes = coroutineScope {
                    sources.map { source ->
                        async {
                            source to runCatching {
                                multiApi.fetchFromSource(
                                    source = source,
                                    query = sourceQuery,
                                    page = nextPage,
                                    limit = perSourceLimit,
                                    rule34Credentials = snapshot.credentials,
                                    gelbooruCredentials = snapshot.gelbooruCredentials
                                )
                            }
                        }
                    }.awaitAll()
                }

                val successes = outcomes.mapNotNull { (_, res) -> res.getOrNull() }
                val failures = outcomes.mapNotNull { (src, res) -> res.exceptionOrNull()?.let { src to it } }

                if (successes.isEmpty() && failures.isNotEmpty()) {
                    val onlyAuthErrors = failures.all { it.second is Rule34AuthException }
                    val msg = if (failures.size == 1) {
                        failures.first().second.message ?: getStr(R.string.msg_feed_load_failed)
                    } else {
                        failures.joinToString("\n") { (src, err) ->
                            "${src.displayName}: ${err.message ?: getStr(R.string.msg_feed_load_failed)}"
                        }
                    }
                    _uiState.update {
                        it.copy(
                            isLoadingFeed = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            feedError = msg,
                            feedRequiresAuth = onlyAuthErrors && sources.all { s -> s == ContentSource.RULE34 }
                        )
                    }
                    return@launch
                }

                // Interleave results round-robin so mixed sources feel balanced in the feed
                val fetched = buildList {
                    val maxLen = successes.maxOfOrNull { it.size } ?: 0
                    for (i in 0 until maxLen) {
                        for (list in successes) {
                            if (i < list.size) add(list[i])
                        }
                    }
                }

                val blockedLower = _uiState.value.settings.blacklistTags
                    .map { it.trim().lowercase().removePrefix("-") }
                    .filter { it.isNotBlank() }
                    .toSet()
                val explicitPositive = _uiState.value.activeTags
                    .filter { !it.startsWith("-") }
                    .map { it.lowercase() }
                    .toSet()
                val effectiveLocalBlock = blockedLower - explicitPositive

                val cleanFetched = if (effectiveLocalBlock.isEmpty()) {
                    fetched
                } else {
                    fetched.filter { post ->
                        post.tagList.none { tag -> tag.lowercase() in effectiveLocalBlock }
                    }
                }

                _uiState.update { state ->
                    val merged = if (reset) {
                        cleanFetched
                    } else {
                        val existingIds = state.posts.mapTo(HashSet()) { it.id }
                        state.posts + cleanFetched.filter { it.id !in existingIds }
                    }
                    val hasMoreFromAny = successes.any { it.size >= (perSourceLimit / 2).coerceAtLeast(4) }
                    state.copy(
                        posts = merged,
                        currentPage = nextPage,
                        isLoadingFeed = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        hasMore = hasMoreFromAny,
                        feedError = null,
                        feedRequiresAuth = false
                    )
                }
            } catch (e: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoadingFeed = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        feedError = e.message ?: getStr(R.string.msg_feed_load_failed)
                    )
                }
            }
        }
    }

    fun setSort(sort: FeedSort) {
        if (_uiState.value.sort == sort && sort != FeedSort.RANDOM) return
        _uiState.update { it.copy(sort = sort) }
        loadFeed(reset = true)
    }

    fun setRatingFilter(filter: RatingFilter) {
        if (_uiState.value.ratingFilter == filter) return
        _uiState.update { it.copy(ratingFilter = filter) }
        loadFeed(reset = true)
    }

    fun setMediaFilter(filter: MediaFilter) {
        if (_uiState.value.mediaFilter == filter) return
        _uiState.update { it.copy(mediaFilter = filter) }
        loadFeed(reset = true)
    }

    fun updateSearchInput(input: String) {
        _uiState.update { it.copy(searchInput = input) }
        val activeToken = input.substringAfterLast(' ').trim()
        autocompleteJob?.cancel()
        if (activeToken.removePrefix("-").length < 2) {
            _uiState.update { it.copy(suggestions = emptyList(), isSearchingTags = false) }
            return
        }
        autocompleteJob = viewModelScope.launch {
            delay(220)
            _uiState.update { it.copy(isSearchingTags = true) }
            val enabled = _uiState.value.settings.enabledSources
                .mapNotNull { ContentSource.fromId(it) }
                .toSet()
            val result = multiApi.autocompleteTags(activeToken, enabled, _uiState.value.credentials)
            _uiState.update { it.copy(suggestions = result, isSearchingTags = false) }
        }
    }

    fun applySearchString(rawQuery: String, switchToFeed: Boolean = true) {
        val tokens = rawQuery.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.distinct()
        val normalized = tokens.joinToString(" ")
        if (normalized.isNotBlank()) {
            val updatedHistory = (listOf(normalized) + _uiState.value.searchHistory.filter { it != normalized }).take(30)
            storage.saveSearchHistory(updatedHistory)
            _uiState.update { it.copy(searchHistory = updatedHistory) }
        }
        _uiState.update {
            it.copy(
                activeTags = tokens,
                searchInput = "",
                suggestions = emptyList(),
                selectedTab = if (switchToFeed) AppTab.FEED else it.selectedTab
            )
        }
        loadFeed(reset = true)
    }

    fun addTagToQuery(tag: String, exclude: Boolean = false, switchToFeed: Boolean = true) {
        val clean = tag.trim().removePrefix("-")
        if (clean.isBlank()) return
        val formatted = if (exclude) "-$clean" else clean
        val current = _uiState.value.activeTags.filterNot {
            it.equals(clean, ignoreCase = true) || it.equals("-$clean", ignoreCase = true)
        }
        val next = current + formatted
        applySearchString(next.joinToString(" "), switchToFeed = switchToFeed)
    }

    fun searchSingleTag(tag: String) {
        closeViewer()
        applySearchString(tag.trim(), switchToFeed = true)
    }

    fun removeActiveTag(tag: String) {
        val next = _uiState.value.activeTags.filterNot { it == tag }
        _uiState.update { it.copy(activeTags = next) }
        loadFeed(reset = true)
    }

    fun toggleTagNegation(tag: String) {
        val toggled = if (tag.startsWith("-")) tag.removePrefix("-") else "-$tag"
        val next = _uiState.value.activeTags.map { if (it == tag) toggled else it }
        _uiState.update { it.copy(activeTags = next) }
        loadFeed(reset = true)
    }

    fun clearAllTags() {
        _uiState.update {
            it.copy(
                activeTags = emptyList(),
                ratingFilter = RatingFilter.ALL,
                mediaFilter = MediaFilter.ALL,
                sort = FeedSort.NEWEST
            )
        }
        loadFeed(reset = true)
    }

    fun removeHistoryItem(query: String) {
        val updated = _uiState.value.searchHistory.filterNot { it == query }
        storage.saveSearchHistory(updated)
        _uiState.update { it.copy(searchHistory = updated) }
    }

    fun clearSearchHistory() {
        storage.saveSearchHistory(emptyList())
        _uiState.update { it.copy(searchHistory = emptyList()) }
    }

    fun saveCurrentQueryAsCollection(name: String) {
        val tags = _uiState.value.activeQueryDisplay
        if (tags.isBlank() || name.isBlank()) return
        val newCol = SavedCollection(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            tags = tags
        )
        val updated = listOf(newCol) + _uiState.value.collections
        storage.saveCollections(updated)
        _uiState.update { it.copy(collections = updated) }
        _events.tryEmit(UiEvent.Snackbar(getStr(R.string.msg_collection_saved, newCol.name)))
    }

    fun deleteCollection(id: String) {
        val updated = _uiState.value.collections.filterNot { it.id == id }
        storage.saveCollections(updated)
        _uiState.update { it.copy(collections = updated) }
    }

    fun triggerLuckyPost() {
        val posts = _uiState.value.posts
        if (posts.isNotEmpty()) {
            val randomIndex = posts.indices.random()
            openViewer(ViewerSource.FEED, randomIndex)
        } else {
            setSort(FeedSort.RANDOM)
        }
    }

    // --- Favorites ---

    fun toggleFavorite(post: Rule34Post) {
        val current = _uiState.value.favorites
        val exists = current.any { it.id == post.id }
        val updated = if (exists) {
            current.filterNot { it.id == post.id }
        } else {
            listOf(post) + current
        }
        storage.saveFavorites(updated)
        _uiState.update {
            it.copy(
                favorites = updated,
                favoriteIds = updated.map { p -> p.id }.toSet()
            )
        }
        _events.tryEmit(
            UiEvent.Snackbar(getStr(if (exists) R.string.msg_favorite_removed else R.string.msg_favorite_added))
        )
    }

    fun updateFavoritesQuery(query: String) {
        _uiState.update { it.copy(favoritesQuery = query) }
    }

    fun toggleFavoritesSort() {
        _uiState.update { it.copy(favoritesSortByScore = !it.favoritesSortByScore) }
    }

    // --- Comic Reader Bookmarks ---

    fun saveComicBookmark(bookmark: ComicBookmark) {
        val updated = _uiState.value.comicBookmarks + (bookmark.postId to bookmark)
        storage.saveComicBookmarks(updated)
        _uiState.update { it.copy(comicBookmarks = updated) }
    }

    fun removeComicBookmark(postId: Long) {
        if (!_uiState.value.comicBookmarks.containsKey(postId)) return
        val updated = _uiState.value.comicBookmarks - postId
        storage.saveComicBookmarks(updated)
        _uiState.update { it.copy(comicBookmarks = updated) }
    }

    // --- Fullscreen Viewer ---

    fun openViewer(source: ViewerSource, index: Int) {
        val list = when (source) {
            ViewerSource.FEED -> _uiState.value.posts
            ViewerSource.FAVORITES -> _uiState.value.filteredFavorites
        }
        if (list.isEmpty()) return
        val safeIndex = index.coerceIn(0, list.lastIndex)
        _uiState.update {
            it.copy(
                viewerSession = ViewerSession(
                    source = source,
                    initialIndex = safeIndex,
                    snapshotPosts = list
                )
            )
        }
    }

    fun closeViewer() {
        _uiState.update { it.copy(viewerSession = null) }
    }

    fun loadCommentsForPost(postId: Long) {
        if (_uiState.value.commentsByPost.containsKey(postId)) return
        val post = _uiState.value.posts.firstOrNull { it.id == postId }
            ?: _uiState.value.favorites.firstOrNull { it.id == postId }
            ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(loadingCommentsPostId = postId) }
            val comments = multiApi.fetchComments(
                post = post,
                rule34Credentials = _uiState.value.credentials,
                gelbooruCredentials = _uiState.value.gelbooruCredentials
            )
            _uiState.update {
                it.copy(
                    commentsByPost = it.commentsByPost + (postId to comments),
                    loadingCommentsPostId = if (it.loadingCommentsPostId == postId) null else it.loadingCommentsPostId
                )
            }
        }
    }

    // --- Downloads & Sharing ---

    fun downloadPost(post: Rule34Post) {
        if (_uiState.value.downloadProgress.containsKey(post.id)) return
        viewModelScope.launch {
            _uiState.update { it.copy(downloadProgress = it.downloadProgress + (post.id to 0.05f)) }
            val result = downloader.downloadPost(post) { progress ->
                _uiState.update { it.copy(downloadProgress = it.downloadProgress + (post.id to progress)) }
            }
            _uiState.update { it.copy(downloadProgress = it.downloadProgress - post.id) }
            result.fold(
                onSuccess = { outcome: DownloadOutcome ->
                    val updatedIds = _uiState.value.downloadedIds + post.id
                    storage.saveDownloadedIds(updatedIds)
                    _uiState.update { it.copy(downloadedIds = updatedIds) }
                    _events.tryEmit(
                        UiEvent.Snackbar(
                            message = getStr(R.string.msg_saved_file, outcome.fileName),
                            openUri = outcome.uri,
                            mimeType = outcome.mimeType
                        )
                    )
                },
                onFailure = { err ->
                    _events.tryEmit(
                        UiEvent.Snackbar(
                            getStr(R.string.msg_download_error, err.message ?: getStr(R.string.action_unknown))
                        )
                    )
                }
            )
        }
    }

    fun sharePostMedia(post: Rule34Post) {
        if (_uiState.value.isPreparingShare) return
        viewModelScope.launch {
            _uiState.update { it.copy(isPreparingShare = true) }
            val result = downloader.downloadToShareCache(post)
            _uiState.update { it.copy(isPreparingShare = false) }
            result.fold(
                onSuccess = { (uri, mime) ->
                    _events.tryEmit(UiEvent.ShareFile(uri, mime, post.id))
                },
                onFailure = { err ->
                    _events.tryEmit(
                        UiEvent.Snackbar(
                            getStr(R.string.msg_share_prepare_error, err.message ?: getStr(R.string.action_unknown))
                        )
                    )
                }
            )
        }
    }

    // --- Settings & Blacklist ---

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val oldBlacklist = _uiState.value.settings.blacklistTags
        val updated = transform(_uiState.value.settings)
        storage.saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
        if (updated.blacklistTags != oldBlacklist) {
            loadFeed(reset = true)
        }
    }

    fun addBlacklistTag(tag: String) {
        val clean = tag.trim().lowercase().removePrefix("-")
        if (clean.isBlank()) return
        if (clean in _uiState.value.settings.blacklistTags) return
        updateSettings { it.copy(blacklistTags = it.blacklistTags + clean) }
        _events.tryEmit(UiEvent.Snackbar(getStr(R.string.msg_blacklist_added, clean)))
    }

    fun removeBlacklistTag(tag: String) {
        updateSettings { it.copy(blacklistTags = it.blacklistTags.filterNot { t -> t == tag }) }
    }

    fun togglePrivacyBlur() {
        updateSettings { it.copy(privacyBlurEnabled = !it.privacyBlurEnabled) }
    }

    fun refreshCacheSize() {
        viewModelScope.launch(Dispatchers.IO) {
            val imageCache = File(app.cacheDir, "image_cache")
            val sharedCache = File(app.cacheDir, "shared")
            val comicsCache = File(app.cacheDir, "viewer_comics")
            val size = folderSize(imageCache) + folderSize(sharedCache) + folderSize(comicsCache)
            _uiState.update { it.copy(cacheSizeBytes = size) }
        }
    }

    fun clearImageCache() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    val loader = Coil.imageLoader(app)
                    loader.memoryCache?.clear()
                    loader.diskCache?.clear()
                }
                File(app.cacheDir, "shared").deleteRecursively()
                File(app.cacheDir, "viewer_comics").deleteRecursively()
            }
            refreshCacheSize()
            _events.tryEmit(UiEvent.Snackbar(getStr(R.string.msg_cache_cleared)))
        }
    }

    private fun folderSize(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
}
