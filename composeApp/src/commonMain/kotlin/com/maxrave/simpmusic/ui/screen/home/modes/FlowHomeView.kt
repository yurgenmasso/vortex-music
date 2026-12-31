/*
 * Vortex Music
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.screen.home.modes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.utils.connectArtists
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.DesktopMiniPlayerClearance
import com.maxrave.simpmusic.expect.ui.VerticalScrollBar
import com.maxrave.simpmusic.extension.mouseDragScroll
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.HomeContentCard
import com.maxrave.simpmusic.ui.component.HomeItem as HomeShelfItem
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.navigation.destination.home.MoodDestination
import com.maxrave.simpmusic.ui.screen.onboarding.VORTEX_GENRE_OPTIONS
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.HomeViewModel
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.flow_artists
import simpmusic.composeapp.generated.resources.flow_discoveries
import simpmusic.composeapp.generated.resources.flow_genres
import simpmusic.composeapp.generated.resources.flow_new_releases
import simpmusic.composeapp.generated.resources.flow_playlists
import simpmusic.composeapp.generated.resources.personalized_for_you
import simpmusic.composeapp.generated.resources.recently_played

private const val MAX_FLOW_ROW_ITEMS = 12
private const val MAX_FLOW_DISCOVERY_SHELVES = 4

/**
 * MODO 2 — FLOW: Calm editorial exploration with bounded horizontal rows.
 * Shares the exact same catalog, playback engine, and state as MOSAIC and DECK.
 */
