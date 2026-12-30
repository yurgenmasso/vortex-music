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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.vortex_theme_blue
import simpmusic.composeapp.generated.resources.vortex_theme_dark
import simpmusic.composeapp.generated.resources.vortex_theme_fuchsia
import simpmusic.composeapp.generated.resources.vortex_theme_light
import simpmusic.composeapp.generated.resources.vortex_theme_selector_title

/** DataStore preference key for the active Vortex Music visual theme. */
const val VORTEX_THEME_KEY = "vortex_theme_mode"

/**
 * The 4 visual themes supported by Vortex Music:
 * 1. [DARK]    — Deep black/navy background with cyan & violet accents from the Vortex logo.
 * 2. [LIGHT]   — Clean white background with dark text and blue/violet accents.
 * 3. [BLUE]    — Deep electric blue palette with high contrast.
 * 4. [FUCHSIA] — Vibrant yet readable fuchsia/magenta palette.
 */
enum class VortexTheme(
    val id: String,
    val labelRes: StringResource,
    val isDark: Boolean,
    val swatchBackground: Color,
    val swatchAccentPrimary: Color,
    val swatchAccentSecondary: Color,
) {
    DARK(
        id = "dark",
        labelRes = Res.string.vortex_theme_dark,
        isDark = true,
        swatchBackground = Color(0xFF080A12),
        swatchAccentPrimary = Color(0xFF29E3E3),
        swatchAccentSecondary = Color(0xFF9B6BFF),
    ),
    LIGHT(
        id = "light",
        labelRes = Res.string.vortex_theme_light,
        isDark = false,
        swatchBackground = Color(0xFFFFFFFF),
        swatchAccentPrimary = Color(0xFF2563EB),
        swatchAccentSecondary = Color(0xFF7C3AED),
    ),
    BLUE(
        id = "blue",
        labelRes = Res.string.vortex_theme_blue,
        isDark = true,
        swatchBackground = Color(0xFF061329),
        swatchAccentPrimary = Color(0xFF38BDF8),
        swatchAccentSecondary = Color(0xFF60A5FA),
    ),
    FUCHSIA(
        id = "fuchsia",
        labelRes = Res.string.vortex_theme_fuchsia,
        isDark = true,
        swatchBackground = Color(0xFF19061A),
        swatchAccentPrimary = Color(0xFFF43F9E),
        swatchAccentSecondary = Color(0xFFE879F9),
    ),
}

fun String?.toVortexTheme(): VortexTheme =
    VortexTheme.entries.firstOrNull { it.id.equals(this, ignoreCase = true) } ?: VortexTheme.DARK

val LocalVortexTheme = staticCompositionLocalOf { VortexTheme.DARK }

/**
 * High-contrast Material 3 [ColorScheme] for each of the 4 Vortex Music themes.
 */
