/*
 * Vortex Music (based on SimpMusic by maxrave-dev)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.domain.data.entities.DownloadState
import com.maxrave.simpmusic.ui.icon.Download
import com.maxrave.simpmusic.ui.icon.DownloadForOffline
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.PlaylistAdd
import com.maxrave.simpmusic.ui.icon.SimpIcons
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.add_to_a_playlist
import simpmusic.composeapp.generated.resources.download
import simpmusic.composeapp.generated.resources.downloaded
import simpmusic.composeapp.generated.resources.downloading
import simpmusic.composeapp.generated.resources.equalizer

/**
 * Direct Download action button for Now Playing track rows (Android & Desktop).
 * Reflects not-downloaded, preparing/downloading, and downloaded states.
 */
@Composable
internal fun NowPlayingDownloadButton(
    downloadState: Int,
    onClick: () -> Unit,
    tint: Color = Color.White,
    containerColor: Color = Color.Transparent,
    buttonSize: Dp = 36.dp,
    iconSize: Dp = 24.dp,
) {
    val isDownloading =
        downloadState == DownloadState.STATE_PREPARING || downloadState == DownloadState.STATE_DOWNLOADING
    val isDownloaded = downloadState == DownloadState.STATE_DOWNLOADED
    val description =
        when {
            isDownloaded -> stringResource(Res.string.downloaded)
            isDownloading -> stringResource(Res.string.downloading)
            else -> stringResource(Res.string.download)
        }
    IconButton(
        onClick = onClick,
        shape = CircleShape,
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = containerColor,
                contentColor = if (isDownloaded) MaterialTheme.colorScheme.primary else tint,
            ),
        modifier = Modifier.size(buttonSize).clip(CircleShape),
    ) {
        if (isDownloading) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(iconSize - 2.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            Icon(
                imageVector = if (isDownloaded) SimpIcons.DownloadForOffline else SimpIcons.Download,
                contentDescription = description,
                tint = if (isDownloaded) MaterialTheme.colorScheme.primary else tint,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

/**
 * Direct Add-to-Playlist action button for Now Playing track rows (Android & Desktop).
 */
@Composable
internal fun NowPlayingAddToPlaylistButton(
    onClick: () -> Unit,
    tint: Color = Color.White,
    containerColor: Color = Color.Transparent,
    buttonSize: Dp = 36.dp,
    iconSize: Dp = 24.dp,
) {
    IconButton(
        onClick = onClick,
        shape = CircleShape,
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = containerColor,
                contentColor = tint,
            ),
        modifier = Modifier.size(buttonSize).clip(CircleShape),
    ) {
        Icon(
            imageVector = SimpIcons.PlaylistAdd,
            contentDescription = stringResource(Res.string.add_to_a_playlist),
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Direct Equalizer (EQ) button for Now Playing track rows (Android & Desktop).
 */
@Composable
internal fun NowPlayingEqualizerButton(
    onClick: () -> Unit,
    tint: Color = Color.White,
    containerColor: Color = Color.Transparent,
    buttonSize: Dp = 36.dp,
    iconSize: Dp = 24.dp,
) {
    IconButton(
        onClick = onClick,
        shape = CircleShape,
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = containerColor,
                contentColor = tint,
            ),
        modifier = Modifier.size(buttonSize).clip(CircleShape),
    ) {
        Icon(
            imageVector = SimpIcons.GraphicEq,
            contentDescription = stringResource(Res.string.equalizer),
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}
