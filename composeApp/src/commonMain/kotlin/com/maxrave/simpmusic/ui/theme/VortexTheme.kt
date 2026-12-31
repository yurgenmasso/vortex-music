/*
 * Vortex Music (based on SimpMusic by maxrave-dev)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.vortex_theme_blue
import simpmusic.composeapp.generated.resources.vortex_theme_dark
import simpmusic.composeapp.generated.resources.vortex_theme_green
import simpmusic.composeapp.generated.resources.vortex_theme_light
import simpmusic.composeapp.generated.resources.vortex_theme_neutral
import simpmusic.composeapp.generated.resources.vortex_theme_selector_title

/** DataStore preference key for the active Vortex Music visual theme. */
const val VORTEX_THEME_KEY = "vortex_theme_mode"

/**
 * The 5 sober, discreet, high-legibility visual themes supported by Vortex Music:
 * 1. [LIGHT]   — Clean soft white background with slate ink and muted blue accent.
 * 2. [DARK]    — Deep charcoal background with restrained teal-slate accent.
 * 3. [BLUE]    — Deep midnight navy palette with calm steel-blue accent.
 * 4. [GREEN]   — Deep forest charcoal palette with understated sage-emerald accent.
 * 5. [NEUTRAL] — Warm graphite/stone palette with soft sand accent.
 */
enum class VortexTheme(
    val id: String,
    val labelRes: StringResource,
    val isDark: Boolean,
    val swatchBackground: Color,
    val swatchAccentPrimary: Color,
    val swatchAccentSecondary: Color,
) {
    LIGHT(
        id = "light",
        labelRes = Res.string.vortex_theme_light,
        isDark = false,
        swatchBackground = Color(0xFFFAFAFA),
        swatchAccentPrimary = Color(0xFF335C9E),
        swatchAccentSecondary = Color(0xFF5D769E),
    ),
    DARK(
        id = "dark",
        labelRes = Res.string.vortex_theme_dark,
        isDark = true,
        swatchBackground = Color(0xFF0D0F14),
        swatchAccentPrimary = Color(0xFF5FA8C4),
        swatchAccentSecondary = Color(0xFF7B8FA8),
    ),
    BLUE(
        id = "blue",
        labelRes = Res.string.vortex_theme_blue,
        isDark = true,
        swatchBackground = Color(0xFF0B1526),
        swatchAccentPrimary = Color(0xFF5A9CE6),
        swatchAccentSecondary = Color(0xFF7BA9D9),
    ),
    GREEN(
        id = "green",
        labelRes = Res.string.vortex_theme_green,
        isDark = true,
        swatchBackground = Color(0xFF0B1914),
        swatchAccentPrimary = Color(0xFF4FB88A),
        swatchAccentSecondary = Color(0xFF74B89B),
    ),
    NEUTRAL(
        id = "neutral",
        labelRes = Res.string.vortex_theme_neutral,
        isDark = true,
        swatchBackground = Color(0xFF171615),
        swatchAccentPrimary = Color(0xFFC2A886),
        swatchAccentSecondary = Color(0xFFA89984),
    ),
}

fun String?.toVortexTheme(): VortexTheme =
    VortexTheme.entries.firstOrNull { it.id.equals(this, ignoreCase = true) } ?: VortexTheme.DARK

val LocalVortexTheme = staticCompositionLocalOf { VortexTheme.DARK }

/**
 * Sober, legible Material 3 [ColorScheme] for each of the 5 Vortex Music themes.
 * Avoids neon hues and harsh contrast in favor of calm, enduring readability.
 */
