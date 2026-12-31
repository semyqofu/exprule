package com.semyqofu.exprule.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.semyqofu.exprule.R
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.ui.ExpruleUiState
import com.semyqofu.exprule.ui.components.ExpruleMascotLogo
import com.semyqofu.exprule.ui.components.PostGridCard
import com.semyqofu.exprule.ui.theme.MdSpacing

@Composable
fun FavoritesScreen(
    state: ExpruleUiState,
    adaptiveColumnBoost: Int,
    onQueryChange: (String) -> Unit,
    onToggleSort: () -> Unit,
    onPostClick: (Int) -> Unit,
    onToggleFavorite: (Rule34Post) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = state.filteredFavorites
    val columns = (state.settings.gridColumns + adaptiveColumnBoost).coerceIn(2, 5)

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MdSpacing.md, vertical = MdSpacing.xs),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
            ) {
                Text(
                    text = stringResource(R.string.favorites_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ) {
                    Text(
                        text = state.favorites.size.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            FilterChip(
                selected = state.favoritesSortByScore,
                onClick = onToggleSort,
                label = {
                    Text(
                        stringResource(
                            if (state.favoritesSortByScore) R.string.favorites_sort_score else R.string.favorites_sort_recent
                        )
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                shape = CircleShape
            )
        }

        if (state.favorites.isNotEmpty()) {
            OutlinedTextField(
                value = state.favoritesQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.favorites_filter_placeholder)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.favoritesQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_clear))
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MdSpacing.md, vertical = MdSpacing.xxs)
            )
        }

        when {
            state.favorites.isEmpty() -> {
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
                        ExpruleMascotLogo(size = 88.dp)
                        Text(
                            text = stringResource(R.string.favorites_empty_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.favorites_empty_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MdSpacing.xl),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.favorites_no_match, state.favoritesQuery),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            state.settings.staggeredGrid -> {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(columns),
                    contentPadding = PaddingValues(
                        start = MdSpacing.sm,
                        end = MdSpacing.sm,
                        top = MdSpacing.xs,
                        bottom = 128.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                    verticalItemSpacing = MdSpacing.xs,
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(items, key = { _, p -> p.id }, contentType = { _, p -> p.mediaType }) { index, post ->
                        PostGridCard(
                            post = post,
                            isFavorite = true,
                            isDownloaded = post.id in state.downloadedIds,
                            hasBookmark = post.id in state.comicBookmarks,
                            showSourceBadge = post.sourceId != "RULE34" || state.settings.enabledSources.size > 1,
                            staggered = true,
                            showBadges = state.settings.showCardBadges,
                            privacyBlur = state.settings.privacyBlurEnabled,
                            onClick = { onPostClick(index) },
                            onToggleFavorite = { onToggleFavorite(post) }
                        )
                    }
                }
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(
                        start = MdSpacing.sm,
                        end = MdSpacing.sm,
                        top = MdSpacing.xs,
                        bottom = 128.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(items, key = { _, p -> p.id }, contentType = { _, p -> p.mediaType }) { index, post ->
                        PostGridCard(
                            post = post,
                            isFavorite = true,
                            isDownloaded = post.id in state.downloadedIds,
                            hasBookmark = post.id in state.comicBookmarks,
                            showSourceBadge = post.sourceId != "RULE34" || state.settings.enabledSources.size > 1,
                            staggered = false,
                            showBadges = state.settings.showCardBadges,
                            privacyBlur = state.settings.privacyBlurEnabled,
                            onClick = { onPostClick(index) },
                            onToggleFavorite = { onToggleFavorite(post) }
                        )
                    }
                }
            }
        }
    }
}
