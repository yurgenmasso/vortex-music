/*
 * Vortex Music — Mood Gradients, Minimalist Mood Icons & Genre Vector Illustrations (v1.7.0)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_COMMUTE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_ENERGIZE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_FEEL_GOOD
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_FOCUS
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_PARTY
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_RELAX
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_ROMANCE
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_SAD
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_SLEEP
import com.maxrave.simpmusic.viewModel.HomeViewModel.Companion.HOME_PARAMS_WORKOUT
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class VortexMoodKey {
    RELAX,
    SLEEP,
    ENERGIZE,
    SAD,
    ROMANCE,
    FEEL_GOOD,
    WORKOUT,
    PARTY,
    COMMUTE,
    FOCUS,
    GENERIC,
}

data class VortexMoodStyle(
    val key: VortexMoodKey,
    val startColor: Color,
    val endColor: Color,
) {
    val gradientColors: List<Color> get() = listOf(startColor, endColor)
}

/**
 * Sober, high-contrast gradients tailored to each mood vertical (zero garish neon).
 * Every pair guarantees legible crisp white text & icon contrast.
 */
fun vortexMoodStyleForParams(params: String?): VortexMoodStyle =
    when (params) {
        // Relax: azul grisáceo a verde agua suave
        HOME_PARAMS_RELAX -> VortexMoodStyle(VortexMoodKey.RELAX, Color(0xFF3E5E73), Color(0xFF457E7A))
        // Para dormir: índigo nocturno a azul profundo
        HOME_PARAMS_SLEEP -> VortexMoodStyle(VortexMoodKey.SLEEP, Color(0xFF1E2654), Color(0xFF101D3D))
        // Enérgica: ámbar cálido a naranja terracota
        HOME_PARAMS_ENERGIZE -> VortexMoodStyle(VortexMoodKey.ENERGIZE, Color(0xFFB57229), Color(0xFFA8482B))
        // Triste: azul pizarra a gris azulado
        HOME_PARAMS_SAD -> VortexMoodStyle(VortexMoodKey.SAD, Color(0xFF364963), Color(0xFF495668))
        // Romántica: vino suave a rosa antiguo
        HOME_PARAMS_ROMANCE -> VortexMoodStyle(VortexMoodKey.ROMANCE, Color(0xFF6B283C), Color(0xFF964F66))
        // Buenas vibras: dorado suave a coral cálido
        HOME_PARAMS_FEEL_GOOD -> VortexMoodStyle(VortexMoodKey.FEEL_GOOD, Color(0xFFAD812D), Color(0xFFB85E49))
        // Para entrenar: carmesí sobrio a rojo ladrillo
        HOME_PARAMS_WORKOUT -> VortexMoodStyle(VortexMoodKey.WORKOUT, Color(0xFF7B1E2E), Color(0xFF99332A))
        // Fiesta: púrpura elegante a magenta profundo
        HOME_PARAMS_PARTY -> VortexMoodStyle(VortexMoodKey.PARTY, Color(0xFF4C256B), Color(0xFF872760))
        // Viajes: azul cielo a verde esmeralda suave
        HOME_PARAMS_COMMUTE -> VortexMoodStyle(VortexMoodKey.COMMUTE, Color(0xFF2B6787), Color(0xFF2D7B68))
        // Para concentrarte: verde bosque a salvia oscuro
        HOME_PARAMS_FOCUS -> VortexMoodStyle(VortexMoodKey.FOCUS, Color(0xFF244939), Color(0xFF3C5C4E))
        else -> VortexMoodStyle(VortexMoodKey.GENERIC, Color(0xFF314459), Color(0xFF415468))
    }

/**
 * Matches a YouTube / localized mood title to its corresponding [VortexMoodStyle] so
 * Search mood cards share the exact same cohesive visual language.
 */