fun VortexTheme.toColorScheme(): ColorScheme =
    when (this) {
        VortexTheme.LIGHT ->
            lightColorScheme(
                primary = Color(0xFF335C9E),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE3EAF5),
                onPrimaryContainer = Color(0xFF1A335C),
                secondary = Color(0xFF5D769E),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFEAEFF6),
                onSecondaryContainer = Color(0xFF28374F),
                tertiary = Color(0xFF4B7570),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFE2ECEA),
                onTertiaryContainer = Color(0xFF1F3B38),
                background = Color(0xFFFAFAFA),
                onBackground = Color(0xFF1B1E24),
                surface = Color(0xFFFAFAFA),
                onSurface = Color(0xFF1B1E24),
                surfaceVariant = Color(0xFFECEEF2),
                onSurfaceVariant = Color(0xFF525866),
                surfaceTint = Color(0xFF335C9E),
                surfaceBright = Color(0xFFFFFFFF),
                surfaceDim = Color(0xFFE1E4EA),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF5F6F8),
                surfaceContainer = Color(0xFFEFF1F5),
                surfaceContainerHigh = Color(0xFFE8EBF0),
                surfaceContainerHighest = Color(0xFFE0E4EB),
                outline = Color(0xFF838A98),
                outlineVariant = Color(0xFFD2D7E0),
                inverseSurface = Color(0xFF252932),
                inverseOnSurface = Color(0xFFF2F4F7),
                inversePrimary = Color(0xFF9EB9E6),
                error = Color(0xFFB43C3C),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFF7E4E4),
                onErrorContainer = Color(0xFF5C1B1B),
            )

        VortexTheme.DARK ->
            darkColorScheme(
                primary = Color(0xFF5FA8C4),
                onPrimary = Color(0xFF0A2430),
                primaryContainer = Color(0xFF1C3845),
                onPrimaryContainer = Color(0xFFCDE8F2),
                secondary = Color(0xFF7B8FA8),
                onSecondary = Color(0xFF121C29),
                secondaryContainer = Color(0xFF232C38),
                onSecondaryContainer = Color(0xFFD5DFEB),
                tertiary = Color(0xFF78A39B),
                onTertiary = Color(0xFF102622),
                tertiaryContainer = Color(0xFF1E3632),
                onTertiaryContainer = Color(0xFFCDE0DC),
                background = Color(0xFF0D0F14),
                onBackground = Color(0xFFECEFF4),
                surface = Color(0xFF11141B),
                onSurface = Color(0xFFECEFF4),
                surfaceVariant = Color(0xFF1E232E),
                onSurfaceVariant = Color(0xFF9DA6B8),
                surfaceTint = Color(0xFF5FA8C4),
                surfaceBright = Color(0xFF2A303E),
                surfaceDim = Color(0xFF0A0C10),
                surfaceContainerLowest = Color(0xFF090B0F),
                surfaceContainerLow = Color(0xFF14171F),
                surfaceContainer = Color(0xFF191D27),
                surfaceContainerHigh = Color(0xFF202531),
                surfaceContainerHighest = Color(0xFF282E3D),
                outline = Color(0xFF4F5869),
                outlineVariant = Color(0xFF2A303E),
                inverseSurface = Color(0xFFE6EAF0),
                inverseOnSurface = Color(0xFF171A21),
                inversePrimary = Color(0xFF2D6B82),
                error = Color(0xFFD97878),
                onError = Color(0xFF3A1010),
                errorContainer = Color(0xFF592222),
                onErrorContainer = Color(0xFFF5DADA),
            )

        VortexTheme.BLUE ->
            darkColorScheme(
                primary = Color(0xFF5A9CE6),
                onPrimary = Color(0xFF0A203A),
                primaryContainer = Color(0xFF183659),
                onPrimaryContainer = Color(0xFFCFE3FA),
                secondary = Color(0xFF7BA9D9),
                onSecondary = Color(0xFF102438),
                secondaryContainer = Color(0xFF1C304A),
                onSecondaryContainer = Color(0xFFD4E4F5),
                tertiary = Color(0xFF68A8B8),
                onTertiary = Color(0xFF0C252C),
                tertiaryContainer = Color(0xFF193740),
                onTertiaryContainer = Color(0xFFCBE5EB),
                background = Color(0xFF0B1526),
                onBackground = Color(0xFFEBF1FA),
                surface = Color(0xFF0E1B30),
                onSurface = Color(0xFFEBF1FA),
                surfaceVariant = Color(0xFF192B47),
                onSurfaceVariant = Color(0xFF9EB3D1),
                surfaceTint = Color(0xFF5A9CE6),
                surfaceBright = Color(0xFF253C61),
                surfaceDim = Color(0xFF08101E),
                surfaceContainerLowest = Color(0xFF070E1A),
                surfaceContainerLow = Color(0xFF101F38),
                surfaceContainer = Color(0xFF152745),
                surfaceContainerHigh = Color(0xFF1B3054),
                surfaceContainerHighest = Color(0xFF223B66),
                outline = Color(0xFF47648A),
                outlineVariant = Color(0xFF243A5E),
                inverseSurface = Color(0xFFE6EEF7),
                inverseOnSurface = Color(0xFF122038),
                inversePrimary = Color(0xFF2C64A3),
                error = Color(0xFFD97D8A),
                onError = Color(0xFF3A1018),
                errorContainer = Color(0xFF5C222D),
                onErrorContainer = Color(0xFFF5DCE0),
            )

        VortexTheme.GREEN ->
            darkColorScheme(
                primary = Color(0xFF4FB88A),
                onPrimary = Color(0xFF08291B),
                primaryContainer = Color(0xFF173D2D),
                onPrimaryContainer = Color(0xFFC7EDE0),
                secondary = Color(0xFF74B89B),
                onSecondary = Color(0xFF0F2B20),
                secondaryContainer = Color(0xFF1D352B),
                onSecondaryContainer = Color(0xFFCFE8DD),
                tertiary = Color(0xFF8AA87C),
                onTertiary = Color(0xFF1C2915),
                tertiaryContainer = Color(0xFF2A3823),
                onTertiaryContainer = Color(0xFFD9E6D3),
                background = Color(0xFF0B1914),
                onBackground = Color(0xFFEAF2EE),
                surface = Color(0xFF0F201A),
                onSurface = Color(0xFFEAF2EE),
                surfaceVariant = Color(0xFF1A3129),
                onSurfaceVariant = Color(0xFF9AB8AC),
                surfaceTint = Color(0xFF4FB88A),
                surfaceBright = Color(0xFF26453A),
                surfaceDim = Color(0xFF08120E),
                surfaceContainerLowest = Color(0xFF07100D),
                surfaceContainerLow = Color(0xFF11241D),
                surfaceContainer = Color(0xFF162C24),
                surfaceContainerHigh = Color(0xFF1C362C),
                surfaceContainerHighest = Color(0xFF234237),
                outline = Color(0xFF466E5E),
                outlineVariant = Color(0xFF244036),
                inverseSurface = Color(0xFFE4EFEA),
                inverseOnSurface = Color(0xFF11241D),
                inversePrimary = Color(0xFF267855),
                error = Color(0xFFD9807A),
                onError = Color(0xFF3A1210),
                errorContainer = Color(0xFF5C2623),
                onErrorContainer = Color(0xFFF5DEDC),
            )

        VortexTheme.NEUTRAL ->
            darkColorScheme(
                primary = Color(0xFFC2A886),
                onPrimary = Color(0xFF2B2012),
                primaryContainer = Color(0xFF3D3326),
                onPrimaryContainer = Color(0xFFEDE2D1),
                secondary = Color(0xFFA89984),
                onSecondary = Color(0xFF241E16),
                secondaryContainer = Color(0xFF332E27),
                onSecondaryContainer = Color(0xFFE6DED3),
                tertiary = Color(0xFF9EA69A),
                onTertiary = Color(0xFF1E241C),
                tertiaryContainer = Color(0xFF2E332C),
                onTertiaryContainer = Color(0xFFDFE3DC),
                background = Color(0xFF171615),
                onBackground = Color(0xFFF0EDE8),
                surface = Color(0xFF1C1B19),
                onSurface = Color(0xFFF0EDE8),
                surfaceVariant = Color(0xFF2B2926),
                onSurfaceVariant = Color(0xFFB3ADA3),
                surfaceTint = Color(0xFFC2A886),
                surfaceBright = Color(0xFF3A3733),
                surfaceDim = Color(0xFF121110),
                surfaceContainerLowest = Color(0xFF100F0E),
                surfaceContainerLow = Color(0xFF1F1E1C),
                surfaceContainer = Color(0xFF252321),
                surfaceContainerHigh = Color(0xFF2E2C29),
                surfaceContainerHighest = Color(0xFF383531),
                outline = Color(0xFF69645C),
                outlineVariant = Color(0xFF36332F),
                inverseSurface = Color(0xFFEDEAE4),
                inverseOnSurface = Color(0xFF211F1D),
                inversePrimary = Color(0xFF7A6344),
                error = Color(0xFFD68176),
                onError = Color(0xFF38130E),
                errorContainer = Color(0xFF572620),
                onErrorContainer = Color(0xFFF2DDD9),
            )
    }

