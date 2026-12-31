/*
 * Vortex Music
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Sparkles / AI icon for the IA navigation item and empty state.
 */
@Suppress("CheckReturnValue")
val SimpIcons.VortexAi: ImageVector
    get() {
        if (_VortexAi != null) {
            return _VortexAi!!
        }
        _VortexAi =
            ImageVector
                .Builder(
                    name = "VortexAi",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                ).apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.NonZero,
                    ) {
                        // Main 4-point sparkle
                        moveTo(9.5f, 4f)
                        lineTo(11.35f, 8.65f)
                        lineTo(16f, 10.5f)
                        lineTo(11.35f, 12.35f)
                        lineTo(9.5f, 17f)
                        lineTo(7.65f, 12.35f)
                        lineTo(3f, 10.5f)
                        lineTo(7.65f, 8.65f)
                        close()
                        // Upper-right small sparkle
                        moveTo(18f, 3f)
                        lineTo(18.95f, 5.05f)
                        lineTo(21f, 6f)
                        lineTo(18.95f, 6.95f)
                        lineTo(18f, 9f)
                        lineTo(17.05f, 6.95f)
                        lineTo(15f, 6f)
                        lineTo(17.05f, 5.05f)
                        close()
                        // Lower-right medium sparkle
                        moveTo(17.5f, 13.5f)
                        lineTo(18.75f, 16.25f)
                        lineTo(21.5f, 17.5f)
                        lineTo(18.75f, 18.75f)
                        lineTo(17.5f, 21.5f)
                        lineTo(16.25f, 18.75f)
                        lineTo(13.5f, 17.5f)
                        lineTo(16.25f, 16.25f)
                        close()
                    }
                }.buildSimpIcon()
        return _VortexAi!!
    }

private var _VortexAi: ImageVector? = null
