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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.expect.ui.DesktopMiniPlayerClearance
import com.maxrave.simpmusic.expect.ui.VerticalScrollBar
import com.maxrave.simpmusic.extension.mouseDragScroll
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.ArrowForwardIos
import com.maxrave.simpmusic.ui.icon.DownloadForOffline
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.MusicNote
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.MoodDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import com.maxrave.simpmusic.ui.screen.library.LibraryDynamicPlaylistType
import com.maxrave.simpmusic.ui.screen.onboarding.VORTEX_GENRE_OPTIONS
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.LibrarySidebarItem
import com.maxrave.simpmusic.viewModel.LibrarySidebarKind
import com.maxrave.simpmusic.viewModel.LibrarySidebarViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.albums
import simpmusic.composeapp.generated.resources.artists
import simpmusic.composeapp.generated.resources.deck_all_filter
import simpmusic.composeapp.generated.resources.deck_empty_collection
import simpmusic.composeapp.generated.resources.deck_load_more
import simpmusic.composeapp.generated.resources.deck_offline_downloads
import simpmusic.composeapp.generated.resources.deck_songs_section
import simpmusic.composeapp.generated.resources.deck_your_collection
import simpmusic.composeapp.generated.resources.favorite
import simpmusic.composeapp.generated.resources.genres
import simpmusic.composeapp.generated.resources.library
import simpmusic.composeapp.generated.resources.playlists

private enum class DeckFilter { ALL, PLAYLISTS, ARTISTS, ALBUMS, GENRES }

private const val DECK_PAGE_SIZE = 30

/**
 * MODO 3 — DECK: Organized personal music library designed for large catalogs (100k–1M songs).
 * Uses virtualized lists with progressive pagination and direct section cards.
 */