/**
 * Full 5-theme card selector for the Settings screen.
 */
@Composable
fun VortexThemeSelector(
    selectedTheme: VortexTheme,
    onSelectTheme: (VortexTheme) -> Unit,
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
            text = stringResource(Res.string.vortex_theme_selector_title),
            style = typo().titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VortexTheme.entries.forEach { theme ->
                val isSelected = theme == selectedTheme
                val borderColor =
                    if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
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
                                color = borderColor,
                                shape = RoundedCornerShape(12.dp),
                            ).clickable { onSelectTheme(theme) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    VortexThemeSwatchCircle(theme = theme, isSelected = isSelected, sizeDp = 28)
                    Text(
                        text = stringResource(theme.labelRes),
                        style = typo().labelSmall.copy(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Compact 1-tap 5-theme circular swatch strip for quick access inside menus.
 */
@Composable
fun VortexThemeQuickSwitcher(
    selectedTheme: VortexTheme,
    onSelectTheme: (VortexTheme) -> Unit,
    showTitle: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showTitle) {
            Text(
                text = stringResource(Res.string.vortex_theme_selector_title),
                style = typo().labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VortexTheme.entries.forEach { theme ->
                val isSelected = theme == selectedTheme
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTheme(theme) }
                            .padding(horizontal = 2.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    VortexThemeSwatchCircle(theme = theme, isSelected = isSelected, sizeDp = 28)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(theme.labelRes),
                        style = typo().labelSmall.copy(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun VortexThemeSwatchCircle(
    theme: VortexTheme,
    isSelected: Boolean,
    sizeDp: Int = 28,
) {
    Box(
        modifier =
            Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(theme.swatchBackground)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color =
                        if (isSelected) {
                            theme.swatchAccentPrimary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    shape = CircleShape,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size((if (isSelected) sizeDp * 0.42f else sizeDp * 0.30f).dp)
                    .clip(CircleShape)
                    .background(theme.swatchAccentPrimary),
        )
    }
}
