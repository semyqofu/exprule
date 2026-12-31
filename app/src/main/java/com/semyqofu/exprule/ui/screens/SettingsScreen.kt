package com.semyqofu.exprule.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.semyqofu.exprule.BuildConfig
import com.semyqofu.exprule.data.model.AppSettings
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
    onOpenAuth: () -> Unit,
    onLogout: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onAddBlacklistTag: (String) -> Unit,
    onRemoveBlacklistTag: (String) -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    var blacklistInput by remember { mutableStateOf("") }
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
                    text = "Настройки",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // 1. API Account Card
            item {
                SettingsGroupCard(
                    title = "Rule34 API аккаунт",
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
                                    text = "Подключено • User ID: ${state.credentials.userId}",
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
                                Text("Изменить ключи")
                            }
                            OutlinedButton(
                                onClick = onLogout,
                                shape = CircleShape
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Выйти")
                            }
                        }
                    } else {
                        Text(
                            text = "API ключи не настроены. Войди через User ID и API Key для полной работы ленты и комментариев.",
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
                            Text("Войти по API")
                        }
                    }
                }
            }

            // 2. Material 3 Expressive Appearance
            item {
                SettingsGroupCard(
                    title = "Оформление Material 3 Expressive",
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null) }
                ) {
                    Text(
                        text = "Тема приложения",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val themeModes = listOf(
                        Triple(ThemeMode.LIGHT, "Светлая", Icons.Rounded.LightMode),
                        Triple(ThemeMode.DARK, "Тёмная", Icons.Rounded.DarkMode),
                        Triple(ThemeMode.SYSTEM, "Система", Icons.Rounded.BrightnessAuto)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                    ) {
                        themeModes.forEachIndexed { index, (mode, label, icon) ->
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
                                    text = label,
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
                            title = "Material You (Динамические цвета)",
                            subtitle = "Адаптирует цвета под обои Pixel / Android 12+",
                            checked = settings.dynamicColor,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(dynamicColor = enabled) }
                            }
                        )
                    }

                    if (!settings.dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                        Text(
                            text = "Фирменная палитра",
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
                                        text = pal.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    SettingsSwitchRow(
                        title = "AMOLED Чёрный фон",
                        subtitle = "Истинно чёрный фон в тёмной теме",
                        checked = settings.amoledDark,
                        onCheckedChange = { enabled -> onUpdateSettings { it.copy(amoledDark = enabled) } }
                    )
                }
            }

            // 3. Feed & Fullscreen Viewer Settings
            item {
                SettingsGroupCard(
                    title = "Лента и просмотрщик",
                    icon = { Icon(Icons.Rounded.Tune, contentDescription = null) }
                ) {
                    Text(
                        text = "Колонок в сетке (телефон)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                        listOf(2, 3, 4).forEach { cols ->
                            FilterChip(
                                selected = settings.gridColumns == cols,
                                onClick = { onUpdateSettings { it.copy(gridColumns = cols) } },
                                label = { Text("$cols кол.") },
                                shape = CircleShape
                            )
                        }
                    }

                    SettingsSwitchRow(
                        title = "Каскадная сетка (Masonry)",
                        subtitle = "Сохранять оригинальные пропорции артов в ленте",
                        checked = settings.staggeredGrid,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(staggeredGrid = it) } }
                    )

                    SettingsSwitchRow(
                        title = "Значки на карточках",
                        subtitle = "Показывать рейтинг, статус скачивания и быстрое избранное",
                        checked = settings.showCardBadges,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(showCardBadges = it) } }
                    )

                    SettingsSwitchRow(
                        title = "Кнопка случайного арта",
                        subtitle = "Показывать плавающую кнопку рандомного поста в ленте",
                        checked = !settings.hideRandomFab,
                        onCheckedChange = { show -> onUpdateSettings { s -> s.copy(hideRandomFab = !show) } }
                    )

                    SettingsSwitchRow(
                        title = "Открывать оригиналы (HD) сразу",
                        subtitle = "Максимальное качество в просмотрщике (больше трафика)",
                        checked = settings.preferOriginalInViewer,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(preferOriginalInViewer = it) } }
                    )

                    SettingsSwitchRow(
                        title = "Автовоспроизведение видео",
                        subtitle = "Запускать MP4 / WebM автоматически в полноэкранном режиме",
                        checked = settings.autoPlayVideo,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(autoPlayVideo = it) } }
                    )

                    SettingsSwitchRow(
                        title = "Видео без звука по умолчанию",
                        subtitle = "Удобно для тихого просмотра — звук включается одним тапом",
                        checked = settings.videoMutedByDefault,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(videoMutedByDefault = it) } }
                    )

                    Text(
                        text = "Интервал слайд-шоу",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs)) {
                        listOf(2, 4, 6, 10).forEach { sec ->
                            FilterChip(
                                selected = settings.slideshowIntervalSeconds == sec,
                                onClick = { onUpdateSettings { it.copy(slideshowIntervalSeconds = sec) } },
                                label = { Text("${sec}с") },
                                shape = CircleShape
                            )
                        }
                    }
                }
            }

            // 4. Privacy & Safety
            item {
                SettingsGroupCard(
                    title = "Приватность",
                    icon = { Icon(Icons.Rounded.Security, contentDescription = null) }
                ) {
                    SettingsSwitchRow(
                        title = "Режим размытия ленты",
                        subtitle = "Блюрит превью в ленте и избранном (также переключается в шапке)",
                        checked = settings.privacyBlurEnabled,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(privacyBlurEnabled = it) } }
                    )
                    SettingsSwitchRow(
                        title = "Скрыть экран в недавних (FLAG_SECURE)",
                        subtitle = "Скрывает превью приложения в переключателе задач и блокирует скриншоты",
                        checked = settings.flagSecureEnabled,
                        onCheckedChange = { onUpdateSettings { s -> s.copy(flagSecureEnabled = it) } }
                    )
                }
            }

            // 5. Global Blacklist
            item {
                SettingsGroupCard(
                    title = "Чёрный список тегов",
                    icon = { Icon(Icons.Rounded.Block, contentDescription = null) }
                ) {
                    Text(
                        text = "Эти теги автоматически исключаются из всех поисковых запросов и ленты.",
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
                            placeholder = { Text("Добавить тег...") },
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
                            Icon(Icons.Rounded.Add, contentDescription = "Добавить")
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
                                        Icon(Icons.Rounded.Close, contentDescription = "Убрать", modifier = Modifier.size(16.dp))
                                    },
                                    shape = CircleShape
                                )
                            }
                        }
                    }

                    val availablePresets = BlacklistPresets.filterNot { it in settings.blacklistTags }
                    if (availablePresets.isNotEmpty()) {
                        Text(
                            text = "Быстро добавить:",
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
                    title = "Хранилище и О приложении",
                    icon = { Icon(Icons.Rounded.CleaningServices, contentDescription = null) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Кэш изображений", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = formatBytes(state.cacheSizeBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(onClick = onClearCache, shape = CircleShape) {
                            Text("Очистить")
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

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format("%.1f МБ", bytes / (1024f * 1024f))
    bytes >= 1024L -> String.format("%.1f КБ", bytes / 1024f)
    else -> "$bytes Б"
}
