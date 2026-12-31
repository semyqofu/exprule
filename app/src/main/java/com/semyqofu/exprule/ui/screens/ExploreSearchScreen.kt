package com.semyqofu.exprule.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.semyqofu.exprule.R
import com.semyqofu.exprule.data.model.SavedCollection
import com.semyqofu.exprule.data.model.TagSuggestion
import com.semyqofu.exprule.ui.ExpruleUiState
import com.semyqofu.exprule.ui.theme.MdSpacing

private val QuickStarterTags = listOf(
    "highres",
    "absurdres",
    "score:>100",
    "animated",
    "video",
    "sound",
    "rating:safe",
    "1girl",
    "solo",
    "-ai_generated"
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExploreSearchScreen(
    state: ExpruleUiState,
    onSearchInputChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onAddTag: (tag: String, exclude: Boolean) -> Unit,
    onRemoveActiveTag: (String) -> Unit,
    onToggleActiveTagNegation: (String) -> Unit,
    onApplyCollection: (SavedCollection) -> Unit,
    onDeleteCollection: (String) -> Unit,
    onApplyHistory: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var excludeMode by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = MdSpacing.md)
    ) {
        Text(
            text = stringResource(R.string.search_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = MdSpacing.xs, bottom = MdSpacing.sm)
        )

        // Expressive Pill Search Field + Include/Exclude toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
        ) {
            OutlinedTextField(
                value = state.searchInput,
                onValueChange = onSearchInputChange,
                placeholder = {
                    Text(
                        stringResource(
                            if (excludeMode) R.string.search_placeholder_exclude else R.string.search_placeholder_include
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    if (state.isSearchingTags) {
                        LoadingIndicator(modifier = Modifier.size(22.dp))
                    } else {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    }
                },
                trailingIcon = {
                    if (state.searchInput.isNotEmpty()) {
                        IconButton(onClick = { onSearchInputChange("") }) {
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
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        val raw = state.searchInput.trim()
                        if (raw.isNotBlank()) {
                            val combined = (state.activeTags + raw.split(Regex("\\s+")).map {
                                if (excludeMode && !it.startsWith("-")) "-$it" else it
                            }).joinToString(" ")
                            onSubmitSearch(combined)
                        } else if (state.activeTags.isNotEmpty()) {
                            onSubmitSearch(state.activeQueryDisplay)
                        }
                    }
                ),
                modifier = Modifier.weight(1f)
            )

            FilledTonalIconButton(
                onClick = { excludeMode = !excludeMode },
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (excludeMode) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (excludeMode) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                ),
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = if (excludeMode) Icons.Rounded.Remove else Icons.Rounded.Add,
                    contentDescription = stringResource(
                        if (excludeMode) R.string.cd_exclude_mode else R.string.cd_include_mode
                    )
                )
            }
        }

        // Active tags builder bar
        AnimatedVisibility(visible = state.activeTags.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MdSpacing.sm),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(MdSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.search_active_tags_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                    ) {
                        state.activeTags.forEach { tag ->
                            val isExcluded = tag.startsWith("-")
                            InputChip(
                                selected = true,
                                onClick = { onToggleActiveTagNegation(tag) },
                                label = { Text(tag) },
                                shape = CircleShape,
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
                                        Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_remove),
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { onRemoveActiveTag(tag) }
                                    )
                                }
                            )
                        }
                    }
                    Button(
                        onClick = { onSubmitSearch(state.activeQueryDisplay) },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(MdSpacing.xs))
                        Text(stringResource(R.string.search_show_feed))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = MdSpacing.sm, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
        ) {
            // Live Autocomplete Suggestions
            if (state.suggestions.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.search_suggestions_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = MdSpacing.xxs)
                    )
                }
                items(state.suggestions, key = { it.value }) { suggestion ->
                    SuggestionRow(
                        suggestion = suggestion,
                        excludeByDefault = excludeMode,
                        onInclude = { onAddTag(suggestion.value, false) },
                        onExclude = { onAddTag(suggestion.value, true) }
                    )
                }
            } else {
                // Quick Starter Tags
                item {
                    SectionHeader(
                        title = stringResource(R.string.search_quick_tags_title),
                        icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs),
                        modifier = Modifier.padding(top = MdSpacing.xs, bottom = MdSpacing.sm)
                    ) {
                        QuickStarterTags.forEach { tag ->
                            AssistChip(
                                onClick = {
                                    if (tag.startsWith("-")) {
                                        onAddTag(tag.removePrefix("-"), true)
                                    } else {
                                        onAddTag(tag, excludeMode)
                                    }
                                },
                                label = { Text(tag) },
                                shape = CircleShape
                            )
                        }
                    }
                }

                // Saved Collections
                if (state.collections.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = stringResource(R.string.search_collections_title),
                            icon = { Icon(Icons.Rounded.Bookmarks, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                    items(state.collections, key = { it.id }) { col ->
                        Surface(
                            onClick = { onApplyCollection(col) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MdSpacing.md, vertical = MdSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val displayName = when (col.id) {
                                    "preset_highres" -> stringResource(R.string.preset_highres)
                                    "preset_animated" -> stringResource(R.string.preset_animated)
                                    "preset_safe" -> stringResource(R.string.preset_safe)
                                    "preset_video" -> stringResource(R.string.preset_video)
                                    else -> col.name
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = col.tags,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDeleteCollection(col.id) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_collection),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Search History
                if (state.searchHistory.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(MdSpacing.xs))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(
                                title = stringResource(R.string.search_history_title),
                                icon = { Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            )
                            TextButton(onClick = onClearHistory) {
                                Text(stringResource(R.string.action_clear))
                            }
                        }
                    }
                    items(state.searchHistory, key = { it }) { item ->
                        Surface(
                            onClick = { onApplyHistory(item) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MdSpacing.md, vertical = MdSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onRemoveHistory(item) }) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_delete),
                                        modifier = Modifier.size(18.dp)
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

@Composable
private fun SuggestionRow(
    suggestion: TagSuggestion,
    excludeByDefault: Boolean,
    onInclude: () -> Unit,
    onExclude: () -> Unit
) {
    Surface(
        onClick = { if (excludeByDefault) onExclude() else onInclude() },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MdSpacing.md, vertical = MdSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            Icon(
                imageVector = Icons.Rounded.Tag,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = suggestion.value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                suggestion.count?.let { cnt ->
                    Text(
                        text = stringResource(R.string.search_posts_count, formatCount(cnt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FilledTonalIconButton(
                onClick = onInclude,
                shape = CircleShape,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_tag), modifier = Modifier.size(18.dp))
            }
            FilledTonalIconButton(
                onClick = onExclude,
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.cd_exclude_tag), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
        modifier = Modifier.padding(top = MdSpacing.xs)
    ) {
        Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
            icon()
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun formatCount(count: Int): String = when {
    count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
    count >= 1_000 -> String.format("%.1fk", count / 1_000f)
    else -> count.toString()
}
