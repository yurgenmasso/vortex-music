/*
 * Vortex Music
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import simpmusic.composeapp.generated.resources.onboarding_artists_subtitle
import simpmusic.composeapp.generated.resources.onboarding_artists_title
import simpmusic.composeapp.generated.resources.onboarding_back
import simpmusic.composeapp.generated.resources.onboarding_finish
import simpmusic.composeapp.generated.resources.onboarding_genres_subtitle
import simpmusic.composeapp.generated.resources.onboarding_genres_title
import simpmusic.composeapp.generated.resources.onboarding_next
import simpmusic.composeapp.generated.resources.onboarding_skip
import simpmusic.composeapp.generated.resources.onboarding_step_indicator
import simpmusic.composeapp.generated.resources.onboarding_welcome_title

const val VORTEX_ONBOARDING_DONE_KEY = "vortex_onboarding_done"
const val VORTEX_FAVORITE_GENRES_KEY = "vortex_favorite_genres"
const val VORTEX_FAVORITE_ARTISTS_KEY = "vortex_favorite_artists"
const val VORTEX_REGION_INITIALIZED_KEY = "vortex_region_initialized"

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

/**
 * Clean 2-step Music Taste Onboarding screen for first launch (and editable from Settings).
 * Step 1: Select favorite genres.
 * Step 2: Select suggested artists for those genres or add any custom artist.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MusicTasteOnboardingScreen(
    initialGenres: Set<String> = emptySet(),
    initialArtists: Set<String> = emptySet(),
    onComplete: (genres: List<String>, artists: List<String>) -> Unit,
    onSkip: () -> Unit,
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedGenres by remember { mutableStateOf(initialGenres) }
    var selectedArtists by remember { mutableStateOf(initialArtists) }
    var customArtistInput by remember { mutableStateOf("") }

    val suggestedArtists =
        remember(selectedGenres, selectedArtists) {
            val fromGenres =
                if (selectedGenres.isEmpty()) {
                    VORTEX_GENRE_OPTIONS.take(5).flatMap { it.suggestedArtists.take(2) }
                } else {
                    VORTEX_GENRE_OPTIONS
                        .filter { it.id in selectedGenres }
                        .flatMap { it.suggestedArtists }
                }
            (selectedArtists + fromGenres).distinct()
        }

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
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            // Top bar: step indicator + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.onboarding_step_indicator, step, 2),
                    style = typo().labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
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
                Spacer(Modifier.height(12.dp))
                Image(
                    painter = painterResource(Res.drawable.circle_app_icon),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp).clip(CircleShape),
                )
                Spacer(Modifier.height(14.dp))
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
                            if (step == 1) Res.string.onboarding_genres_subtitle else Res.string.onboarding_artists_subtitle,
                        ),
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(22.dp))

                if (step == 1) {
                    Text(
                        text = stringResource(Res.string.onboarding_genres_title),
                        style = typo().titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VORTEX_GENRE_OPTIONS.forEach { genre ->
                            val selected = genre.id in selectedGenres
                            OnboardingChip(
                                label = stringResource(genre.labelRes),
                                selected = selected,
                                onClick = {
                                    selectedGenres =
                                        if (selected) selectedGenres - genre.id else selectedGenres + genre.id
                                },
                            )
                        }
                    }
                } else {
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
                                if (clean.isNotEmpty()) {
                                    selectedArtists = selectedArtists + clean
                                    customArtistInput = ""
                                }
                            },
                            colors =
                                IconButtonDefaults.iconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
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
                            OnboardingChip(
                                label = artist,
                                selected = selected,
                                onClick = {
                                    selectedArtists =
                                        if (selected) selectedArtists - artist else selectedArtists + artist
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Bottom action buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step == 2) {
                    OutlinedButton(
                        onClick = { step = 1 },
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text(text = stringResource(Res.string.onboarding_back))
                    }
                }
                Button(
                    onClick = {
                        if (step == 1) {
                            step = 2
                        } else {
                            val finalArtists =
                                customArtistInput.trim().takeIf { it.isNotEmpty() }?.let { selectedArtists + it }
                                    ?: selectedArtists
                            onComplete(selectedGenres.toList(), finalArtists.toList())
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text(
                        text =
                            stringResource(
                                if (step == 1) Res.string.onboarding_next else Res.string.onboarding_finish,
                            ),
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
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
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
                ).clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = typo().labelLarge.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
