package com.semyqofu.exprule.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.semyqofu.exprule.R
import com.semyqofu.exprule.data.model.ContentSource
import com.semyqofu.exprule.ui.components.ExpruleMascotLogo
import com.semyqofu.exprule.ui.theme.MdSpacing

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OnboardingScreen(
    initialNsfwConfirmed: Boolean,
    hasRule34Keys: Boolean,
    hasGelbooruKeys: Boolean,
    onComplete: (selectedSources: List<ContentSource>, nsfwConfirmed: Boolean) -> Unit,
    onOpenRule34Auth: (selectedSources: List<ContentSource>, nsfwConfirmed: Boolean) -> Unit
) {
    val sfwSources = remember { ContentSource.entries.filter { !it.isNsfw } }
    val nsfwSources = remember { ContentSource.entries.filter { it.isNsfw } }

    var selected by remember {
        mutableStateOf(
            if (hasRule34Keys) {
                setOf(ContentSource.RULE34)
            } else {
                setOf(ContentSource.ZEROCHAN, ContentSource.ALCY)
            }
        )
    }
    var nsfwConfirmed by remember { mutableStateOf(initialNsfwConfirmed) }
    var pendingNsfwSource by remember { mutableStateOf<ContentSource?>(null) }

    fun toggle(source: ContentSource) {
        if (source in selected) {
            selected = selected - source
        } else if (source.isNsfw && !nsfwConfirmed) {
            pendingNsfwSource = source
        } else {
            selected = selected + source
        }
    }

    val needsKeysSelected = remember(selected, hasRule34Keys, hasGelbooruKeys) {
        selected.filter {
            (it == ContentSource.RULE34 && !hasRule34Keys) ||
                (it == ContentSource.GELBOORU && !hasGelbooruKeys)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MdSpacing.lg, vertical = MdSpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MdSpacing.md)
            ) {
                Spacer(Modifier.height(MdSpacing.sm))

                ExpruleMascotLogo(
                    size = 104.dp,
                    animateCookie = true
                )

                Text(
                    text = "Exprule",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(R.string.onboarding_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // SFW Sources Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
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
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_sources_sfw_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                        ) {
                            sfwSources.forEach { src ->
                                val isSelected = src in selected
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { toggle(src) },
                                    label = { Text(src.displayName) },
                                    leadingIcon = if (isSelected) {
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
                    }
                }

                // 18+ NSFW Sources Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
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
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "18+",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.settings_sources_nsfw_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(MdSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(MdSpacing.xxs)
                        ) {
                            nsfwSources.forEach { src ->
                                val isSelected = src in selected
                                val needsKey = (src == ContentSource.RULE34 && !hasRule34Keys) ||
                                    (src == ContentSource.GELBOORU && !hasGelbooruKeys)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { toggle(src) },
                                    label = { Text(src.displayName) },
                                    leadingIcon = when {
                                        isSelected -> {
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

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.onboarding_keys_note) + ": Rule34, Gelbooru",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = needsKeysSelected.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                R.string.settings_sources_no_auth_hint
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(MdSpacing.sm)
                        )
                    }
                }
            }

            // Bottom Action Area
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = MdSpacing.lg, vertical = MdSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MdSpacing.xs)
            ) {
                Button(
                    onClick = { onComplete(selected.toList(), nsfwConfirmed) },
                    enabled = selected.isNotEmpty(),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = when {
                            selected.isEmpty() -> stringResource(R.string.onboarding_pick_one)
                            selected.size == 1 -> stringResource(R.string.onboarding_start)
                            else -> stringResource(R.string.onboarding_start_count, selected.size)
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (selected.isNotEmpty()) {
                        Spacer(Modifier.width(MdSpacing.xs))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (!hasRule34Keys) {
                    TextButton(
                        onClick = {
                            onOpenRule34Auth(selected.toList(), nsfwConfirmed)
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_have_r34),
                            style = MaterialTheme.typography.labelLarge
                        )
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
                        nsfwConfirmed = true
                        selected = selected + src
                        pendingNsfwSource = null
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
}