@Composable
fun DeckHomeView(
    topPadding: Dp,
    mood: Mood?,
    navController: NavController,
    onOpenGenreFallback: (String) -> Unit,
    onScrolling: (Boolean) -> Unit,
    viewModel: LibrarySidebarViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    val overview by viewModel.overview.collectAsStateWithLifecycle()
    val allItems by viewModel.items.collectAsStateWithLifecycle()

    val isDesktop = getPlatform() == Platform.Desktop
    val listState = rememberLazyListState()
    val bottomPadding = if (isDesktop) DesktopMiniPlayerClearance + 24.dp else 120.dp

    var activeFilter by rememberSaveable { mutableStateOf(DeckFilter.ALL) }
    var visibleLimit by rememberSaveable(activeFilter) { mutableIntStateOf(DECK_PAGE_SIZE) }

    val atTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 80
        }
    }
    LaunchedEffect(atTop) { onScrolling(atTop) }

    val filteredItems =
        remember(allItems, activeFilter) {
            when (activeFilter) {
                DeckFilter.ALL -> allItems
                DeckFilter.PLAYLISTS -> allItems.filter { it.kind == LibrarySidebarKind.PLAYLIST }
                DeckFilter.ARTISTS -> allItems.filter { it.kind == LibrarySidebarKind.ARTIST }
                DeckFilter.ALBUMS -> allItems.filter { it.kind == LibrarySidebarKind.ALBUM }
                DeckFilter.GENRES -> emptyList()
            }
        }
    val pagedItems =
        remember(filteredItems, visibleLimit) {
            filteredItems.take(visibleLimit)
        }
    val hasMore = filteredItems.size > visibleLimit

    val quickCards =
        listOf(
            DeckQuickCardData(
                title = stringResource(Res.string.favorite),
                count = overview?.favorite?.count,
                icon = SimpIcons.Favorite,
                onClick = {
                    navController.navigate(LibraryDynamicPlaylistDestination(type = LibraryDynamicPlaylistType.Favorite.toStringParams()))
                },
            ),
            DeckQuickCardData(
                title = stringResource(Res.string.deck_offline_downloads),
                count = overview?.downloaded?.count,
                icon = SimpIcons.DownloadForOffline,
                onClick = {
                    navController.navigate(LibraryDynamicPlaylistDestination(type = LibraryDynamicPlaylistType.Downloaded.toStringParams()))
                },
            ),
            DeckQuickCardData(
                title = stringResource(Res.string.deck_songs_section),
                count = overview?.mostPlayed?.count,
                icon = SimpIcons.MusicNote,
                onClick = {
                    navController.navigate(LibraryDynamicPlaylistDestination(type = LibraryDynamicPlaylistType.MostPlayed.toStringParams()))
                },
            ),
            DeckQuickCardData(
                title = stringResource(Res.string.library),
                count = allItems.size.takeIf { it > 0 },
                icon = SimpIcons.LibraryMusic,
                onClick = { navController.navigate(LibraryDestination) },
            ),
        )

    val columnsPerRow = if (isDesktop) 4 else 2
    val moodItems =
        remember(mood) {
            mood?.sections?.flatMap { it.items }.orEmpty()
        }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topPadding + 10.dp,
                    bottom = bottomPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "deck_header_collection") {
                Text(
                    text = stringResource(Res.string.deck_your_collection),
                    style = typo().titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                )
            }

            item(key = "deck_quick_cards") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickCards.chunked(columnsPerRow).forEach { rowCards ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowCards.forEach { card ->
                                DeckQuickCard(
                                    data = card,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columnsPerRow - rowCards.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item(key = "deck_filter_strip") {
                val filterRowState = rememberLazyListState()
                LazyRow(
                    state = filterRowState,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp).mouseDragScroll(filterRowState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val filters =
                        listOf(
                            DeckFilter.ALL to Res.string.deck_all_filter,
                            DeckFilter.PLAYLISTS to Res.string.playlists,
                            DeckFilter.ARTISTS to Res.string.artists,
                            DeckFilter.ALBUMS to Res.string.albums,
                            DeckFilter.GENRES to Res.string.genres,
                        )
                    items(filters, key = { it.first.name }) { (filter, labelRes) ->
                        val selected = activeFilter == filter
                        Box(
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(20.dp))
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
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                            },
                                        shape = RoundedCornerShape(20.dp),
                                    ).clickable { activeFilter = filter }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = typo().labelMedium.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (activeFilter == DeckFilter.GENRES) {
                val genreCols = if (isDesktop) 4 else 2
                if (moodItems.isNotEmpty()) {
                    val rows = moodItems.chunked(genreCols)
                    items(
                        items = rows,
                        key = { row -> "deck_mood_row_${row.firstOrNull()?.params}" },
                    ) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { item ->
                                Box(
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainer)
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                                RoundedCornerShape(10.dp),
                                            ).clickable { navController.navigate(MoodDestination(item.params)) }
                                            .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(
                                        text = item.title,
                                        style = typo().bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            repeat(genreCols - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    val rows = VORTEX_GENRE_OPTIONS.chunked(genreCols)
                    items(
                        items = rows,
                        key = { row -> "deck_genre_row_${row.firstOrNull()?.id}" },
                    ) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { genre ->
                                Box(
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainer)
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                                RoundedCornerShape(10.dp),
                                            ).clickable { onOpenGenreFallback(genre.queryTerm) }
                                            .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(
                                        text = stringResource(genre.labelRes),
                                        style = typo().bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            repeat(genreCols - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else if (pagedItems.isEmpty()) {
                item(key = "deck_empty_state") {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                    RoundedCornerShape(14.dp),
                                ).padding(28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.deck_empty_collection),
                            style = typo().bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(
                    items = pagedItems,
                    key = { "deck_item_${it.key}" },
                ) { item ->
                    DeckLibraryRow(
                        item = item,
                        onClick = { navController.navigate(item.destination) },
                    )
                }

                if (hasMore) {
                    item(key = "deck_load_more") {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            OutlinedButton(onClick = { visibleLimit += DECK_PAGE_SIZE }) {
                                Text(text = stringResource(Res.string.deck_load_more))
                            }
                        }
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

private data class DeckQuickCardData(
    val title: String,
    val count: Int?,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

@Composable
private fun DeckQuickCard(
    data: DeckQuickCardData,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .height(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                ).clickable(onClick = data.onClick)
                .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = data.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = data.title,
                style = typo().bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (data.count != null) {
                Text(
                    text = data.count.toString(),
                    style = typo().labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DeckLibraryRow(
    item: LibrarySidebarItem,
    onClick: () -> Unit,
) {
    val fallback = rememberHolderPainter()
    val shape = if (item.kind == LibrarySidebarKind.ARTIST) CircleShape else ArtworkShape
    val secondaryText =
        item.subtitle?.takeIf { it.isNotBlank() }
            ?: item.trackCount?.toString()
            ?: ""

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(item.thumbnail)
                    .crossfade(true)
                    .build(),
            placeholder = fallback,
            error = fallback,
            fallback = fallback,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(44.dp).clip(shape),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = typo().bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (secondaryText.isNotEmpty()) {
                Text(
                    text = secondaryText,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            imageVector = SimpIcons.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(14.dp),
        )
    }
}
