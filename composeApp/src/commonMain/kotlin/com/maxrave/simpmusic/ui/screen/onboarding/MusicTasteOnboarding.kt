/*
 * Vortex Music — 3x3 Regional Music Taste Onboarding (v1.7.0)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.screen.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.Add
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.circle_app_icon
import simpmusic.composeapp.generated.resources.genre_ballads
import simpmusic.composeapp.generated.resources.genre_classical
import simpmusic.composeapp.generated.resources.genre_cumbia
import simpmusic.composeapp.generated.resources.genre_electronic
import simpmusic.composeapp.generated.resources.genre_hip_hop
import simpmusic.composeapp.generated.resources.genre_indie
import simpmusic.composeapp.generated.resources.genre_jazz
import simpmusic.composeapp.generated.resources.genre_metal
import simpmusic.composeapp.generated.resources.genre_pop
import simpmusic.composeapp.generated.resources.genre_reggaeton
import simpmusic.composeapp.generated.resources.genre_rock
import simpmusic.composeapp.generated.resources.genre_salsa
import simpmusic.composeapp.generated.resources.genre_vallenato
import simpmusic.composeapp.generated.resources.onboarding_add_artist_hint
import simpmusic.composeapp.generated.resources.onboarding_artists_subtitle_3
import simpmusic.composeapp.generated.resources.onboarding_artists_title
import simpmusic.composeapp.generated.resources.onboarding_back
import simpmusic.composeapp.generated.resources.onboarding_counter_format
import simpmusic.composeapp.generated.resources.onboarding_finish
import simpmusic.composeapp.generated.resources.onboarding_genres_subtitle_3
import simpmusic.composeapp.generated.resources.onboarding_genres_title
import simpmusic.composeapp.generated.resources.onboarding_next
import simpmusic.composeapp.generated.resources.onboarding_skip
import simpmusic.composeapp.generated.resources.onboarding_step_indicator
import simpmusic.composeapp.generated.resources.onboarding_welcome_title
import simpmusic.composeapp.generated.resources.vortex_onboarding_news_consent

const val VORTEX_ONBOARDING_DONE_KEY = "vortex_onboarding_done"
const val VORTEX_FAVORITE_GENRES_KEY = "vortex_favorite_genres"
const val VORTEX_FAVORITE_ARTISTS_KEY = "vortex_favorite_artists"
const val VORTEX_REGION_INITIALIZED_KEY = "vortex_region_initialized"
const val VORTEX_NEWS_NOTIFICATIONS_ENABLED_KEY = "vortex_news_notifications_enabled"

private const val ONBOARDING_REQUIRED_COUNT = 3
private const val ONBOARDING_GENRE_DISPLAY_COUNT = 28

data class MusicGenreOption(
    val id: String,
    val queryTerm: String,
    val labelRes: StringResource,
    val suggestedArtists: List<String>,
)

val VORTEX_GENRE_OPTIONS =
    listOf(
        MusicGenreOption("rock", "Rock", Res.string.genre_rock, listOf("Soda Stereo", "Queen", "Coldplay", "Arctic Monkeys")),
        MusicGenreOption("pop", "Pop", Res.string.genre_pop, listOf("Shakira", "The Weeknd", "Dua Lipa", "Taylor Swift")),
        MusicGenreOption("salsa", "Salsa", Res.string.genre_salsa, listOf("Marc Anthony", "Héctor Lavoe", "Grupo Niche", "Rubén Blades")),
        MusicGenreOption("reggaeton", "Reggaeton", Res.string.genre_reggaeton, listOf("Bad Bunny", "Karol G", "Feid", "J Balvin")),
        MusicGenreOption("vallenato", "Vallenato", Res.string.genre_vallenato, listOf("Carlos Vives", "Silvestre Dangond", "Diomedes Díaz", "Binomio de Oro")),
        MusicGenreOption("electronic", "Electronic", Res.string.genre_electronic, listOf("Daft Punk", "Calvin Harris", "David Guetta", "Avicii")),
        MusicGenreOption("ballads", "Baladas", Res.string.genre_ballads, listOf("Luis Miguel", "Juan Gabriel", "Ricardo Arjona", "Camilo Sesto")),
        MusicGenreOption("hiphop", "Hip Hop", Res.string.genre_hip_hop, listOf("Kendrick Lamar", "Eminem", "Drake", "Residente")),
        MusicGenreOption("jazz", "Jazz", Res.string.genre_jazz, listOf("Miles Davis", "Frank Sinatra", "Norah Jones", "Chet Baker")),
        MusicGenreOption("classical", "Classical", Res.string.genre_classical, listOf("Beethoven", "Mozart", "Ludovico Einaudi", "Chopin")),
        MusicGenreOption("indie", "Indie", Res.string.genre_indie, listOf("Zoé", "Tame Impala", "Natalia Lafourcade", "Morat")),
        MusicGenreOption("metal", "Metal", Res.string.genre_metal, listOf("Metallica", "Iron Maiden", "System of a Down", "Linkin Park")),
        MusicGenreOption("cumbia", "Cumbia", Res.string.genre_cumbia, listOf("Los Ángeles Azules", "La Sonora Dinamita", "Ráfaga", "Celso Piña")),
    )

private val GENRE_SUGGESTED_ARTISTS: Map<String, List<String>> =
    mapOf(
        "vallenato" to listOf("Carlos Vives", "Silvestre Dangond", "Diomedes Díaz", "Binomio de Oro"),
        "salsa" to listOf("Marc Anthony", "Héctor Lavoe", "Grupo Niche", "Rubén Blades"),
        "reggaeton" to listOf("Bad Bunny", "Karol G", "Feid", "J Balvin"),
        "musica_popular" to listOf("Yeison Jiménez", "Jessi Uribe", "Paola Jara", "Darío Gómez"),
        "cumbia" to listOf("Los Ángeles Azules", "La Sonora Dinamita", "Ráfaga", "Celso Piña"),
        "merengue" to listOf("Juan Luis Guerra", "Wilfrido Vargas", "Eddy Herrera", "Elvis Crespo"),
        "bachata" to listOf("Romeo Santos", "Aventura", "Prince Royce", "Juan Luis Guerra"),
        "champeta" to listOf("Mr. Black", "Kevin Flórez", "Twister El Rey", "Bazurto All Stars"),
        "ranchera" to listOf("Vicente Fernández", "Christian Nodal", "Alejandro Fernández", "Rocío Dúrcal"),
        "pop_latino" to listOf("Shakira", "Sebastián Yatra", "Camilo", "Morat"),
        "rock_espanol" to listOf("Soda Stereo", "Héroes del Silencio", "Enanitos Verdes", "Maná"),
        "baladas" to listOf("Luis Miguel", "Juan Gabriel", "Ricardo Arjona", "Camilo Sesto"),
        "tropipop" to listOf("Fonseca", "Andrés Cepeda", "Bacilos", "Fanny Lu"),
        "boleros" to listOf("Los Panchos", "Julio Jaramillo", "Armando Manzanero", "Luis Miguel"),
        "carranga_folclor" to listOf("Jorge Velosa", "Totó la Momposina", "Los Rolling Ruanas", "Herencia de Timbiquí"),
        "pop_espanol" to listOf("Aitana", "Pablo Alborán", "Rosalía", "Alejandro Sanz"),
        "indie_espanol" to listOf("Vetusta Morla", "Love of Lesbian", "Arde Bogotá", "Izal"),
        "flamenco" to listOf("Paco de Lucía", "Camarón de la Isla", "Rosalía", "Niña Pastori"),
        "rumba" to listOf("Estopa", "Gipsy Kings", "Melendi", "El Barrio"),
        "pop" to listOf("The Weeknd", "Dua Lipa", "Taylor Swift", "Bruno Mars"),
        "rock" to listOf("Queen", "Coldplay", "Arctic Monkeys", "Foo Fighters"),
        "hip_hop" to listOf("Kendrick Lamar", "Eminem", "Drake", "Residente"),
        "electronica" to listOf("Daft Punk", "Calvin Harris", "David Guetta", "Avicii"),
        "house_techno" to listOf("Fred again..", "Peggy Gou", "Disclosure", "Boris Brejcha"),
        "trap_latino" to listOf("Duki", "Eladio Carrión", "Bizarrap", "Myke Towers"),
        "rnb_soul" to listOf("Frank Ocean", "SZA", "Alicia Keys", "The Weeknd"),
        "jazz" to listOf("Miles Davis", "Frank Sinatra", "Norah Jones", "Chet Baker"),
        "blues" to listOf("B.B. King", "Eric Clapton", "Stevie Ray Vaughan", "Gary Moore"),
        "metal" to listOf("Metallica", "Iron Maiden", "System of a Down", "Linkin Park"),
        "punk" to listOf("Green Day", "Blink-182", "The Offspring", "Ramones"),
        "indie" to listOf("Tame Impala", "Zoé", "Natalia Lafourcade", "Cigarettes After Sex"),
        "country" to listOf("Morgan Wallen", "Luke Combs", "Chris Stapleton", "Johnny Cash"),
        "funk" to listOf("Jamiroquai", "Earth, Wind & Fire", "Prince", "Vulfpeck"),
        "reggae" to listOf("Bob Marley", "Cultura Profética", "Gondwana", "Los Cafres"),
        "clasica" to listOf("Beethoven", "Mozart", "Ludovico Einaudi", "Chopin"),
        "bossa_nova" to listOf("Antônio Carlos Jobim", "João Gilberto", "Astrud Gilberto", "Stan Getz"),
        "tango" to listOf("Carlos Gardel", "Astor Piazzolla", "Gotan Project", "Aníbal Troilo"),
        "soundtracks" to listOf("Hans Zimmer", "John Williams", "Joe Hisaishi", "Ennio Morricone"),
        "folk" to listOf("Fleet Foxes", "Mumford & Sons", "Bon Iver", "Silvio Rodríguez"),
        "kpop" to listOf("BTS", "BLACKPINK", "NewJeans", "Stray Kids"),
    )

/**
 * Clean 2-step Music Taste Onboarding screen for first launch (and editable from Settings).
 * Step 1: Select exactly 3 genres from 28 regionally ordered genres.
 * Step 2: Select exactly 3 artists (from suggested artists or custom input).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MusicTasteOnboardingScreen(
    initialGenres: Set<String> = emptySet(),
    initialArtists: Set<String> = emptySet(),
    regionCode: String? = null,
    onComplete: (genres: List<String>, artists: List<String>) -> Unit,
    onSkip: () -> Unit,
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedGenres by remember { mutableStateOf(initialGenres.take(ONBOARDING_REQUIRED_COUNT).toSet()) }
    var selectedArtists by remember { mutableStateOf(initialArtists.take(ONBOARDING_REQUIRED_COUNT).toSet()) }
    var customArtistInput by remember { mutableStateOf("") }

    val orderedGenres =
        remember(regionCode) {
            VortexGenreCatalog.orderedGenres(regionCode).take(ONBOARDING_GENRE_DISPLAY_COUNT)
        }

    val suggestedArtists =
        remember(selectedGenres, selectedArtists, orderedGenres) {
            val fromGenres =
                if (selectedGenres.isEmpty()) {
                    orderedGenres.take(6).flatMap { GENRE_SUGGESTED_ARTISTS[it.id].orEmpty().take(2) }
                } else {
                    selectedGenres.flatMap { genreId ->
                        GENRE_SUGGESTED_ARTISTS[genreId].orEmpty()
                    }
                }
            val fallback =
                if (fromGenres.size < 8) {
                    listOf("Shakira", "Bad Bunny", "Queen", "Coldplay", "Karol G", "Marc Anthony", "Carlos Vives", "Daft Punk")
                } else {
                    emptyList()
                }
            (selectedArtists + fromGenres + fallback).distinct()
        }

    val currentSelectionCount = if (step == 1) selectedGenres.size else selectedArtists.size
    val canProceed = currentSelectionCount == ONBOARDING_REQUIRED_COUNT

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            // Top bar: step indicator + counter pill + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.onboarding_step_indicator, step, 2),
                        style = typo().labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Box(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (canProceed) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                ).border(
                                    width = 1.dp,
                                    color =
                                        if (canProceed) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                ).padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.onboarding_counter_format, currentSelectionCount, ONBOARDING_REQUIRED_COUNT),
                            style = typo().labelMedium.copy(fontWeight = FontWeight.Bold),
                            color =
                                if (canProceed) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                        )
                    }
                }
                TextButton(onClick = onSkip) {
                    Text(
                        text = stringResource(Res.string.onboarding_skip),
                        style = typo().labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(10.dp))
                Image(
                    painter = painterResource(Res.drawable.circle_app_icon),
                    contentDescription = null,
                    modifier = Modifier.size(62.dp).clip(CircleShape),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text =
                        stringResource(
                            if (step == 1) Res.string.onboarding_welcome_title else Res.string.onboarding_artists_title,
                        ),
                    style = typo().headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text =
                        stringResource(
                            if (step == 1) Res.string.onboarding_genres_subtitle_3 else Res.string.onboarding_artists_subtitle_3,
                        ),
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))

                if (step == 1) {
                    Text(
                        text = stringResource(Res.string.onboarding_genres_title),
                        style = typo().titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    )
                    val atLimit = selectedGenres.size >= ONBOARDING_REQUIRED_COUNT
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        orderedGenres.forEach { genre ->
                            val selected = genre.id in selectedGenres
                            val enabled = selected || !atLimit
                            OnboardingChip(
                                label = stringResource(genre.labelRes),
                                selected = selected,
                                enabled = enabled,
                                onClick = {
                                    if (selected) {
                                        selectedGenres = selectedGenres - genre.id
                                    } else if (!atLimit) {
                                        selectedGenres = selectedGenres + genre.id
                                    }
                                },
                            )
                        }
                    }
                } else {
                    val atLimit = selectedArtists.size >= ONBOARDING_REQUIRED_COUNT
                    // Quick custom artist input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = customArtistInput,
                            onValueChange = { customArtistInput = it },
                            singleLine = true,
                            enabled = !atLimit,
                            placeholder = {
                                Text(
                                    text = stringResource(Res.string.onboarding_add_artist_hint),
                                    style = typo().bodyMedium,
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        IconButton(
                            onClick = {
                                val clean = customArtistInput.trim()
                                if (clean.isNotEmpty() && selectedArtists.size < ONBOARDING_REQUIRED_COUNT) {
                                    selectedArtists = selectedArtists + clean
                                    customArtistInput = ""
                                }
                            },
                            enabled = !atLimit && customArtistInput.trim().isNotEmpty(),
                            colors =
                                IconButtonDefaults.iconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                ),
                            modifier = Modifier.size(48.dp).clip(CircleShape),
                        ) {
                            Icon(imageVector = SimpIcons.Add, contentDescription = null)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        suggestedArtists.forEach { artist ->
                            val selected = artist in selectedArtists
                            val enabled = selected || !atLimit
                            OnboardingChip(
                                label = artist,
                                selected = selected,
                                enabled = enabled,
                                onClick = {
                                    if (selected) {
                                        selectedArtists = selectedArtists - artist
                                    } else if (!atLimit) {
                                        selectedArtists = selectedArtists + artist
                                    }
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Vortex Core notifications consent note (enabled by default, toggleable in Settings)
            Text(
                text = stringResource(Res.string.vortex_onboarding_news_consent),
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
            )

            // Bottom action buttons with guaranteed high contrast across all themes (including Sand/Light)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step == 2) {
                    OutlinedButton(
                        onClick = { step = 1 },
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.onboarding_back),
                            style = typo().labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Button(
                    onClick = {
                        if (step == 1) {
                            step = 2
                        } else {
                            onComplete(selectedGenres.toList(), selectedArtists.toList())
                        }
                    },
                    enabled = canProceed,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        ),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text(
                        text =
                            stringResource(
                                if (step == 1) Res.string.onboarding_next else Res.string.onboarding_finish,
                            ),
                        style = typo().labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color =
                            if (canProceed) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                            },
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingChip(
    label: String,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .alpha(if (enabled) 1f else 0.45f)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                ).border(
                    width = 1.dp,
                    color =
                        if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    shape = RoundedCornerShape(22.dp),
                ).then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = typo().labelLarge.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