@Composable
fun FlowHomeView(
    topPadding: Dp,
    homeShelves: List<HomeItem>,
    newRelease: List<HomeItem>,
    mood: Mood?,
    personalizedPicks: List<SongsResult>,
    activeMoodParams: String? = null,
    activeMoodLabel: String? = null,
    activeMoodSongs: List<SongsResult> = emptyList(),
    homeViewModel: HomeViewModel,
    navController: NavController,
    onPlayPersonalized: (SongsResult, String) -> Unit,
    onContentLongClick: (Content) -> Unit,
    onOpenGenreFallback: (String) -> Unit,
    onScrolling: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val isDesktop = getPlatform() == Platform.Desktop
    val bottomPadding = if (isDesktop) DesktopMiniPlayerClearance + 24.dp else 120.dp
    val isMoodFiltered = !activeMoodParams.isNullOrBlank()

    LaunchedEffect(activeMoodParams) {
        listState.scrollToItem(0)
    }

    val atTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 80
        }
    }
    LaunchedEffect(atTop) { onScrolling(atTop) }

    val allContents =
        remember(homeShelves) {
            homeShelves.flatMap { shelf -> shelf.contents.filterNotNull() }
        }
    val newReleaseItems =
        remember(newRelease) {
            newRelease.flatMap { shelf -> shelf.contents.filterNotNull() }.take(MAX_FLOW_ROW_ITEMS)
        }
    val artistItems =
        remember(allContents) {
            allContents
                .filter { it.browseId?.startsWith("UC") == true || it.playlistId?.startsWith("UC") == true }
                .distinctBy { it.browseId ?: it.playlistId ?: it.title }
                .take(MAX_FLOW_ROW_ITEMS)
        }
    val playlistItems =
        remember(allContents) {
            allContents
                .filter { !it.playlistId.isNullOrEmpty() && it.videoId.isNullOrEmpty() && it.playlistId?.startsWith("UC") != true }
                .distinctBy { it.playlistId }
                .take(MAX_FLOW_ROW_ITEMS)
        }
    val discoveryShelves =
        remember(homeShelves) {
            homeShelves.take(MAX_FLOW_DISCOVERY_SHELVES)
        }
    val moodItems =
        remember(mood) {
            mood?.sections?.flatMap { it.items }?.distinctBy { it.params }.orEmpty().take(MAX_FLOW_ROW_ITEMS)
        }
    val personalizedTitle = stringResource(Res.string.personalized_for_you)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding =
                PaddingValues(
                    top = topPadding + 10.dp,
                    bottom = bottomPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // 1. Active mood songs (when a Mood vertical is selected) OR personalized discovery row (in "All")
            if (isMoodFiltered) {
                if (activeMoodSongs.isNotEmpty()) {
                    val moodTitle = activeMoodLabel ?: personalizedTitle
                    item(key = "flow_section_active_mood") {
                        FlowRowSection(title = moodTitle) {
                            val rowState = rememberLazyListState()
                            LazyRow(
                                state = rowState,
                                modifier = Modifier.mouseDragScroll(rowState),
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(
                                    items = activeMoodSongs.take(MAX_FLOW_ROW_ITEMS),
                                    key = { "flow_mood_song_${activeMoodParams}_${it.videoId}" },
                                ) { song ->
                                    FlowSongTile(
                                        title = song.title.orEmpty(),
                                        subtitle = song.artists?.map { it.name }?.connectArtists().orEmpty(),
                                        artworkUrl = song.thumbnails?.lastOrNull()?.url,
                                        onClick = { onPlayPersonalized(song, moodTitle) },
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (personalizedPicks.isNotEmpty()) {
                item(key = "flow_section_personalized") {
                    FlowRowSection(
                        title = personalizedTitle,
                    ) {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            state = rowState,
                            modifier = Modifier.mouseDragScroll(rowState),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(
                                items = personalizedPicks.take(MAX_FLOW_ROW_ITEMS),
                                key = { "flow_pick_${it.videoId}" },
                            ) { song ->
                                FlowSongTile(
                                    title = song.title.orEmpty(),
                                    subtitle = song.artists?.map { it.name }?.connectArtists().orEmpty(),
                                    artworkUrl = song.thumbnails?.lastOrNull()?.url,
                                    onClick = { onPlayPersonalized(song, personalizedTitle) },
                                )
                            }
                        }
                    }
                }
            }

            // 2. New releases (only in main "All" feed so mood verticals stay focused on that mood)
            if (!isMoodFiltered && newReleaseItems.isNotEmpty()) {
                item(key = "flow_section_new_releases") {
                    FlowRowSection(title = stringResource(Res.string.flow_new_releases)) {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            state = rowState,
                            modifier = Modifier.mouseDragScroll(rowState),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            itemsIndexed(
                                items = newReleaseItems,
                                key = { index, item -> "flow_nr_${item.videoId ?: item.browseId ?: item.title}_$index" },
                            ) { _, content ->
                                HomeContentCard(
                                    temp = content,
                                    navController = navController,
                                    viewModel = homeViewModel,
                                    onLongClick = onContentLongClick,
                                    fillMaxWidth = false,
                                )
                            }
                        }
                    }
                }
            }

            // 3. Music genres
            item(key = "flow_section_genres") {
                FlowRowSection(title = stringResource(Res.string.flow_genres)) {
                    val rowState = rememberLazyListState()
                    LazyRow(
                        state = rowState,
                        modifier = Modifier.mouseDragScroll(rowState),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (moodItems.isNotEmpty()) {
                            items(
                                items = moodItems,
                                key = { "flow_mood_${it.params}" },
                            ) { item ->
                                FlowGenrePill(
                                    title = item.title,
                                    onClick = { navController.navigate(MoodDestination(item.params)) },
                                )
                            }
                        } else {
                            items(
                                items = VORTEX_GENRE_OPTIONS,
                                key = { "flow_genre_${it.id}" },
                            ) { genre ->
                                FlowGenrePill(
                                    title = stringResource(genre.labelRes),
                                    onClick = { onOpenGenreFallback(genre.queryTerm) },
                                )
                            }
                        }
                    }
                }
            }

            // 4. Independent / Featured artists
            if (artistItems.isNotEmpty()) {
                item(key = "flow_section_artists") {
                    FlowRowSection(title = stringResource(Res.string.flow_artists)) {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            state = rowState,
                            modifier = Modifier.mouseDragScroll(rowState),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            itemsIndexed(
                                items = artistItems,
                                key = { index, item -> "flow_artist_${item.browseId ?: item.playlistId ?: item.title}_$index" },
                            ) { _, content ->
                                HomeContentCard(
                                    temp = content,
                                    navController = navController,
                                    viewModel = homeViewModel,
                                    onLongClick = onContentLongClick,
                                    fillMaxWidth = false,
                                )
                            }
                        }
                    }
                }
            }

            // 5. Playlists
            if (playlistItems.isNotEmpty()) {
                item(key = "flow_section_playlists") {
                    FlowRowSection(title = stringResource(Res.string.flow_playlists)) {
                        val rowState = rememberLazyListState()
                        LazyRow(
                            state = rowState,
                            modifier = Modifier.mouseDragScroll(rowState),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            itemsIndexed(
                                items = playlistItems,
                                key = { index, item -> "flow_pl_${item.playlistId ?: item.title}_$index" },
                            ) { _, content ->
                                HomeContentCard(
                                    temp = content,
                                    navController = navController,
                                    viewModel = homeViewModel,
                                    onLongClick = onContentLongClick,
                                    fillMaxWidth = false,
                                )
                            }
                        }
                    }
                }
            }

            // 6. Bounded music discoveries
            if (discoveryShelves.isNotEmpty()) {
                item(key = "flow_section_discoveries_title") {
                    Text(
                        text = stringResource(Res.string.flow_discoveries),
                        style = typo().titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                itemsIndexed(
                    items = discoveryShelves,
                    key = { index, shelf -> "flow_discovery_${shelf.title}_$index" },
                ) { _, shelf ->
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        HomeShelfItem(
                            navController = navController,
                            data = shelf,
                        )
                    }
                }
            }
        }

        if (isDesktop) {
            VerticalScrollBar(
                scrollState = listState,
                modifier = Modifier.padding(top = topPadding, bottom = DesktopMiniPlayerClearance),
            )
        }
    }
}

@Composable
private fun FlowRowSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = title,
            style = typo().titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        content()
    }
}

@Composable
private fun FlowSongTile(
    title: String,
    subtitle: String,
    artworkUrl: String?,
    onClick: () -> Unit,
) {
    val fallback = rememberHolderPainter()
    Column(
        modifier =
            Modifier
                .width(138.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(artworkUrl)
                    .crossfade(true)
                    .build(),
            placeholder = fallback,
            error = fallback,
            fallback = fallback,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(138.dp).clip(ArtworkShape),
        )
        Text(
            text = title,
            style = typo().bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FlowGenrePill(
    title: String,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .width(136.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                ).clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = title,
            style = typo().titleSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
