/*
 * Vortex Music — Vortex Core Corporate Branding & Watermark Components (v1.7.0)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.ui.theme.typo
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.vortex_core_brand_tag
import simpmusic.composeapp.generated.resources.vortex_core_ecosystem_footer
import simpmusic.composeapp.generated.resources.vortex_core_logo

private const val WATERMARK_FADE_MS = 750
private const val WATERMARK_LAUNCH_SHOW_MS = 4_500L
private const val WATERMARK_PLAYBACK_INTERVAL_MS = 165_000L // 2 min 45 sec (2.5–3 min cadence)
private const val WATERMARK_PLAYBACK_SHOW_MS = 5_000L

/**
 * Lightweight, completely touch-transparent intermittent corporate watermark for Vortex Core.
 * - Appears for 4.5 seconds on app launch.
 * - While music is playing, fades in smoothly for 5 seconds every ~2.75 minutes.
 * Never intercepts pointer/touch events.
 */
@Composable
fun VortexCoreWatermarkOverlay(
    isMusicPlaying: Boolean,
    showOnLaunch: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var launchVisible by remember { mutableStateOf(false) }
    var playbackVisible by remember { mutableStateOf(false) }

    LaunchedEffect(showOnLaunch) {
        if (showOnLaunch) {
            launchVisible = true
            delay(WATERMARK_LAUNCH_SHOW_MS)
            launchVisible = false
        }
    }

    LaunchedEffect(isMusicPlaying) {
        if (!isMusicPlaying) {
            playbackVisible = false
            return@LaunchedEffect
        }
        while (true) {
            delay(WATERMARK_PLAYBACK_INTERVAL_MS)
            playbackVisible = true
            delay(WATERMARK_PLAYBACK_SHOW_MS)
            playbackVisible = false
        }
    }

    AnimatedVisibility(
        visible = launchVisible || playbackVisible,
        enter = fadeIn(animationSpec = tween(durationMillis = WATERMARK_FADE_MS)),
        exit = fadeOut(animationSpec = tween(durationMillis = WATERMARK_FADE_MS)),
        modifier = modifier,
    ) {
        Row(
            modifier =
                Modifier
                    .alpha(0.42f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f))
                    .border(
                        width = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(20.dp),
                    ).padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.vortex_core_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(16.dp),
            )
            Text(
                text = stringResource(Res.string.vortex_core_brand_tag),
                style = typo().labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact, refined ecosystem footer shown at the bottom of MOSAIC, FLOW, and DECK Home views.
 */
@Composable
fun VortexCoreEcosystemFooter(modifier: Modifier = Modifier) {
    // TODO: conectar enlace oficial del ecosistema Vortex / Voicenova en futura versión
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f))
                    .border(
                        width = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp),
                    ).padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.vortex_core_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(18.dp),
            )
            Text(
                text = stringResource(Res.string.vortex_core_ecosystem_footer),
                style = typo().labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                maxLines = 1,
            )
        }
    }
}
