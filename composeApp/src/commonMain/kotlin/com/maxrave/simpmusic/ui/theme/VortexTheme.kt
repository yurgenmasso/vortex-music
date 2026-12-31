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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.KeyboardArrowLeft
import com.maxrave.simpmusic.ui.icon.KeyboardArrowRight
import com.maxrave.simpmusic.ui.icon.SimpIcons
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.vortex_theme_blue
import simpmusic.composeapp.generated.resources.vortex_theme_dark
import simpmusic.composeapp.generated.resources.vortex_theme_graphite
import simpmusic.composeapp.generated.resources.vortex_theme_green
import simpmusic.composeapp.generated.resources.vortex_theme_indigo
import simpmusic.composeapp.generated.resources.vortex_theme_light
import simpmusic.composeapp.generated.resources.vortex_theme_neutral
import simpmusic.composeapp.generated.resources.vortex_theme_petrol
import simpmusic.composeapp.generated.resources.vortex_theme_sand
import simpmusic.composeapp.generated.resources.vortex_theme_selector_title
import simpmusic.composeapp.generated.resources.vortex_theme_tone_deeper
import simpmusic.composeapp.generated.resources.vortex_theme_tone_label
import simpmusic.composeapp.generated.resources.vortex_theme_tone_softer
import simpmusic.composeapp.generated.resources.vortex_theme_wine

/** DataStore preference key for the active Vortex Music visual theme. */
const val VORTEX_THEME_KEY = "vortex_theme_mode"

/** DataStore preference key for the independent tone/intensity level (0..4). */
const val VORTEX_THEME_TONE_KEY = "vortex_theme_tone"

const val VORTEX_THEME_TONE_MIN = 0
const val VORTEX_THEME_TONE_MAX = 4
const val VORTEX_THEME_TONE_DEFAULT = 2

/**
 * The 10 sober, discreet, high-legibility visual themes supported by Vortex Music:
 * 1.  [LIGHT]    — Clean soft white background with slate ink and muted blue accent.
 * 2.  [DARK]     — Deep charcoal background with restrained teal-slate accent.
 * 3.  [BLUE]     — Deep midnight navy palette with calm steel-blue accent.
 * 4.  [GREEN]    — Deep forest charcoal palette with understated sage-emerald accent.
 * 5.  [NEUTRAL]  — Warm graphite/stone palette with soft sand accent.
 * 6.  [INDIGO]   — Sober bluish-violet palette with soft periwinkle accent.
 * 7.  [WINE]     — Elegant burgundy/terracotta palette with warm rose-clay accent.
 * 8.  [SAND]     — Soft warm paper/amber light palette with bronze-sepia accent.
 * 9.  [PETROL]   — Deep teal-petrol palette with calm cyan-slate accent.
 * 10. [GRAPHITE] — Modern slate-gray palette with crisp silver-steel accent.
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
    INDIGO(
        id = "indigo",
        labelRes = Res.string.vortex_theme_indigo,
        isDark = true,
        swatchBackground = Color(0xFF101122),
        swatchAccentPrimary = Color(0xFF7C83E0),
        swatchAccentSecondary = Color(0xFF9BA1E8),
    ),
    WINE(
        id = "wine",
        labelRes = Res.string.vortex_theme_wine,
        isDark = true,
        swatchBackground = Color(0xFF1A0E12),
        swatchAccentPrimary = Color(0xFFC96A7B),
        swatchAccentSecondary = Color(0xFFD48A97),
    ),
    SAND(
        id = "sand",
        labelRes = Res.string.vortex_theme_sand,
        isDark = false,
        swatchBackground = Color(0xFFF6F1E6),
        swatchAccentPrimary = Color(0xFF9A6D3B),
        swatchAccentSecondary = Color(0xFFB38B5D),
    ),
    PETROL(
        id = "petrol",
        labelRes = Res.string.vortex_theme_petrol,
        isDark = true,
        swatchBackground = Color(0xFF0B181C),
        swatchAccentPrimary = Color(0xFF4CA8B8),
        swatchAccentSecondary = Color(0xFF72BCC9),
    ),
    GRAPHITE(
        id = "graphite",
        labelRes = Res.string.vortex_theme_graphite,
        isDark = true,
        swatchBackground = Color(0xFF14171A),
        swatchAccentPrimary = Color(0xFF8FA1B3),
        swatchAccentSecondary = Color(0xFFA4B3C2),
    ),
}

fun String?.toVortexTheme(): VortexTheme =
    VortexTheme.entries.firstOrNull { it.id.equals(this, ignoreCase = true) } ?: VortexTheme.DARK

fun String?.toVortexThemeTone(): Int =
    this?.toIntOrNull()?.coerceIn(VORTEX_THEME_TONE_MIN, VORTEX_THEME_TONE_MAX) ?: VORTEX_THEME_TONE_DEFAULT

val LocalVortexTheme = staticCompositionLocalOf { VortexTheme.DARK }
val LocalVortexThemeTone = staticCompositionLocalOf { VORTEX_THEME_TONE_DEFAULT }

/**
 * Sober, legible Material 3 [ColorScheme] for each of the 10 Vortex Music themes,
 * modulated in real time by [toneLevel] (0 = softer, 2 = balanced default, 4 = deeper).
 */
