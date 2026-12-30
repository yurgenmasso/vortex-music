/*
 * Vortex Music (based on SimpMusic by maxrave-dev)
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
 * Open-book icon for the Audiolibros navigation item and empty state.
 */
@Suppress("CheckReturnValue")
val SimpIcons.Audiobooks: ImageVector
    get() {
        if (_Audiobooks != null) {
            return _Audiobooks!!
        }
        _Audiobooks =
            ImageVector
                .Builder(
                    name = "Audiobooks",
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
                        // Material Symbols "menu_book" rounded path
                        moveTo(12f, 6.5f)
                        curveTo(10.55f, 5.5f, 8.75f, 5f, 6.5f, 5f)
                        curveTo(4.85f, 5f, 3.4f, 5.35f, 2.2f, 6f)
                        curveTo(1.75f, 6.25f, 1.5f, 6.72f, 1.5f, 7.24f)
                        verticalLineTo(18.1f)
                        curveTo(1.5f, 19.05f, 2.42f, 19.68f, 3.3f, 19.32f)
                        curveTo(4.35f, 18.9f, 5.45f, 18.68f, 6.5f, 18.68f)
                        curveTo(8.55f, 18.68f, 10.25f, 19.15f, 11.55f, 20.02f)
                        curveTo(11.82f, 20.2f, 12.18f, 20.2f, 12.45f, 20.02f)
                        curveTo(13.75f, 19.15f, 15.45f, 18.68f, 17.5f, 18.68f)
                        curveTo(18.55f, 18.68f, 19.65f, 18.9f, 20.7f, 19.32f)
                        curveTo(21.58f, 19.68f, 22.5f, 19.05f, 22.5f, 18.1f)
                        verticalLineTo(7.24f)
                        curveTo(22.5f, 6.72f, 22.25f, 6.25f, 21.8f, 6f)
                        curveTo(20.6f, 5.35f, 19.15f, 5f, 17.5f, 5f)
                        curveTo(15.25f, 5f, 13.45f, 5.5f, 12f, 6.5f)
                        close()
                        moveTo(20.5f, 17.2f)
                        curveTo(19.55f, 16.85f, 18.55f, 16.68f, 17.5f, 16.68f)
                        curveTo(15.75f, 16.68f, 14.2f, 17.08f, 13f, 17.8f)
                        verticalLineTo(8.3f)
                        curveTo(14.15f, 7.45f, 15.65f, 7f, 17.5f, 7f)
                        curveTo(18.6f, 7f, 19.6f, 7.22f, 20.5f, 7.62f)
                        verticalLineTo(17.2f)
                        close()
                        moveTo(11f, 17.8f)
                        curveTo(9.8f, 17.08f, 8.25f, 16.68f, 6.5f, 16.68f)
                        curveTo(5.45f, 16.68f, 4.45f, 16.85f, 3.5f, 17.2f)
                        verticalLineTo(7.62f)
                        curveTo(4.4f, 7.22f, 5.4f, 7f, 6.5f, 7f)
                        curveTo(8.35f, 7f, 9.85f, 7.45f, 11f, 8.3f)
                        verticalLineTo(17.8f)
                        close()
                    }
                }.buildSimpIcon()
        return _Audiobooks!!
    }

private var _Audiobooks: ImageVector? = null