fun vortexMoodStyleForTitle(title: String): VortexMoodStyle {
    val t = title.trim().lowercase()
    return when {
        t.contains("relax") || t.contains("chill") || t.contains("calm") || t.contains("relaj") ->
            vortexMoodStyleForParams(HOME_PARAMS_RELAX)
        t.contains("sleep") || t.contains("dormir") || t.contains("night") || t.contains("noche") ->
            vortexMoodStyleForParams(HOME_PARAMS_SLEEP)
        t.contains("energ") || t.contains("boost") || t.contains("ánimo") || t.contains("animo") ->
            vortexMoodStyleForParams(HOME_PARAMS_ENERGIZE)
        t.contains("sad") || t.contains("triste") || t.contains("melanc") || t.contains("despecho") ->
            vortexMoodStyleForParams(HOME_PARAMS_SAD)
        t.contains("roman") || t.contains("love") || t.contains("amor") ->
            vortexMoodStyleForParams(HOME_PARAMS_ROMANCE)
        t.contains("feel good") || t.contains("buenas vibras") || t.contains("happy") || t.contains("feliz") ->
            vortexMoodStyleForParams(HOME_PARAMS_FEEL_GOOD)
        t.contains("workout") || t.contains("entren") || t.contains("gym") || t.contains("deporte") || t.contains("fit") ->
            vortexMoodStyleForParams(HOME_PARAMS_WORKOUT)
        t.contains("party") || t.contains("fiesta") || t.contains("baile") || t.contains("club") ->
            vortexMoodStyleForParams(HOME_PARAMS_PARTY)
        t.contains("commute") || t.contains("viaj") || t.contains("road") || t.contains("camino") || t.contains("carretera") ->
            vortexMoodStyleForParams(HOME_PARAMS_COMMUTE)
        t.contains("focus") || t.contains("concentr") || t.contains("estud") || t.contains("study") || t.contains("work") ->
            vortexMoodStyleForParams(HOME_PARAMS_FOCUS)
        else -> {
            val palette =
                listOf(
                    vortexMoodStyleForParams(HOME_PARAMS_RELAX),
                    vortexMoodStyleForParams(HOME_PARAMS_COMMUTE),
                    vortexMoodStyleForParams(HOME_PARAMS_FOCUS),
                    vortexMoodStyleForParams(HOME_PARAMS_ROMANCE),
                    vortexMoodStyleForParams(HOME_PARAMS_PARTY),
                    vortexMoodStyleForParams(HOME_PARAMS_ENERGIZE),
                    vortexMoodStyleForParams(HOME_PARAMS_SAD),
                    vortexMoodStyleForParams(HOME_PARAMS_SLEEP),
                )
            val idx = (t.hashCode() and 0x7FFFFFFF) % palette.size
            palette[idx].copy(key = VortexMoodKey.GENERIC)
        }
    }
}

/**
 * Small minimalist line-art icon for each mood vertical.
 */