fun VortexTheme.toColorScheme(toneLevel: Int = VORTEX_THEME_TONE_DEFAULT): ColorScheme {
    val base = toBaseColorScheme()
    val clamped = toneLevel.coerceIn(VORTEX_THEME_TONE_MIN, VORTEX_THEME_TONE_MAX)
    if (clamped == VORTEX_THEME_TONE_DEFAULT) return base

    val delta = clamped - VORTEX_THEME_TONE_DEFAULT // -2, -1, +1, +2
    val strength = kotlin.math.abs(delta) * 0.22f // 0.22f or 0.44f

    val targetColor: Color =
        when (this) {
            VortexTheme.LIGHT -> if (delta < 0) Color(0xFFFFFFFF) else Color(0xFFD2D7E0)
            VortexTheme.SAND -> if (delta < 0) Color(0xFFFCF9F3) else Color(0xFFDFD2BC)
            VortexTheme.DARK -> if (delta < 0) Color(0xFF232730) else Color(0xFF020305)
            else -> if (delta < 0) Color(0xFF2B303A) else Color(0xFF030508)
        }

    fun shiftSurface(c: Color, factor: Float = strength): Color = lerp(c, targetColor, factor)

    return base.copy(
        background = shiftSurface(base.background, strength),
        surface = shiftSurface(base.surface, strength),
        surfaceVariant = shiftSurface(base.surfaceVariant, strength * 0.85f),
        surfaceBright = shiftSurface(base.surfaceBright, strength * 0.7f),
        surfaceDim = shiftSurface(base.surfaceDim, strength),
        surfaceContainerLowest = shiftSurface(base.surfaceContainerLowest, strength),
        surfaceContainerLow = shiftSurface(base.surfaceContainerLow, strength * 0.9f),
        surfaceContainer = shiftSurface(base.surfaceContainer, strength * 0.85f),
        surfaceContainerHigh = shiftSurface(base.surfaceContainerHigh, strength * 0.8f),
        surfaceContainerHighest = shiftSurface(base.surfaceContainerHighest, strength * 0.75f),
        primaryContainer =
            if (isDark && delta > 0) {
                lerp(base.primaryContainer, base.primary, strength * 0.25f)
            } else {
                shiftSurface(base.primaryContainer, strength * 0.4f)
            },
    )
}

