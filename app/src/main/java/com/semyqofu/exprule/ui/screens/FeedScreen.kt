package com.semyqofu.exprule.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.semyqofu.exprule.data.model.FeedSort
import com.semyqofu.exprule.data.model.MediaFilter
import com.semyqofu.exprule.data.model.RatingFilter
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.ui.ExpruleUiState
import com.semyqofu.exprule.ui.components.ExpruleMascotLogo
import com.semyqofu.exprule.ui.components.PostGridCard
import com.semyqofu.exprule.ui.theme.MdSpacing
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FeedScreen(
    state: ExpruleUiState,
    adaptiveColumnBoost: Int,
    hasFloatingBottomBar: Boolean,
    onOpenSearchTab: () -> Unit,
    onOpenAuth: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onPostClick: (Int) -> Unit,
    onToggleFavorite: (Rule34Post) -> Unit,
    onSelectSort: (FeedSort) -> Unit,
    onSelectRating: (RatingFilter) -> Unit,
    onSelectMedia: (MediaFilter) -> Unit,
    onRemoveTag: (String) -> Unit,
    onToggleTagNegation: (String) -> Unit,
    onClearTags: () -> Unit,
    onSaveCollection: (String) -> Unit,
    onTogglePrivacyBlur: () -> Unit,
    onToggleStaggeredGrid: () -> Unit,
    onLuckyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val staggeredState = rememberLazyStaggeredGridState()
    val uniformState = rememberLazyGridState()
    var showSaveCollectionDialog by remember { mutableStateOf(false) }

    val columns = (state.settings.gridColumns + adaptiveColumnBoost).coerceIn(2, 5)

    // Scroll back to top whenever category/sort/rating/tags change
    var pendingScrollToTop by remember { mutableStateOf(false) }
    LaunchedEffect(state.feedResetToken) {
        if (state.feedResetToken > 0) {
            pendingScrollToTop = true
            staggeredState.scrollToItem(0)
            uniformState.scrollToItem(0)
        }
    }
    LaunchedEffect(pendingScrollToTop, state.isLoadingFeed, state.posts.isNotEmpty()) {
        if (pendingScrollToTop && !state.isLoadingFeed && state.posts.isNotEmpty()) {
            staggeredState.scrollToItem(0)
            uniformState.scrollToItem(0)
            pendingScrollToTop = false
        }
    }

    // Detect near-bottom for infinite pagination
    val shouldLoadMore by remember(state.posts.size, state.settings.staggeredGrid, state.hasMore) {
        derivedStateOf {
            if (!state.hasMore || state.posts.isEmpty()) return@derivedStateOf false
            val lastVisible = if (state.settings.staggeredGrid) {
                staggeredState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            } else {
                uniformState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            }
            lastVisible >= state.posts.size - 8
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && !state.isLoadingMore && !state.isLoadingFeed) {
            onLoadMore()
        }
    }

    val showScrollTop by remember(state.settings.staggeredGrid) {
        derivedStateOf {
            if (state.settings.staggeredGrid) {
                staggeredState.firstVisibleItemIndex > 4
            } else {
                uniformState.firstVisibleItemIndex > 4
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Expressive Pill Search + Action Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MdSpacing.md, vertical = MdSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
            ) {
                ExpruleMascotLogo(size = 48.dp)

                Surface(
                    onClick = onOpenSearchTab,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = MdSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Поиск по тегам",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = state.activeQueryDisplay.ifBlank { "Поиск по тегам Rule34..." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (state.activeQueryDisplay.isBlank()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Quick Privacy Blur toggle
                Surface(
                    onClick = onTogglePrivacyBlur,
                    shape = CircleShape,
                    color = if (state.settings.privacyBlurEnabled) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.settings.privacyBlurEnabled) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = "Быстрое размытие",
                            tint = if (state.settings.privacyBlurEnabled) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Staggered / Uniform layout toggle
                Surface(
                    onClick = onToggleStaggeredGrid,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.settings.staggeredGrid) {
                                Icons.Rounded.Dashboard
                            } else {
                                Icons.Rounded.GridView
                            },
                            contentDescription = "Вид сетки",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Active Tag Chips Row
            AnimatedVisibility(visible = state.activeTags.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = MdSpacing.md, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    state.activeTags.forEach { tag ->
                        val isExcluded = tag.startsWith("-")
                        InputChip(
                            selected = true,
                            onClick = { onToggleTagNegation(tag) },
                            label = { Text(tag) },
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = if (isExcluded) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                selectedLabelColor = if (isExcluded) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                            ),
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Удалить тег",
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onRemoveTag(tag) }
                                        .padding(1.dp)
                                )
                            },
                            shape = CircleShape
                        )
                    }

                    AssistChip(
                        onClick = { showSaveCollectionDialog = true },
                        label = { Text("Сохранить") },
                        leadingIcon = {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        shape = CircleShape
                    )

                    AssistChip(
                        onClick = onClearTags,
                        label = { Text("Сброс") },
                        shape = CircleShape
                    )
                }
            }

            // Expressive Filter Strip (Sort + Media + Rating)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = MdSpacing.md, vertical = MdSpacing.xxs),
                horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FeedSort.entries.forEach { sort ->
                    FilterChip(
                        selected = state.sort == sort,
                        onClick = { onSelectSort(sort) },
                        label = { Text(sort.label) },
                        shape = CircleShape
                    )
                }

                // Visual separator dot
                Text("•", color = MaterialTheme.colorScheme.outlineVariant)

                MediaFilter.entries.forEach { media ->
                    FilterChip(
                        selected = state.mediaFilter == media,
                        onClick = { onSelectMedia(media) },
                        label = { Text(media.label) },
                        shape = CircleShape
                    )
                }

                Text("•", color = MaterialTheme.colorScheme.outlineVariant)

                RatingFilter.entries.forEach { rating ->
                    FilterChip(
                        selected = state.ratingFilter == rating,
                        onClick = { onSelectRating(rating) },
                        label = { Text(rating.label) },
                        shape = CircleShape
                    )
                }
            }

            // Feed Content with Pull-To-Refresh
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    state.isLoadingFeed && state.posts.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
                            ) {
                                ContainedLoadingIndicator()
                                Text(
                                    text = "Загружаем ленту...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    state.feedRequiresAuth && state.posts.isEmpty() -> {
                        FeedStateMessage(
                            title = "Нужен вход по API",
                            description = state.feedError ?: "Для загрузки ленты Rule34 укажи User ID и API Key из настроек аккаунта.",
                            buttonLabel = "Ввести API ключи",
                            icon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                            onAction = onOpenAuth
                        )
                    }

                    state.feedError != null && state.posts.isEmpty() -> {
                        FeedStateMessage(
                            title = "Не удалось загрузить",
                            description = state.feedError,
                            buttonLabel = "Повторить",
                            icon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                            onAction = onRefresh
                        )
                    }

                    state.posts.isEmpty() -> {
                        FeedStateMessage(
                            title = "Ничего не найдено",
                            description = if (state.activeTags.isNotEmpty()) {
                                "По тегам «${state.activeQueryDisplay}» постов нет. Попробуй изменить фильтры или теги."
                            } else {
                                "Потяни вниз чтобы обновить ленту или войди через API."
                            },
                            buttonLabel = if (state.activeTags.isNotEmpty()) "Сбросить теги" else "Обновить",
                            icon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                            onAction = if (state.activeTags.isNotEmpty()) onClearTags else onRefresh
                        )
                    }

                    state.settings.staggeredGrid -> {
                        LazyVerticalStaggeredGrid(
                            state = staggeredState,
                            columns = StaggeredGridCells.Fixed(columns),
                            contentPadding = PaddingValues(
                                start = MdSpacing.sm,
                                end = MdSpacing.sm,
                                top = MdSpacing.xs,
                                bottom = if (hasFloatingBottomBar) 128.dp else 96.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                            verticalItemSpacing = MdSpacing.xs,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(
                                items = state.posts,
                                key = { _, post -> post.id },
                                contentType = { _, post -> post.mediaType }
                            ) { index, post ->
                                PostGridCard(
                                    post = post,
                                    isFavorite = post.id in state.favoriteIds,
                                    isDownloaded = post.id in state.downloadedIds,
                                    hasBookmark = post.id in state.comicBookmarks,
                                    staggered = true,
                                    showBadges = state.settings.showCardBadges,
                                    privacyBlur = state.settings.privacyBlurEnabled,
                                    onClick = { onPostClick(index) },
                                    onToggleFavorite = { onToggleFavorite(post) }
                                )
                            }

                            if (state.isLoadingMore) {
                                item(span = StaggeredGridItemSpan.FullLine) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(MdSpacing.lg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ContainedLoadingIndicator()
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            state = uniformState,
                            columns = GridCells.Fixed(columns),
                            contentPadding = PaddingValues(
                                start = MdSpacing.sm,
                                end = MdSpacing.sm,
                                top = MdSpacing.xs,
                                bottom = if (hasFloatingBottomBar) 128.dp else 96.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(
                                items = state.posts,
                                key = { _, post -> post.id },
                                contentType = { _, post -> post.mediaType }
                            ) { index, post ->
                                PostGridCard(
                                    post = post,
                                    isFavorite = post.id in state.favoriteIds,
                                    isDownloaded = post.id in state.downloadedIds,
                                    hasBookmark = post.id in state.comicBookmarks,
                                    staggered = false,
                                    showBadges = state.settings.showCardBadges,
                                    privacyBlur = state.settings.privacyBlurEnabled,
                                    onClick = { onPostClick(index) },
                                    onToggleFavorite = { onToggleFavorite(post) }
                                )
                            }

                            if (state.isLoadingMore) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(MdSpacing.lg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ContainedLoadingIndicator()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Expressive Floating Action Stack (Scroll to top + Lucky Surprise Post)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(
                    end = MdSpacing.md,
                    bottom = if (hasFloatingBottomBar) 92.dp else MdSpacing.md
                ),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
        ) {
            AnimatedVisibility(
                visible = showScrollTop,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                FloatingActionButton(
                    onClick = {
                        scope.launch {
                            if (state.settings.staggeredGrid) {
                                staggeredState.animateScrollToItem(0)
                            } else {
                                uniformState.animateScrollToItem(0)
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Наверх")
                }
            }

            if (!state.settings.hideRandomFab && state.posts.isNotEmpty()) {
                FloatingActionButton(
                    onClick = onLuckyClick,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Rounded.Casino, contentDescription = "Случайный пост")
                }
            }
        }
    }

    if (showSaveCollectionDialog) {
        var collectionName by remember { mutableStateOf(state.activeTags.firstOrNull().orEmpty()) }
        AlertDialog(
            onDismissRequest = { showSaveCollectionDialog = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Сохранить коллекцию") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)) {
                    Text(
                        text = "Теги: ${state.activeQueryDisplay}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = collectionName,
                        onValueChange = { collectionName = it },
                        label = { Text("Название коллекции") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCollection(collectionName)
                        showSaveCollectionDialog = false
                    },
                    enabled = collectionName.isNotBlank(),
                    shape = CircleShape
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveCollectionDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun FeedStateMessage(
    title: String,
    description: String,
    buttonLabel: String,
    icon: @Composable () -> Unit,
    onAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(MdSpacing.xl),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
        ) {
            ExpruleMascotLogo(size = 84.dp)
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onAction,
                shape = CircleShape
            ) {
                icon()
                Spacer(Modifier.width(MdSpacing.xs))
                Text(buttonLabel)
            }
        }
    }
}
