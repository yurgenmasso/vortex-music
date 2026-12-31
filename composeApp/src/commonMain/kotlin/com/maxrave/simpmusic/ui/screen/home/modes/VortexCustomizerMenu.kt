/*
 * Vortex Music
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.screen.home.modes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.Check
import com.maxrave.simpmusic.ui.icon.FormatListBulleted
import com.maxrave.simpmusic.ui.icon.LayoutGrid
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.Palette
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.Tune
import com.maxrave.simpmusic.ui.theme.LocalVortexThemeTone
import com.maxrave.simpmusic.ui.theme.VortexTheme
import com.maxrave.simpmusic.ui.theme.VortexThemeQuickSwitcher
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.appearance
import simpmusic.composeapp.generated.resources.sound_studio_title
import simpmusic.composeapp.generated.resources.switch_appearance_title
import simpmusic.composeapp.generated.resources.switch_layout_title
import simpmusic.composeapp.generated.resources.switch_view

private fun VortexViewMode.icon(): ImageVector =
    when (this) {
        VortexViewMode.MOSAIC -> SimpIcons.LayoutGrid
        VortexViewMode.FLOW -> SimpIcons.FormatListBulleted
        VortexViewMode.DECK -> SimpIcons.LibraryMusic
    }

/**
 * Two small, discreet header icon buttons (layout grid + palette) that open a single
 * compact customization menu with TWO independent sections:
 *  1. Change layout (MOSAIC / FLOW / DECK)
 *  2. Change appearance (Light / Dark / Blue / Green / Neutral)
 *
 * Switching never stops audio playback or reloads the app.
 */
@Composable
fun VortexHeaderModeAndThemeButtons(
    currentMode: VortexViewMode,
    currentTheme: VortexTheme,
    onSelectMode: (VortexViewMode) -> Unit,
    onSelectTheme: (VortexTheme) -> Unit,
    currentTone: Int = LocalVortexThemeTone.current,
    onSelectTone: (Int) -> Unit = {},
    onOpenSoundStudio: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val tint = MaterialTheme.colorScheme.onBackground

    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            IconButton(
                onClick = onOpenSoundStudio,
                modifier = Modifier.size(36.dp).clip(CircleShape),
            ) {
                Icon(
                    imageVector = SimpIcons.Tune,
                    contentDescription = stringResource(Res.string.sound_studio_title),
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(36.dp).clip(CircleShape),
            ) {
                Icon(
                    imageVector = SimpIcons.LayoutGrid,
                    contentDescription = stringResource(Res.string.switch_view),
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(36.dp).clip(CircleShape),
            ) {
                Icon(
                    imageVector = SimpIcons.Palette,
                    contentDescription = stringResource(Res.string.appearance),
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.widthIn(min = 276.dp, max = 312.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(Res.string.switch_layout_title),
                    style = typo().labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                )
                VortexViewMode.entries.forEach { mode ->
                    val selected = mode == currentMode
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                ).border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color =
                                        if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                ).clickable { onSelectMode(mode) }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = mode.icon(),
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(mode.titleRes),
                                style = typo().bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = stringResource(mode.descRes),
                                style = typo().labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = SimpIcons.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )

            Text(
                text = stringResource(Res.string.switch_appearance_title),
                style = typo().labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
            VortexThemeQuickSwitcher(
                selectedTheme = currentTheme,
                onSelectTheme = onSelectTheme,
                selectedTone = currentTone,
                onSelectTone = onSelectTone,
                showTitle = false,
            )
        }
    }
}

/**
 * Full 3-mode card selector for the Settings screen.
 */
@Composable
fun VortexViewModeSelector(
    selectedMode: VortexViewMode,
    onSelectMode: (VortexViewMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(Res.string.switch_layout_title),
            style = typo().titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VortexViewMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                            ).border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color =
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                shape = RoundedCornerShape(12.dp),
                            ).clickable { onSelectMode(mode) }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = mode.icon(),
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(mode.titleRes),
                        style = typo().labelMedium.copy(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