private fun VortexTheme.toBaseColorScheme(): ColorScheme =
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

        VortexTheme.INDIGO ->
            darkColorScheme(
                primary = Color(0xFF7C83E0),
                onPrimary = Color(0xFF12153B),
                primaryContainer = Color(0xFF262A5C),
                onPrimaryContainer = Color(0xFFDCE0FF),
                secondary = Color(0xFF9BA1E8),
                onSecondary = Color(0xFF1A1E45),
                secondaryContainer = Color(0xFF282B4D),
                onSecondaryContainer = Color(0xFFE0E2FA),
                tertiary = Color(0xFF8AA8C7),
                onTertiary = Color(0xFF142436),
                tertiaryContainer = Color(0xFF233245),
                onTertiaryContainer = Color(0xFFD8E4F0),
                background = Color(0xFF101122),
                onBackground = Color(0xFFEDEEF8),
                surface = Color(0xFF14162B),
                onSurface = Color(0xFFEDEEF8),
                surfaceVariant = Color(0xFF222442),
                onSurfaceVariant = Color(0xFFA6AAD1),
                surfaceTint = Color(0xFF7C83E0),
                surfaceBright = Color(0xFF2F3257),
                surfaceDim = Color(0xFF0C0D1A),
                surfaceContainerLowest = Color(0xFF0A0B17),
                surfaceContainerLow = Color(0xFF171933),
                surfaceContainer = Color(0xFF1C1F3D),
                surfaceContainerHigh = Color(0xFF23264A),
                surfaceContainerHighest = Color(0xFF2C3059),
                outline = Color(0xFF585D8A),
                outlineVariant = Color(0xFF2E3259),
                inverseSurface = Color(0xFFE7E8F5),
                inverseOnSurface = Color(0xFF181A33),
                inversePrimary = Color(0xFF454CA8),
                error = Color(0xFFDE808C),
                onError = Color(0xFF3B1118),
                errorContainer = Color(0xFF5C232D),
                onErrorContainer = Color(0xFFF7DDE1),
            )

        VortexTheme.WINE ->
            darkColorScheme(
                primary = Color(0xFFC96A7B),
                onPrimary = Color(0xFF361018),
                primaryContainer = Color(0xFF52222C),
                onPrimaryContainer = Color(0xFFF7D7DD),
                secondary = Color(0xFFD48A97),
                onSecondary = Color(0xFF38161E),
                secondaryContainer = Color(0xFF47252D),
                onSecondaryContainer = Color(0xFFF2DCE0),
                tertiary = Color(0xFFC29A7C),
                onTertiary = Color(0xFF301F12),
                tertiaryContainer = Color(0xFF453022),
                onTertiaryContainer = Color(0xFFF0E0D3),
                background = Color(0xFF1A0E12),
                onBackground = Color(0xFFF5ECEE),
                surface = Color(0xFF211217),
                onSurface = Color(0xFFF5ECEE),
                surfaceVariant = Color(0xFF331D24),
                onSurfaceVariant = Color(0xFFC4A3AC),
                surfaceTint = Color(0xFFC96A7B),
                surfaceBright = Color(0xFF452932),
                surfaceDim = Color(0xFF140A0D),
                surfaceContainerLowest = Color(0xFF12090C),
                surfaceContainerLow = Color(0xFF26151B),
                surfaceContainer = Color(0xFF2E1A21),
                surfaceContainerHigh = Color(0xFF382028),
                surfaceContainerHighest = Color(0xFF422730),
                outline = Color(0xFF7D535F),
                outlineVariant = Color(0xFF422830),
                inverseSurface = Color(0xFFF0E6E8),
                inverseOnSurface = Color(0xFF29161C),
                inversePrimary = Color(0xFF8C3B4B),
                error = Color(0xFFE0877E),
                onError = Color(0xFF3B130F),
                errorContainer = Color(0xFF5C2620),
                onErrorContainer = Color(0xFFF7DFDC),
            )

        VortexTheme.SAND ->
            lightColorScheme(
                primary = Color(0xFF9A6D3B),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFEDE0CC),
                onPrimaryContainer = Color(0xFF422C13),
                secondary = Color(0xFF7D6B54),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFEBE4D8),
                onSecondaryContainer = Color(0xFF332A1F),
                tertiary = Color(0xFF667862),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFE1E8DF),
                onTertiaryContainer = Color(0xFF233020),
                background = Color(0xFFF6F1E6),
                onBackground = Color(0xFF261F18),
                surface = Color(0xFFF6F1E6),
                onSurface = Color(0xFF261F18),
                surfaceVariant = Color(0xFFE9E0D0),
                onSurfaceVariant = Color(0xFF615648),
                surfaceTint = Color(0xFF9A6D3B),
                surfaceBright = Color(0xFFFCF9F2),
                surfaceDim = Color(0xFFDFD5C3),
                surfaceContainerLowest = Color(0xFFFCF9F2),
                surfaceContainerLow = Color(0xFFF2EBDC),
                surfaceContainer = Color(0xFFECE3D3),
                surfaceContainerHigh = Color(0xFFE5DAC8),
                surfaceContainerHighest = Color(0xFFDDD0BC),
                outline = Color(0xFF8C7E6B),
                outlineVariant = Color(0xFFD1C5B0),
                inverseSurface = Color(0xFF332B23),
                inverseOnSurface = Color(0xFFF5EFE3),
                inversePrimary = Color(0xFFD9B282),
                error = Color(0xFFB34039),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFF5DFDD),
                onErrorContainer = Color(0xFF571A16),
            )

        VortexTheme.PETROL ->
            darkColorScheme(
                primary = Color(0xFF4CA8B8),
                onPrimary = Color(0xFF07262C),
                primaryContainer = Color(0xFF153D45),
                onPrimaryContainer = Color(0xFFC7EBF2),
                secondary = Color(0xFF72BCC9),
                onSecondary = Color(0xFF0D2B30),
                secondaryContainer = Color(0xFF1A363B),
                onSecondaryContainer = Color(0xFFCFE8ED),
                tertiary = Color(0xFF7BA693),
                onTertiary = Color(0xFF12291F),
                tertiaryContainer = Color(0xFF20382E),
                onTertiaryContainer = Color(0xFFD3E6DD),
                background = Color(0xFF0B181C),
                onBackground = Color(0xFFEAF2F4),
                surface = Color(0xFF0E1E24),
                onSurface = Color(0xFFEAF2F4),
                surfaceVariant = Color(0xFF193038),
                onSurfaceVariant = Color(0xFF98B5BF),
                surfaceTint = Color(0xFF4CA8B8),
                surfaceBright = Color(0xFF24434D),
                surfaceDim = Color(0xFF071114),
                surfaceContainerLowest = Color(0xFF060F12),
                surfaceContainerLow = Color(0xFF102329),
                surfaceContainer = Color(0xFF152C33),
                surfaceContainerHigh = Color(0xFF1B363F),
                surfaceContainerHighest = Color(0xFF22424D),
                outline = Color(0xFF466B75),
                outlineVariant = Color(0xFF233E47),
                inverseSurface = Color(0xFFE4EFF2),
                inverseOnSurface = Color(0xFF102329),
                inversePrimary = Color(0xFF236E7A),
                error = Color(0xFFD9807A),
                onError = Color(0xFF3A1210),
                errorContainer = Color(0xFF5C2623),
                onErrorContainer = Color(0xFFF5DEDC),
            )

        VortexTheme.GRAPHITE ->
            darkColorScheme(
                primary = Color(0xFF8FA1B3),
                onPrimary = Color(0xFF182029),
                primaryContainer = Color(0xFF2C3640),
                onPrimaryContainer = Color(0xFFDCE4ED),
                secondary = Color(0xFFA4B3C2),
                onSecondary = Color(0xFF1E262E),
                secondaryContainer = Color(0xFF313942),
                onSecondaryContainer = Color(0xFFE1E8F0),
                tertiary = Color(0xFF96ADA6),
                onTertiary = Color(0xFF192622),
                tertiaryContainer = Color(0xFF2B3834),
                onTertiaryContainer = Color(0xFFDCE6E3),
                background = Color(0xFF14171A),
                onBackground = Color(0xFFEDF0F2),
                surface = Color(0xFF191D21),
                onSurface = Color(0xFFEDF0F2),
                surfaceVariant = Color(0xFF262C32),
                onSurfaceVariant = Color(0xFFA3ADB8),
                surfaceTint = Color(0xFF8FA1B3),
                surfaceBright = Color(0xFF353D45),
                surfaceDim = Color(0xFF0F1214),
                surfaceContainerLowest = Color(0xFF0D1012),
                surfaceContainerLow = Color(0xFF1D2226),
                surfaceContainer = Color(0xFF22282E),
                surfaceContainerHigh = Color(0xFF2A3138),
                surfaceContainerHighest = Color(0xFF333B44),
                outline = Color(0xFF5B6570),
                outlineVariant = Color(0xFF323940),
                inverseSurface = Color(0xFFE8ECEF),
                inverseOnSurface = Color(0xFF1D2226),
                inversePrimary = Color(0xFF4F6275),
                error = Color(0xFFD67E7E),
                onError = Color(0xFF381212),
                errorContainer = Color(0xFF572424),
                onErrorContainer = Color(0xFFF2DCDC),
            )
    }