fun VortexTheme.toColorScheme(): ColorScheme =
    when (this) {
        VortexTheme.DARK ->
            darkColorScheme(
                primary = Color(0xFF29E3E3),
                onPrimary = Color(0xFF002428),
                primaryContainer = Color(0xFF0E3C47),
                onPrimaryContainer = Color(0xFFA7F7F7),
                secondary = Color(0xFF9B6BFF),
                onSecondary = Color(0xFF1B0642),
                secondaryContainer = Color(0xFF2D185C),
                onSecondaryContainer = Color(0xFFE6D9FF),
                tertiary = Color(0xFFD946EF),
                onTertiary = Color(0xFF2D0036),
                tertiaryContainer = Color(0xFF4F125C),
                onTertiaryContainer = Color(0xFFFCD9FF),
                background = Color(0xFF070910),
                onBackground = Color(0xFFF3F6FF),
                surface = Color(0xFF0B0D19),
                onSurface = Color(0xFFF3F6FF),
                surfaceVariant = Color(0xFF1B2033),
                onSurfaceVariant = Color(0xFFB4BDD4),
                surfaceTint = Color(0xFF29E3E3),
                surfaceBright = Color(0xFF28304D),
                surfaceDim = Color(0xFF05060C),
                surfaceContainerLowest = Color(0xFF04050A),
                surfaceContainerLow = Color(0xFF101322),
                surfaceContainer = Color(0xFF15192B),
                surfaceContainerHigh = Color(0xFF1C2138),
                surfaceContainerHighest = Color(0xFF242B47),
                outline = Color(0xFF56607A),
                outlineVariant = Color(0xFF272E45),
                inverseSurface = Color(0xFFF0F4FF),
                inverseOnSurface = Color(0xFF121521),
                inversePrimary = Color(0xFF006B70),
                error = Color(0xFFFF6B81),
                onError = Color(0xFF3B000D),
                errorContainer = Color(0xFF6B0F23),
                onErrorContainer = Color(0xFFFFD9DF),
            )

        VortexTheme.LIGHT ->
            lightColorScheme(
                primary = Color(0xFF2563EB),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF0F296B),
                secondary = Color(0xFF7C3AED),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFEDE9FE),
                onSecondaryContainer = Color(0xFF32116B),
                tertiary = Color(0xFF0891B2),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFCFFAFE),
                onTertiaryContainer = Color(0xFF083344),
                background = Color(0xFFFFFFFF),
                onBackground = Color(0xFF11131C),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF11131C),
                surfaceVariant = Color(0xFFE6E9F5),
                onSurfaceVariant = Color(0xFF474E66),
                surfaceTint = Color(0xFF2563EB),
                surfaceBright = Color(0xFFFFFFFF),
                surfaceDim = Color(0xFFDADFF0),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF7F8FC),
                surfaceContainer = Color(0xFFF0F2FA),
                surfaceContainerHigh = Color(0xFFE6E9F5),
                surfaceContainerHighest = Color(0xFFDCE0F0),
                outline = Color(0xFF747D99),
                outlineVariant = Color(0xFFCDD3E6),
                inverseSurface = Color(0xFF1A1E2E),
                inverseOnSurface = Color(0xFFF5F7FF),
                inversePrimary = Color(0xFF93C5FD),
                error = Color(0xFFDC2626),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFFEE2E2),
                onErrorContainer = Color(0xFF7F1D1D),
            )

        VortexTheme.BLUE ->
            darkColorScheme(
                primary = Color(0xFF38BDF8),
                onPrimary = Color(0xFF002438),
                primaryContainer = Color(0xFF0D4478),
                onPrimaryContainer = Color(0xFFD6F1FF),
                secondary = Color(0xFF60A5FA),
                onSecondary = Color(0xFF04224A),
                secondaryContainer = Color(0xFF173B75),
                onSecondaryContainer = Color(0xFFDCEBFF),
                tertiary = Color(0xFF22D3EE),
                onTertiary = Color(0xFF00262E),
                tertiaryContainer = Color(0xFF0C4A5E),
                onTertiaryContainer = Color(0xFFCFFAFE),
                background = Color(0xFF061329),
                onBackground = Color(0xFFF0F6FF),
                surface = Color(0xFF081936),
                onSurface = Color(0xFFF0F6FF),
                surfaceVariant = Color(0xFF142E59),
                onSurfaceVariant = Color(0xFFAEC7E8),
                surfaceTint = Color(0xFF38BDF8),
                surfaceBright = Color(0xFF224682),
                surfaceDim = Color(0xFF040E1F),
                surfaceContainerLowest = Color(0xFF040D1C),
                surfaceContainerLow = Color(0xFF0C2042),
                surfaceContainer = Color(0xFF112952),
                surfaceContainerHigh = Color(0xFF183466),
                surfaceContainerHighest = Color(0xFF20427D),
                outline = Color(0xFF4B70A6),
                outlineVariant = Color(0xFF1E3A6B),
                inverseSurface = Color(0xFFEAF3FF),
                inverseOnSurface = Color(0xFF0A1B38),
                inversePrimary = Color(0xFF0284C7),
                error = Color(0xFFFF7A90),
                onError = Color(0xFF3D000F),
                errorContainer = Color(0xFF6E1126),
                onErrorContainer = Color(0xFFFFDAE0),
            )

        VortexTheme.FUCHSIA ->
            darkColorScheme(
                primary = Color(0xFFF43F9E),
                onPrimary = Color(0xFF2E001A),
                primaryContainer = Color(0xFF70144A),
                onPrimaryContainer = Color(0xFFFFD8EC),
                secondary = Color(0xFFE879F9),
                onSecondary = Color(0xFF32043B),
                secondaryContainer = Color(0xFF5B1B6B),
                onSecondaryContainer = Color(0xFFFCE4FF),
                tertiary = Color(0xFFFB7185),
                onTertiary = Color(0xFF38040E),
                tertiaryContainer = Color(0xFF6B1628),
                onTertiaryContainer = Color(0xFFFFDCE1),
                background = Color(0xFF19061A),
                onBackground = Color(0xFFFFF0FA),
                surface = Color(0xFF220924),
                onSurface = Color(0xFFFFF0FA),
                surfaceVariant = Color(0xFF3E1642),
                onSurfaceVariant = Color(0xFFE4B4DA),
                surfaceTint = Color(0xFFF43F9E),
                surfaceBright = Color(0xFF592261),
                surfaceDim = Color(0xFF120413),
                surfaceContainerLowest = Color(0xFF100312),
                surfaceContainerLow = Color(0xFF2B0C2E),
                surfaceContainer = Color(0xFF36113A),
                surfaceContainerHigh = Color(0xFF44174A),
                surfaceContainerHighest = Color(0xFF541E5C),
                outline = Color(0xFF9C5992),
                outlineVariant = Color(0xFF522052),
                inverseSurface = Color(0xFFFFECF8),
                inverseOnSurface = Color(0xFF2A0B2B),
                inversePrimary = Color(0xFFC0267A),
                error = Color(0xFFFF8095),
                onError = Color(0xFF3E0010),
                errorContainer = Color(0xFF75152C),
                onErrorContainer = Color(0xFFFFDCE2),
            )
    }

/**
 * Full 4-theme card selector for the Settings screen.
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                            ).border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(14.dp),
                            ).clickable { onSelectTheme(theme) }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(theme.swatchBackground)
                                .border(
                                    width = 2.5.dp,
                                    brush =
                                        Brush.linearGradient(
                                            listOf(theme.swatchAccentPrimary, theme.swatchAccentSecondary),
                                        ),
                                    shape = CircleShape,
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(theme.swatchAccentPrimary),
                        )
                    }
                    Text(
                        text = stringResource(theme.labelRes),
                        style = typo().bodySmall.copy(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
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
 * Compact 1-tap theme switcher strip for quick access (e.g. inside the Home header menu).
 */
@Composable
fun VortexThemeQuickSwitcher(
    selectedTheme: VortexTheme,
    onSelectTheme: (VortexTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(Res.string.vortex_theme_selector_title),
            style = typo().labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTheme(theme) }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(theme.swatchBackground)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.5.dp,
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
                                    .size(if (isSelected) 12.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(theme.swatchAccentPrimary),
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(theme.labelRes).substringBefore(" "),
                        style = typo().labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