@Composable
fun VortexMoodIcon(
    moodKey: VortexMoodKey,
    tint: Color = Color.White.copy(alpha = 0.88f),
    modifier: Modifier = Modifier.size(18.dp),
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (moodKey) {
            VortexMoodKey.RELAX -> {
                // Gentle water waves
                for (row in listOf(0.38f, 0.66f)) {
                    val p =
                        Path().apply {
                            moveTo(w * 0.12f, h * row)
                            cubicTo(w * 0.32f, h * (row - 0.14f), w * 0.48f, h * (row + 0.14f), w * 0.68f, h * row)
                            quadraticTo(w * 0.80f, h * (row - 0.08f), w * 0.88f, h * row)
                        }
                    drawPath(p, color = tint, style = stroke)
                }
            }
            VortexMoodKey.SLEEP -> {
                // Crescent moon + small star
                val moon =
                    Path().apply {
                        moveTo(w * 0.64f, h * 0.18f)
                        cubicTo(w * 0.32f, h * 0.18f, w * 0.20f, h * 0.56f, w * 0.44f, h * 0.78f)
                        cubicTo(w * 0.60f, h * 0.90f, w * 0.80f, h * 0.82f, w * 0.84f, h * 0.68f)
                        cubicTo(w * 0.58f, h * 0.72f, w * 0.44f, h * 0.44f, w * 0.64f, h * 0.18f)
                    }
                drawPath(moon, color = tint, style = stroke)
                drawCircle(color = tint, radius = w * 0.055f, center = Offset(w * 0.76f, h * 0.28f))
            }
            VortexMoodKey.ENERGIZE -> {
                // Clean lightning bolt
                val bolt =
                    Path().apply {
                        moveTo(w * 0.58f, h * 0.12f)
                        lineTo(w * 0.26f, h * 0.54f)
                        lineTo(w * 0.52f, h * 0.54f)
                        lineTo(w * 0.42f, h * 0.88f)
                        lineTo(w * 0.76f, h * 0.44f)
                        lineTo(w * 0.50f, h * 0.44f)
                        close()
                    }
                drawPath(bolt, color = tint, style = stroke)
            }
            VortexMoodKey.SAD -> {
                // Minimalist raindrop
                val drop =
                    Path().apply {
                        moveTo(w * 0.50f, h * 0.14f)
                        cubicTo(w * 0.78f, h * 0.48f, w * 0.80f, h * 0.84f, w * 0.50f, h * 0.86f)
                        cubicTo(w * 0.20f, h * 0.84f, w * 0.22f, h * 0.48f, w * 0.50f, h * 0.14f)
                    }
                drawPath(drop, color = tint, style = stroke)
            }
            VortexMoodKey.ROMANCE -> {
                // Minimalist heart
                val heart =
                    Path().apply {
                        moveTo(w * 0.50f, h * 0.82f)
                        cubicTo(w * 0.14f, h * 0.56f, w * 0.16f, h * 0.22f, w * 0.36f, h * 0.22f)
                        cubicTo(w * 0.44f, h * 0.22f, w * 0.50f, h * 0.30f, w * 0.50f, h * 0.34f)
                        cubicTo(w * 0.50f, h * 0.30f, w * 0.56f, h * 0.22f, w * 0.64f, h * 0.22f)
                        cubicTo(w * 0.84f, h * 0.22f, w * 0.86f, h * 0.56f, w * 0.50f, h * 0.82f)
                    }
                drawPath(heart, color = tint, style = stroke)
            }
            VortexMoodKey.FEEL_GOOD -> {
                // Warm sun
                drawCircle(color = tint, radius = w * 0.20f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0)
                    val sx = w * 0.5f + cos(angle).toFloat() * w * 0.31f
                    val sy = h * 0.5f + sin(angle).toFloat() * h * 0.31f
                    val ex = w * 0.5f + cos(angle).toFloat() * w * 0.42f
                    val ey = h * 0.5f + sin(angle).toFloat() * h * 0.42f
                    drawLine(tint, Offset(sx, sy), Offset(ex, ey), strokeWidth = stroke.width, cap = StrokeCap.Round)
                }
            }
            VortexMoodKey.WORKOUT -> {
                // Clean pulse / dumbbell bar
                drawLine(tint, Offset(w * 0.24f, h * 0.5f), Offset(w * 0.76f, h * 0.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.24f, h * 0.28f), Offset(w * 0.24f, h * 0.72f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.76f, h * 0.28f), Offset(w * 0.76f, h * 0.72f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.14f, h * 0.36f), Offset(w * 0.14f, h * 0.64f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.86f, h * 0.36f), Offset(w * 0.86f, h * 0.64f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            VortexMoodKey.PARTY -> {
                // Four-point sparkle + note dot
                val sparkle =
                    Path().apply {
                        moveTo(w * 0.50f, h * 0.12f)
                        quadraticTo(w * 0.52f, h * 0.48f, w * 0.86f, h * 0.50f)
                        quadraticTo(w * 0.52f, h * 0.52f, w * 0.50f, h * 0.88f)
                        quadraticTo(w * 0.48f, h * 0.52f, w * 0.14f, h * 0.50f)
                        quadraticTo(w * 0.48f, h * 0.48f, w * 0.50f, h * 0.12f)
                    }
                drawPath(sparkle, color = tint, style = stroke)
            }
            VortexMoodKey.COMMUTE -> {
                // Compass circle + needle
                drawCircle(color = tint, radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                val needle =
                    Path().apply {
                        moveTo(w * 0.65f, h * 0.35f)
                        lineTo(w * 0.53f, h * 0.55f)
                        lineTo(w * 0.35f, h * 0.65f)
                        lineTo(w * 0.47f, h * 0.45f)
                        close()
                    }
                drawPath(needle, color = tint, style = stroke)
            }
            VortexMoodKey.FOCUS -> {
                // Concentric focus rings
                drawCircle(color = tint, radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(color = tint, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(color = tint, radius = w * 0.05f, center = Offset(w * 0.5f, h * 0.5f))
            }
            VortexMoodKey.GENERIC -> {
                // Clean eighth note
                drawEighthNote(tint, stroke)
            }
        }
    }
}

/**
 * Minimalist, clean-stroke vector illustration tailored to each music genre.
 */
@Composable
fun VortexGenreIllustration(
    genreId: String,
    tint: Color = Color.White.copy(alpha = 0.28f),
    modifier: Modifier = Modifier.size(44.dp),
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (genreId) {
            // Vallenato: sombrero vueltiao / accordion silhouette
            "vallenato" -> {
                // Minimalist accordion bellows + side plates
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.24f),
                    size = Size(w * 0.18f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.05f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.70f, h * 0.24f),
                    size = Size(w * 0.18f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.05f),
                    style = stroke,
                )
                // Bellows pleats
                for (x in listOf(0.38f, 0.50f, 0.62f)) {
                    drawLine(tint, Offset(w * x, h * 0.27f), Offset(w * x, h * 0.73f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
                }
                drawLine(tint, Offset(w * 0.30f, h * 0.27f), Offset(w * 0.70f, h * 0.27f), strokeWidth = stroke.width * 0.8f)
                drawLine(tint, Offset(w * 0.30f, h * 0.73f), Offset(w * 0.70f, h * 0.73f), strokeWidth = stroke.width * 0.8f)
                // Accordion buttons
                for (y in listOf(0.38f, 0.50f, 0.62f)) {
                    drawCircle(tint, radius = w * 0.028f, center = Offset(w * 0.21f, h * y))
                }
            }

            // Salsa: pair of crossed maracas
            "salsa" -> {
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.34f, h * 0.34f), style = stroke)
                drawLine(tint, Offset(w * 0.46f, h * 0.46f), Offset(w * 0.72f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.66f, h * 0.34f), style = stroke)
                drawLine(tint, Offset(w * 0.54f, h * 0.46f), Offset(w * 0.28f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.25f, h * 0.34f), Offset(w * 0.43f, h * 0.34f), strokeWidth = stroke.width * 0.7f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.57f, h * 0.34f), Offset(w * 0.75f, h * 0.34f), strokeWidth = stroke.width * 0.7f, cap = StrokeCap.Round)
            }

            // Reggaetón / Urban: studio mic + waves
            "reggaeton", "trap_latino" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.36f, h * 0.16f),
                    size = Size(w * 0.28f, h * 0.42f),
                    cornerRadius = CornerRadius(w * 0.14f),
                    style = stroke,
                )
                val arc =
                    Path().apply {
                        moveTo(w * 0.26f, h * 0.46f)
                        cubicTo(w * 0.26f, h * 0.72f, w * 0.74f, h * 0.72f, w * 0.74f, h * 0.46f)
                    }
                drawPath(arc, color = tint, style = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, h * 0.84f), Offset(w * 0.64f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }

            // Rock / Punk: electric guitar silhouette
            "rock", "rock_espanol", "punk" -> {
                // Neck + headstock
                drawLine(tint, Offset(w * 0.76f, h * 0.18f), Offset(w * 0.44f, h * 0.50f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.73f, h * 0.14f), Offset(w * 0.84f, h * 0.25f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                // Guitar body
                val body =
                    Path().apply {
                        moveTo(w * 0.44f, h * 0.50f)
                        cubicTo(w * 0.34f, h * 0.42f, w * 0.16f, h * 0.54f, w * 0.22f, h * 0.72f)
                        cubicTo(w * 0.28f, h * 0.86f, w * 0.50f, h * 0.86f, w * 0.56f, h * 0.70f)
                        cubicTo(w * 0.60f, h * 0.60f, w * 0.52f, h * 0.54f, w * 0.44f, h * 0.50f)
                    }
                drawPath(body, color = tint, style = stroke)
                drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.37f, h * 0.67f), style = stroke)
            }

            // Pop / K-Pop / J-Pop / V-Pop: star + sparkle
            "pop", "pop_latino", "pop_espanol", "kpop", "jpop", "vpop" -> {
                val star = Path()
                val cx = w * 0.50f
                val cy = h * 0.50f
                val outer = w * 0.34f
                val inner = w * 0.14f
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outer else inner
                    val angle = -PI / 2.0 + i * (PI / 5.0)
                    val x = cx + (cos(angle) * r).toFloat()
                    val y = cy + (sin(angle) * r).toFloat()
                    if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
                }
                star.close()
                drawPath(star, color = tint, style = stroke)
            }

            // Electrónica / House / Techno: audio wave + console bars
            "electronica", "house_techno" -> {
                val heights = listOf(0.28f, 0.56f, 0.76f, 0.42f, 0.66f, 0.32f)
                val step = w * 0.125f
                val startX = w * 0.18f
                heights.forEachIndexed { idx, frac ->
                    val x = startX + idx * step
                    val half = (h * frac) / 2f
                    drawLine(
                        color = tint,
                        start = Offset(x, h * 0.5f - half),
                        end = Offset(x, h * 0.5f + half),
                        strokeWidth = stroke.width * 1.1f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // Cumbia / Champeta / Merengue / Afrobeats / Africana: percussion drum (tambor)
            "cumbia", "champeta", "merengue", "afrobeats", "africana" -> {
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.22f, h * 0.22f),
                    size = Size(w * 0.56f, h * 0.18f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.22f, h * 0.31f), Offset(w * 0.28f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.31f), Offset(w * 0.72f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                val bottomArc =
                    Path().apply {
                        moveTo(w * 0.28f, h * 0.76f)
                        quadraticTo(w * 0.50f, h * 0.86f, w * 0.72f, h * 0.76f)
                    }
                drawPath(bottomArc, color = tint, style = stroke)
                // Zig-zag lacing
                val lace =
                    Path().apply {
                        moveTo(w * 0.26f, h * 0.38f)
                        lineTo(w * 0.42f, h * 0.68f)
                        lineTo(w * 0.58f, h * 0.40f)
                        lineTo(w * 0.72f, h * 0.68f)
                    }
                drawPath(lace, color = tint, style = Stroke(width = stroke.width * 0.7f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }

            // Jazz / Blues: saxophone curve
            "jazz", "blues" -> {
                val sax =
                    Path().apply {
                        moveTo(w * 0.26f, h * 0.20f)
                        lineTo(w * 0.40f, h * 0.20f)
                        lineTo(w * 0.48f, h * 0.66f)
                        cubicTo(w * 0.50f, h * 0.82f, w * 0.74f, h * 0.82f, w * 0.74f, h * 0.62f)
                        lineTo(w * 0.74f, h * 0.50f)
                    }
                drawPath(sax, color = tint, style = stroke)
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.62f, h * 0.42f),
                    size = Size(w * 0.24f, h * 0.14f),
                    style = stroke,
                )
            }

            // Clásica / Soundtracks: treble clef / violin scroll
            "clasica", "soundtracks" -> {
                val clef =
                    Path().apply {
                        moveTo(w * 0.54f, h * 0.86f)
                        lineTo(w * 0.48f, h * 0.16f)
                        cubicTo(w * 0.66f, h * 0.16f, w * 0.68f, h * 0.38f, w * 0.48f, h * 0.46f)
                        cubicTo(w * 0.28f, h * 0.54f, w * 0.30f, h * 0.76f, w * 0.54f, h * 0.74f)
                        cubicTo(w * 0.70f, h * 0.72f, w * 0.70f, h * 0.54f, w * 0.52f, h * 0.56f)
                    }
                drawPath(clef, color = tint, style = stroke)
            }

            // Baladas / Romántica / Boleros / Bachata: heart with musical note
            "baladas", "boleros", "bachata" -> {
                val heart =
                    Path().apply {
                        moveTo(w * 0.50f, h * 0.82f)
                        cubicTo(w * 0.14f, h * 0.56f, w * 0.16f, h * 0.22f, w * 0.36f, h * 0.22f)
                        cubicTo(w * 0.44f, h * 0.22f, w * 0.50f, h * 0.30f, w * 0.50f, h * 0.34f)
                        cubicTo(w * 0.50f, h * 0.30f, w * 0.56f, h * 0.22f, w * 0.64f, h * 0.22f)
                        cubicTo(w * 0.84f, h * 0.22f, w * 0.86f, h * 0.56f, w * 0.50f, h * 0.82f)
                    }
                drawPath(heart, color = tint, style = stroke)
                drawCircle(tint, radius = w * 0.05f, center = Offset(w * 0.46f, h * 0.58f))
                drawLine(tint, Offset(w * 0.51f, h * 0.58f), Offset(w * 0.51f, h * 0.42f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.51f, h * 0.42f), Offset(w * 0.60f, h * 0.46f), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
            }

            // Popular / Ranchera / Country: hat silhouette
            "musica_popular", "ranchera", "country" -> {
                // Wide brim
                val brim =
                    Path().apply {
                        moveTo(w * 0.12f, h * 0.64f)
                        quadraticTo(w * 0.50f, h * 0.78f, w * 0.88f, h * 0.64f)
                    }
                drawPath(brim, color = tint, style = stroke)
                // Crown
                val crown =
                    Path().apply {
                        moveTo(w * 0.28f, h * 0.66f)
                        lineTo(w * 0.36f, h * 0.32f)
                        quadraticTo(w * 0.50f, h * 0.40f, w * 0.64f, h * 0.32f)
                        lineTo(w * 0.72f, h * 0.66f)
                    }
                drawPath(crown, color = tint, style = stroke)
            }

            // Acoustic / Folk / Flamenco / Rumba / Bossa / Carranga / Tropipop: acoustic guitar
            "folk", "flamenco", "rumba", "bossa_nova", "carranga_folclor", "tropipop" -> {
                drawCircle(tint, radius = w * 0.20f, center = Offset(w * 0.38f, h * 0.64f), style = stroke)
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.38f, h * 0.64f), style = stroke)
                drawLine(tint, Offset(w * 0.52f, h * 0.50f), Offset(w * 0.78f, h * 0.22f), strokeWidth = stroke.width * 1.1f, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.18f), Offset(w * 0.82f, h * 0.28f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }

            // Hip-Hop / R&B / Funk: headphones
            "hip_hop", "rnb_soul", "funk" -> {
                val band =
                    Path().apply {
                        moveTo(w * 0.20f, h * 0.56f)
                        cubicTo(w * 0.20f, h * 0.18f, w * 0.80f, h * 0.18f, w * 0.80f, h * 0.56f)
                    }
                drawPath(band, color = tint, style = stroke)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.52f),
                    size = Size(w * 0.16f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.08f),
                    style = stroke,
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.70f, h * 0.52f),
                    size = Size(w * 0.16f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.08f),
                    style = stroke,
                )
            }

            // Metal: sharp lightning bolt
            "metal" -> {
                val bolt =
                    Path().apply {
                        moveTo(w * 0.58f, h * 0.12f)
                        lineTo(w * 0.24f, h * 0.54f)
                        lineTo(w * 0.52f, h * 0.54f)
                        lineTo(w * 0.40f, h * 0.88f)
                        lineTo(w * 0.76f, h * 0.44f)
                        lineTo(w * 0.50f, h * 0.44f)
                        close()
                    }
                drawPath(bolt, color = tint, style = stroke)
            }

            // Indie / Tango: vinyl record
            "indie", "indie_espanol", "tango" -> {
                drawCircle(tint, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(tint, radius = w * 0.12f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(tint, radius = w * 0.03f, center = Offset(w * 0.5f, h * 0.5f))
            }

            // Reggae / Gospel / Arabic / Bollywood / fallback: clean musical note
            else -> {
                drawEighthNote(tint, stroke)
            }
        }
    }
}

