package com.semyqofu.exprule.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.semyqofu.exprule.BuildConfig
import com.semyqofu.exprule.R
import com.semyqofu.exprule.data.model.AppSettings
import com.semyqofu.exprule.data.model.ContentSource
import com.semyqofu.exprule.data.remote.Rule34ApiClient
import com.semyqofu.exprule.ui.ExpruleUiState
import com.semyqofu.exprule.ui.components.ExpruleMascotLogo
import com.semyqofu.exprule.ui.theme.MdSpacing
import com.semyqofu.exprule.ui.theme.ThemeMode
import com.semyqofu.exprule.ui.theme.ThemePalette

private val BlacklistPresets = listOf("ai_generated", "webm", "3d", "furry", "comic", "gore", "scat")

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    state: ExpruleUiState,
    currentLanguageTag: String,
    onChangeLanguage: (String) -> Unit,
    onOpenAuth: () -> Unit,
    onLogout: () -> Unit,
    onToggleSource: (ContentSource) -> Unit,
    onConfirmNsfwAndEnableSource: (ContentSource) -> Unit,
    onSaveGelbooruCredentials: (String, String) -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onAddBlacklistTag: (String) -> Unit,
    onRemoveBlacklistTag: (String) -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var blacklistInput by remember { mutableStateOf("") }
    var pendingNsfwSource by remember { mutableStateOf<ContentSource?>(null) }
    var showGelbooruDialog by remember { mutableStateOf(false) }
    val settings = state.settings

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = MdSpacing.md,
                end = MdSpacing.md,
                top = MdSpacing.xs,
                bottom = 128.dp
            ),
            verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // 1. Feed Sources (SFW & 18+ NSFW)
            item {
                val sfwSources = remember { ContentSource.entries.filter { !it.isNsfw } }
                val nsfwSources = remember { ContentSource.entries.filter { it.isNsfw } }
                val enabledSet = settings.enabledSources.toSet()

                SettingsGroupCard(
                    title = stringResource(R.string.settings_sources_section),
                    icon = { Icon(Icons.Rounded.Public, contentDescription = null) }
                ) {
                    Text(
                        text = stringResource(R.string.settings_sources_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = stringResource(R.string.settings_sources_sfw_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                    ) {
                        sfwSources.forEach { src ->
                            val selected = src.id in enabledSet
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleSource(src) },
                                label = { Text(src.displayName) },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                shape = CircleShape
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                        modifier = Modifier.padding(top = MdSpacing.xxs)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "18+",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.settings_sources_nsfw_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                    ) {
                        nsfwSources.forEach { src ->
                            val selected = src.id in enabledSet
                            val needsKey = (src == ContentSource.RULE34 && !state.credentials.isConfigured) ||
                                (src == ContentSource.GELBOORU && !state.gelbooruCredentials.isConfigured)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (!selected && !settings.nsfwConfirmed) {
                                        pendingNsfwSource = src
                                    } else {
                                        onToggleSource(src)
                                    }
                                },
                                label = { Text(src.displayName) },
                                leadingIcon = when {
                                    selected -> {
                                        {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    needsKey -> {
                                        {
                                            Icon(
                                                Icons.Rounded.Key,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    else -> null
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                shape = CircleShape
                            )
                        }
                    }

                    if (ContentSource.GELBOORU.id in enabledSet) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = MdSpacing.sm, vertical = MdSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.settings_gelbooru_api_title),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = stringResource(
                                            if (state.gelbooruCredentials.isConfigured) {
                                                R.string.settings_gelbooru_api_connected
                                            } else {
                                                R.string.settings_gelbooru_api_needed
                                            }
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = { showGelbooruDialog = true }) {
                                    Text(stringResource(R.string.settings_gelbooru_api_btn))
                                }
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.settings_sources_no_auth_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. Rule34 API Account Card
            item {
                SettingsGroupCard(
                    title = stringResource(R.string.settings_api_section),
                    icon = { Icon(Icons.Rounded.Key, contentDescription = null) }
                ) {
                    if (state.credentials.isConfigured) {
                        val maskedKey = state.credentials.apiKey.let { k ->
                            if (k.length > 8) "${k.take(4)}••••••••${k.takeLast(4)}" else "••••••••"
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(MdSpacing.sm),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_api_connected, state.credentials.userId),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "API Key: $maskedKey",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                        ) {
                            FilledTonalButton(
                                onClick = onOpenAuth,
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.settings_api_change))
                            }
                            OutlinedButton(
                                onClick = onLogout,
                                shape = CircleShape
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.settings_api_logout))
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.settings_api_not_set),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onOpenAuth,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(MdSpacing.xs))
                            Text(stringResource(R.string.settings_api_signin))
                        }
                    }
                }
            }

            // 2. Material 3 Expressive Appearance
            item {
                SettingsGroupCard(
                    title = stringResource(R.string.settings_appearance_section),
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null) }
                ) {
                    Text(
                        text = stringResource(R.string.settings_theme_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val themeModes = listOf(
                        Triple(ThemeMode.LIGHT, R.string.theme_light, Icons.Rounded.LightMode),
                        Triple(ThemeMode.DARK, R.string.theme_dark, Icons.Rounded.DarkMode),
                        Triple(ThemeMode.SYSTEM, R.string.theme_system, Icons.Rounded.BrightnessAuto)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                    ) {
                        themeModes.forEachIndexed { index, (mode, labelRes, icon) ->
                            val isSelected = settings.themeMode == mode
                            ToggleButton(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        onUpdateSettings { it.copy(themeMode = mode) }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    themeModes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                                    checkedContentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Per-app Language Selector (Android 7–16 via AppCompatDelegate)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.language_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val langOptions = listOf(
                        "" to R.string.language_system,
                        "en" to R.string.language_en,
                        "ru" to R.string.language_ru
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                    ) {
                        langOptions.forEachIndexed { index, (tag, labelRes) ->
                            val isSelected = if (tag.isEmpty()) currentLanguageTag.isEmpty() else currentLanguageTag.equals(tag, ignoreCase = true)
                            ToggleButton(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        onChangeLanguage(tag)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    langOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_dynamic_color_title),
                            subtitle = stringResource(R.string.settings_dynamic_color_sub),
                            checked = settings.dynamicColor,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(dynamicColor = enabled) }
                            }
                        )
                    }

                    if (!settings.dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                        Text(
                            text = stringResource(R.string.settings_palette_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            val cookieShape = MaterialShapes.Cookie9Sided.toShape()
                            ThemePalette.entries.forEach { pal ->
                                val selected = settings.palette == pal
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.clickable {
                                        onUpdateSettings { it.copy(palette = pal) }
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(cookieShape)
                                            .background(pal.previewSeed)
                                            .then(
                                                if (selected) {
                                                    Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, cookieShape)
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.surface
                                            )
                                        }
                                    }
                                    Text(
                                        text = stringResource(pal.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_amoled_title),
                        subtitle = stringResource(R.string.settings_amoled_sub),
                        checked = settings.amoledDark,
                        onCheckedChange = { enabled -> onUpdateSettings { it.copy(amoledDark = enabled) } }
                    )
                }
            }

            // 3. Feed & Fullscreen Viewer Settings
            item {
                SettingsGroupCard(
                    title = stringResource(R.string.settings_feed_section),
                    icon = { Icon(Icons.Rounded.Tune, contentDescription = null) }
                ) {
                    Text(
                        text = stringResource(R.string.settings_columns_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                        listOf(2, 3, 4).forEach { cols ->
                            FilterChip(
                                selected = settings.gridColumns == cols,
                                onClick = { onUpdateSettings { it.copy(gridColumns = cols) } },
                                label = { Text(stringResource(R.string.settings_columns_chip, cols)) },
                                shape = CircleShape
                            )
                        }
                    }

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_staggered_title),
                        subtitle = stringResource(R.string.settings_staggered_sub),
                        checked = settings.staggeredGrid,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(staggeredGrid = it) } }
                    )

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_badges_title),
                        subtitle = stringResource(R.string.settings_badges_sub),
                        checked = settings.showCardBadges,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(showCardBadges = it) } }
                    )

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_random_fab_title),
                        subtitle = stringResource(R.string.settings_random_fab_sub),
                        checked = !settings.hideRandomFab,
                        onCheckedChange = { show -> onUpdateSettings { s -> s.copy(hideRandomFab = !show) } }
                    )

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_original_hd_title),
                        subtitle = stringResource(R.string.settings_original_hd_sub),
                        checked = settings.preferOriginalInViewer,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(preferOriginalInViewer = it) } }
                    )

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_autoplay_video_title),
                        subtitle = stringResource(R.string.settings_autoplay_video_sub),
                        checked = settings.autoPlayVideo,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(autoPlayVideo = it) } }
                    )

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_mute_video_title),
                        subtitle = stringResource(R.string.settings_mute_video_sub),
                        checked = settings.videoMutedByDefault,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(videoMutedByDefault = it) } }
                    )

                    ScrollDirectionSelector(
                        label = stringResource(R.string.settings_scroll_photos_label),
                        isVertical = settings.verticalScrollPhotos,
                        onSelectVertical = { vertical ->
                            onUpdateSettings { s -> s.copy(verticalScrollPhotos = vertical) }
                        }
                    )

                    ScrollDirectionSelector(
                        label = stringResource(R.string.settings_scroll_video_gif_label),
                        isVertical = settings.verticalScrollVideoGif,
                        onSelectVertical = { vertical ->
                            onUpdateSettings { s -> s.copy(verticalScrollVideoGif = vertical) }
                        }
                    )

                    Text(
                        text = stringResource(R.string.settings_scroll_stories_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = stringResource(R.string.settings_slideshow_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                        listOf(2, 4, 6, 10).forEach { sec ->
                            FilterChip(
                                selected = settings.slideshowIntervalSeconds == sec,
                                onClick = { onUpdateSettings { it.copy(slideshowIntervalSeconds = sec) } },
                                label = { Text(stringResource(R.string.settings_seconds_chip, sec)) },
                                shape = CircleShape
                            )
                        }
                    }
                }
            }

            // 4. Privacy & Safety
            item {
                SettingsGroupCard(
                    title = stringResource(R.string.settings_privacy_section),
                    icon = { Icon(Icons.Rounded.Security, contentDescription = null) }
                ) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_blur_title),
                        subtitle = stringResource(R.string.settings_blur_sub),
                        checked = settings.privacyBlurEnabled,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(privacyBlurEnabled = it) } }
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_flag_secure_title),
                        subtitle = stringResource(R.string.settings_flag_secure_sub),
                        checked = settings.flagSecureEnabled,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(flagSecureEnabled = it) } }
                    )
                }
            }

            // 5. Global Blacklist
            item {
                SettingsGroupCard(
                    title = stringResource(R.string.settings_blacklist_section),
                    icon = { Icon(Icons.Rounded.Block, contentDescription = null) }
                ) {
                    Text(
                        text = stringResource(R.string.settings_blacklist_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
                    ) {
                        OutlinedTextField(
                            value = blacklistInput,
                            onValueChange = { blacklistInput = it },
                            placeholder = { Text(stringResource(R.string.settings_blacklist_placeholder)) },
                            singleLine = true,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalIconButton(
                            onClick = {
                                if (blacklistInput.isNotBlank()) {
                                    onAddBlacklistTag(blacklistInput)
                                    blacklistInput = ""
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add))
                        }
                    }

                    if (settings.blacklistTags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                        ) {
                            settings.blacklistTags.forEach { tag ->
                                InputChip(
                                    selected = true,
                                    onClick = { onRemoveBlacklistTag(tag) },
                                    label = { Text("-$tag") },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.action_remove),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    shape = CircleShape
                                )
                            }
                        }
                    }

                    val availablePresets = BlacklistPresets.filterNot { it in settings.blacklistTags }
                    if (availablePresets.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.settings_blacklist_presets),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                        ) {
                            availablePresets.forEach { preset ->
                                AssistChip(
                                    onClick = { onAddBlacklistTag(preset) },
                                    label = { Text("+$preset") },
                                    shape = CircleShape
                                )
                            }
                        }
                    }
                }
            }

            // 6. Cache & About Exprule
            item {
                SettingsGroupCard(
                    title = stringResource(R.string.settings_storage_section),
                    icon = { Icon(Icons.Rounded.CleaningServices, contentDescription = null) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(stringResource(R.string.settings_image_cache), style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = formatBytes(state.cacheSizeBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(onClick = onClearCache, shape = CircleShape) {
                            Text(stringResource(R.string.action_clear))
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MdSpacing.md),
                        modifier = Modifier.padding(top = MdSpacing.xxs)
                    ) {
                        ExpruleMascotLogo(size = 56.dp, animateCookie = true)
                        Column {
                            Text(
                                text = "Exprule v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Material 3 Expressive • com.semyqofu.exprule",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    pendingNsfwSource?.let { src ->
        AlertDialog(
            onDismissRequest = { pendingNsfwSource = null },
            icon = {
                Icon(
                    Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text(stringResource(R.string.dialog_nsfw_title)) },
            text = { Text(stringResource(R.string.dialog_nsfw_body, src.displayName)) },
            confirmButton = {
                Button(
                    onClick = {
                        pendingNsfwSource = null
                        onConfirmNsfwAndEnableSource(src)
                    }
                ) {
                    Text(stringResource(R.string.dialog_nsfw_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingNsfwSource = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showGelbooruDialog) {
        var gUserId by remember { mutableStateOf(state.gelbooruCredentials.userId) }
        var gApiKey by remember { mutableStateOf(state.gelbooruCredentials.apiKey) }
        AlertDialog(
            onDismissRequest = { showGelbooruDialog = false },
            title = { Text(stringResource(R.string.dialog_gelbooru_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                    Text(
                        text = stringResource(R.string.dialog_gelbooru_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = gUserId,
                        onValueChange = { raw ->
                            val parsed = Rule34ApiClient.parseRawCredentialString(raw)
                            if (parsed != null) {
                                gUserId = parsed.userId
                                gApiKey = parsed.apiKey
                            } else {
                                gUserId = raw
                            }
                        },
                        label = { Text("User ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = gApiKey,
                        onValueChange = { raw ->
                            val parsed = Rule34ApiClient.parseRawCredentialString(raw)
                            if (parsed != null) {
                                gUserId = parsed.userId
                                gApiKey = parsed.apiKey
                            } else {
                                gApiKey = raw
                            }
                        },
                        label = { Text("API Key") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(ContentSource.GELBOORU.accountOptionsUrl)
                                    )
                                )
                            }
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.auth_open_site))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGelbooruDialog = false
                        onSaveGelbooruCredentials(gUserId, gApiKey)
                    }
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showGelbooruDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    icon: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(MdSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MdSpacing.sm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)
            ) {
                icon()
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MdSpacing.sm)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ScrollDirectionSelector(
    label: String,
    isVertical: Boolean,
    onSelectVertical: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val options = listOf(
            Triple(false, R.string.settings_scroll_horizontal, Icons.Rounded.SwapHoriz),
            Triple(true, R.string.settings_scroll_vertical, Icons.Rounded.SwapVert)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
        ) {
            options.forEachIndexed { index, (verticalOption, textRes, icon) ->
                val isSelected = isVertical == verticalOption
                ToggleButton(
                    checked = isSelected,
                    onCheckedChange = { checked ->
                        if (checked) onSelectVertical(verticalOption)
                    },
                    modifier = Modifier.weight(1f),
                    shapes = if (index == 0) {
                        ButtonGroupDefaults.connectedLeadingButtonShapes()
                    } else {
                        ButtonGroupDefaults.connectedTrailingButtonShapes()
                    },
                    colors = ToggleButtonDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(textRes),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> stringResource(R.string.settings_size_mb, bytes / (1024f * 1024f))
    bytes >= 1024L -> stringResource(R.string.settings_size_kb, bytes / 1024f)
    else -> stringResource(R.string.settings_size_b, bytes)
}