/**
 * Full 10-theme card selector (2 rows of 5) + real-time tone/intensity bar for Settings.
 */
@Composable
fun VortexThemeSelector(
    selectedTheme: VortexTheme,
    onSelectTheme: (VortexTheme) -> Unit,
    selectedTone: Int = LocalVortexThemeTone.current,
    onSelectTone: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val rows = VortexTheme.entries.chunked(5)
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
        rows.forEach { rowThemes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowThemes.forEach { theme ->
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
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        VortexThemeSwatchCircle(theme = theme, isSelected = isSelected, sizeDp = 26)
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
        VortexToneControl(
            selectedTone = selectedTone,
            onSelectTone = onSelectTone,
        )
    }
}

/**
 * Compact 10-theme circular swatch grid (2 rows of 5) + real-time tone bar for header dropdown.
 */
@Composable
fun VortexThemeQuickSwitcher(
    selectedTheme: VortexTheme,
    onSelectTheme: (VortexTheme) -> Unit,
    selectedTone: Int = LocalVortexThemeTone.current,
    onSelectTone: (Int) -> Unit = {},
    showTitle: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val rows = VortexTheme.entries.chunked(5)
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
        rows.forEach { rowThemes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                rowThemes.forEach { theme ->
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
                        VortexThemeSwatchCircle(theme = theme, isSelected = isSelected, sizeDp = 26)
                        Spacer(Modifier.height(3.dp))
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
        VortexToneControl(
            selectedTone = selectedTone,
            onSelectTone = onSelectTone,
        )
    }
}

/**
 * Discreet 5-level tone/intensity bar flanked by `<` (softer) and `>` (deeper) arrows.
 */
@Composable
fun VortexToneControl(
    selectedTone: Int,
    onSelectTone: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tone = selectedTone.coerceIn(VORTEX_THEME_TONE_MIN, VORTEX_THEME_TONE_MAX)
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.vortex_theme_tone_label),
                style = typo().labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text =
                    when {
                        tone <= 1 -> stringResource(Res.string.vortex_theme_tone_softer)
                        tone >= 3 -> stringResource(Res.string.vortex_theme_tone_deeper)
                        else -> "${tone + 1} / 5"
                    },
                style = typo().labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = { if (tone > VORTEX_THEME_TONE_MIN) onSelectTone(tone - 1) },
                enabled = tone > VORTEX_THEME_TONE_MIN,
                modifier = Modifier.size(30.dp),
            ) {
                Icon(
                    imageVector = SimpIcons.KeyboardArrowLeft,
                    contentDescription = stringResource(Res.string.vortex_theme_tone_softer),
                    tint =
                        if (tone > VORTEX_THEME_TONE_MIN) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        },
                    modifier = Modifier.size(18.dp),
                )
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (step in VORTEX_THEME_TONE_MIN..VORTEX_THEME_TONE_MAX) {
                    val active = step <= tone
                    val isCurrent = step == tone
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(if (isCurrent) 10.dp else 7.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (active) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f + (step * 0.13f))
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    },
                                ).clickable { onSelectTone(step) },
                    )
                }
            }
            IconButton(
                onClick = { if (tone < VORTEX_THEME_TONE_MAX) onSelectTone(tone + 1) },
                enabled = tone < VORTEX_THEME_TONE_MAX,
                modifier = Modifier.size(30.dp),
            ) {
                Icon(
                    imageVector = SimpIcons.KeyboardArrowRight,
                    contentDescription = stringResource(Res.string.vortex_theme_tone_deeper),
                    tint =
                        if (tone < VORTEX_THEME_TONE_MAX) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        },
                    modifier = Modifier.size(18.dp),
                )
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