private fun DrawScope.drawEighthNote(
    tint: Color,
    stroke: Stroke,
) {
    val w = size.width
    val h = size.height
    drawOval(
        color = tint,
        topLeft = Offset(w * 0.22f, h * 0.62f),
        size = Size(w * 0.24f, h * 0.18f),
        style = stroke,
    )
    drawLine(tint, Offset(w * 0.46f, h * 0.70f), Offset(w * 0.46f, h * 0.22f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    val flag =
        Path().apply {
            moveTo(w * 0.46f, h * 0.22f)
            cubicTo(w * 0.74f, h * 0.26f, w * 0.76f, h * 0.44f, w * 0.62f, h * 0.50f)
        }
    drawPath(flag, color = tint, style = stroke)
}

/**
 * Clean, modern Genre card with subtle tailored gradient, high-contrast label, and
 * minimalist vector illustration. Shared across MOSAIC, FLOW, DECK, and Search.
 */
@Composable
fun VortexGenreCard(
    genreId: String,
    title: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 74.dp,
    illustrationSize: Dp = 42.dp,
) {
    val startColor = lerp(accentColor, Color(0xFF141820), 0.36f)
    val endColor = lerp(accentColor, Color(0xFF0A0D12), 0.62f)
    Box(
        modifier =
            modifier
                .height(height)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(startColor, endColor),
                    ),
                ).border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                ).clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        VortexGenreIllustration(
            genreId = genreId,
            tint = Color.White.copy(alpha = 0.26f),
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .size(illustrationSize),
        )
        Text(
            text = title,
            style = typo().titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.76f),
        )
    }
}

/**
 * Elegant Mood card with tailored gradient + discreet minimalist icon for Mood selector & Search.
 */
@Composable
fun VortexMoodGradientCard(
    title: String,
    style: VortexMoodStyle,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
) {
    val borderColor =
        if (selected) {
            Color.White.copy(alpha = 0.9f)
        } else {
            Color.White.copy(alpha = 0.14f)
        }
    Box(
        modifier =
            modifier
                .height(height)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(style.gradientColors))
                .border(
                    width = if (selected) 1.8.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(14.dp),
                ).clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = typo().bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            VortexMoodIcon(
                moodKey = style.key,
                tint = Color.White.copy(alpha = if (selected) 0.95f else 0.78f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
