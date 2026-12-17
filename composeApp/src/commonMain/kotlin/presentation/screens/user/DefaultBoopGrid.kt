package io.github.vrcmteam.vrcm.presentation.screens.user

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.request.ErrorResult
import coil3.request.ImageResult
import io.github.vrcmteam.vrcm.network.api.notification.data.DefaultBoopEmoji
import io.github.vrcmteam.vrcm.presentation.compoments.BoopEmojiImage
import io.github.vrcmteam.vrcm.presentation.compoments.BoopFilter
import io.github.vrcmteam.vrcm.presentation.compoments.info
import io.github.vrcmteam.vrcm.presentation.compoments.rememberBoopImages
import io.github.vrcmteam.vrcm.presentation.designsystem.*
import io.github.vrcmteam.vrcm.presentation.settings.locale.strings
import io.github.vrcmteam.vrcm.presentation.supports.AppIcons

@Composable
internal fun DefaultBoopGrid(
    recent: List<DefaultBoopEmoji>,
    selected: DefaultBoopEmoji?,
    enabled: Boolean,
    onSelect: (DefaultBoopEmoji?) -> Unit,
) {
    var filter by remember { mutableStateOf(BoopFilter.All) }
    var attempt by remember { mutableIntStateOf(0) }
    val images = rememberBoopImages(DefaultBoopEmoji.entries, attempt)
    val canRetry by remember(images) { derivedStateOf { images.values.any { it is ErrorResult } } }
    val options = remember(filter, recent) {
        when (filter) {
            BoopFilter.All -> DefaultBoopEmoji.entries
            BoopFilter.Recent -> recent
            else -> DefaultBoopEmoji.entries.filter { it.info.group == filter || it.info.season == filter }
        }
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BoopFilter.entries.forEach { category ->
                AppFilterChip(
                    selected = filter == category,
                    enabled = enabled,
                    onClick = { filter = category },
                    label = { AppText(category.label(strings), maxLines = 1) },
                )
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (options.isEmpty()) {
                AppText(
                    strings.boopRecentEmpty,
                    style = AppTheme.type.footnote,
                    color = AppTheme.colors.secondaryLabel,
                    textAlign = TextAlign.Center,
                )
            } else key(filter) {
                // Six columns at typical phone widths, preserving a 48 dp tap target on smaller screens.
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(48.dp),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(options, key = { it.id }) { emoji ->
                        BoopTile(emoji, images, selected == emoji, enabled) { onSelect(emoji) }
                    }
                }
            }
        }
        // Keep the outgoing choice visible even after scrolling or changing filters.
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (selected == null) {
                AppIcon(AppIcons.Tap, contentDescription = null, modifier = Modifier.size(24.dp))
            } else {
                BoopEmojiImage(selected, Modifier.size(28.dp), images)
            }
            AppText(
                text = selected?.info?.label?.invoke(strings) ?: strings.boopEmojiDefault,
                modifier = Modifier.weight(1f),
                style = AppTheme.type.footnoteEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (canRetry) {
                AppIconButton(onClick = { attempt++ }, enabled = enabled) {
                    AppIcon(AppIcons.Refresh, contentDescription = strings.retry, modifier = Modifier.size(20.dp))
                }
            }
            if (selected != null) {
                AppIconButton(onClick = { onSelect(null) }, enabled = enabled, style = AppButtonStyle.Gray) {
                    AppIcon(AppIcons.Close, contentDescription = strings.boopEmojiDefault, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun BoopTile(
    emoji: DefaultBoopEmoji,
    images: Map<String, ImageResult>,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val motion = AppTheme.motion
    val scale by animateFloatAsState(
        targetValue = if (isSelected && !motion.reduced) 1.1f else 1f,
        animationSpec = tween(motion.fastMs),
    )
    AppTooltipBox(tooltip = { AppText(emoji.info.label(strings)) }) {
        AppSurface(
            modifier = Modifier.aspectRatio(1f).semantics { selected = isSelected },
            shape = AppShapes.m,
            color = if (isSelected) AppTheme.colors.tintSoft else Color.Transparent,
            border = if (isSelected) BorderStroke(1.5.dp, AppTheme.colors.tint) else null,
            enabled = enabled,
            onClick = onClick,
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BoopEmojiImage(
                    emoji = emoji,
                    modifier = Modifier.size(36.dp).graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                    images = images,
                )
            }
        }
    }
}
