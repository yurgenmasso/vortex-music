/*
 * Vortex Music
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.screen.home.modes

import androidx.compose.runtime.staticCompositionLocalOf
import org.jetbrains.compose.resources.StringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.view_mode_deck
import simpmusic.composeapp.generated.resources.view_mode_deck_desc
import simpmusic.composeapp.generated.resources.view_mode_flow
import simpmusic.composeapp.generated.resources.view_mode_flow_desc
import simpmusic.composeapp.generated.resources.view_mode_mosaic
import simpmusic.composeapp.generated.resources.view_mode_mosaic_desc

/** DataStore preference key for the active Vortex Music layout mode. */
const val VORTEX_VIEW_MODE_KEY = "vortex_view_mode"

/**
 * The 3 interchangeable visual interfaces sharing the exact same catalog,
 * playback engine, favorites, playlists, and downloads.
 */
enum class VortexViewMode(
    val id: String,
    val titleRes: StringResource,
    val descRes: StringResource,
) {
    MOSAIC(
        id = "MOSAIC",
        titleRes = Res.string.view_mode_mosaic,
        descRes = Res.string.view_mode_mosaic_desc,
    ),
    FLOW(
        id = "FLOW",
        titleRes = Res.string.view_mode_flow,
        descRes = Res.string.view_mode_flow_desc,
    ),
    DECK(
        id = "DECK",
        titleRes = Res.string.view_mode_deck,
        descRes = Res.string.view_mode_deck_desc,
    ),
}

fun String?.toVortexViewMode(): VortexViewMode =
    VortexViewMode.entries.firstOrNull { it.id.equals(this, ignoreCase = true) } ?: VortexViewMode.MOSAIC

val LocalVortexViewMode = staticCompositionLocalOf { VortexViewMode.MOSAIC }
