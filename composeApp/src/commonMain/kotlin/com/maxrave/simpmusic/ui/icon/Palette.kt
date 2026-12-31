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
 * Clean palette icon for the compact appearance / 5-theme switcher.
 */
@Suppress("CheckReturnValue")
val SimpIcons.Palette: ImageVector
    get() {
        if (_Palette != null) {
            return _Palette!!
        }
        _Palette =
            ImageVector
                .Builder(
                    name = "Palette",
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
                        pathFillType = PathFillType.EvenOdd,
                    ) {
                        moveTo(12f, 2f)
                        curveTo(6.49f, 2f, 2f, 6.49f, 2f, 12f)
                        curveTo(2f, 17.51f, 6.49f, 22f, 12f, 22f)
                        curveTo(13.38f, 22f, 14.5f, 20.88f, 14.5f, 19.5f)
                        curveTo(14.5f, 18.89f, 14.27f, 18.3f, 13.86f, 17.85f)
                        curveTo(13.47f, 17.42f, 13.23f, 16.86f, 13.23f, 16.25f)
                        curveTo(13.23f, 14.87f, 14.35f, 13.75f, 15.73f, 13.75f)
                        horizontalLineTo(17.5f)
                        curveTo(20.0f, 13.75f, 22f, 11.75f, 22f, 9.25f)
                        curveTo(22f, 5.25f, 17.51f, 2f, 12f, 2f)
                        close()
                        // Dot 1
                        moveTo(6.5f, 13f)
                        curveTo(5.67f, 13f, 5f, 12.33f, 5f, 11.5f)
                        curveTo(5f, 10.67f, 5.67f, 10f, 6.5f, 10f)
                        curveTo(7.33f, 10f, 8f, 10.67f, 8f, 11.5f)
                        curveTo(8f, 12.33f, 7.33f, 13f, 6.5f, 13f)
                        close()
                        // Dot 2
                        moveTo(9.5f, 8.5f)
                        curveTo(8.67f, 8.5f, 8f, 7.83f, 8f, 7f)
                        curveTo(8f, 6.17f, 8.67f, 5.5f, 9.5f, 5.5f)
                        curveTo(10.33f, 5.5f, 11f, 6.17f, 11f, 7f)
                        curveTo(11f, 7.83f, 10.33f, 8.5f, 9.5f, 8.5f)
                        close()
                        // Dot 3
                        moveTo(14.5f, 8.5f)
                        curveTo(13.67f, 8.5f, 13f, 7.83f, 13f, 7f)
                        curveTo(13f, 6.17f, 13.67f, 5.5f, 14.5f, 5.5f)
                        curveTo(15.33f, 5.5f, 16f, 6.17f, 16f, 7f)
                        curveTo(16f, 7.83f, 15.33f, 8.5f, 14.5f, 8.5f)
                        close()
                        // Dot 4
                        moveTo(17.5f, 12f)
                        curveTo(16.67f, 12f, 16f, 11.33f, 16f, 10.5f)
                        curveTo(16f, 9.67f, 16.67f, 9f, 17.5f, 9f)
                        curveTo(18.33f, 9f, 19f, 9.67f, 19f, 10.5f)
                        curveTo(19f, 11.33f, 18.33f, 12f, 17.5f, 12f)
                        close()
                    }
                }.buildSimpIcon()
        return _Palette!!
    }

private var _Palette: ImageVector? = null
