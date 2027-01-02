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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.component.HomeContentCard
import com.maxrave.simpmusic.ui.component.VortexCoreEcosystemFooter
import com.maxrave.simpmusic.ui.component.VortexGenreCard
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.icon.Category
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.screen.onboarding.VortexGenreCatalog
import com.maxrave.simpmusic.ui.theme.ArtworkShape
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.HomeViewModel
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.auto_mixes_title
import simpmusic.composeapp.generated.resources.mosaic_collections_section
import simpmusic.composeapp.generated.resources.mosaic_genres_section
import simpmusic.composeapp.generated.resources.personalized_for_you

/**
 * MODO 1 — MOSAIC: Visual library in clean, responsive adaptive grids.
 * Shares the exact same catalog, playback engine, and state as FLOW and DECK.
 */
@Composable
fun MosaicHomeView(
    topPadding: Dp,
    homeShelves: List<HomeItem>,
    newRelease: List<HomeItem>,
    mood: Mood?,
    personalizedPicks: List<SongsResult>,
    autoMixSongs: List<SongsResult> = emptyList(),
    regionCode: String = VortexGenreCatalog.DEFAULT_TESTING_REGION_CODE,
    activeMoodParams: String? = null,
    activeMoodLabel: String? = null,
    activeMoodSongs: List<SongsResult> = emptyList(),
    homeViewModel: HomeViewModel,
    navController: NavController,
    onPlayPersonalized: (SongsResult, String) -> Unit,
    onContentLongClick: (Content) -> Unit,
    onOpenGenreFallback: (String) -> Unit,
    onLoadMore: () -> Unit,
    onScrolling: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val isDesktop = getPlatform() == Platform.Desktop
    val minCellSize = if (isDesktop) 168.dp else 156.dp
    val bottomPadding = if (isDesktop) DesktopMiniPlayerClearance + 24.dp else 120.dp

    LaunchedEffect(activeMoodParams) {
        gridState.scrollToItem(0)
    }

    val atTop by remember {
        derivedStateOf {
            gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset < 80
        }
    }
    LaunchedEffect(atTop) { onScrolling(atTop) }

    val shouldPaginate by remember {
        derivedStateOf {
            val total = gridState.layoutInfo.totalItemsCount
            val last = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            total > 0 && last >= total - 4
        }
    }
    LaunchedEffect(shouldPaginate) {
        if (shouldPaginate) onLoadMore()
    }

    // Flatten and deduplicate catalog cards with per-artist cap to avoid repetitive blocks.
    val isMoodFiltered = !activeMoodParams.isNullOrBlank()
    val catalogCards =
        remember(homeShelves, newRelease, isMoodFiltered) {
            val seen = HashSet<String>()
            val artistCounts = HashMap<String, Int>()
            val result = ArrayList<Content>()
            val sourceShelves = if (isMoodFiltered) homeShelves else (homeShelves + newRelease)
            sourceShelves.forEach { shelf ->
                shelf.contents.forEach { content ->
                    if (content != null) {
                        val id = content.videoId ?: content.browseId ?: content.playlistId ?: content.title
                        val artistKey = content.artists?.firstOrNull()?.name?.trim()?.lowercase().orEmpty()
                        val artistAllowed = artistKey.isEmpty() || (artistCounts[artistKey] ?: 0) < 2
                        if (id.isNotEmpty() && artistAllowed && seen.add(id)) {
                            if (artistKey.isNotEmpty()) {
                                artistCounts[artistKey] = (artistCounts[artistKey] ?: 0) + 1
                            }
                            result.add(content)
                        }
                    }
                }
            }
            result
        }

    // Strictly real music genres ordered by regional affinity (never mixed with Moods).
    val orderedGenres =
        remember(regionCode) {
            VortexGenreCatalog.orderedGenres(regionCode)
        }
    val shelfTitlePersonalized = stringResource(Res.string.personalized_for_you)
    val autoMixTitle = stringResource(Res.string.auto_mixes_title)

    Box(modifier = modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = minCellSize),
            state = gridState,
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = topPadding + 10.dp,
                    bottom = bottomPadding,
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (isMoodFiltered) {
                if (activeMoodSongs.isNotEmpty()) {
                    val moodTitle = activeMoodLabel ?: shelfTitlePersonalized
                    item(
                        key = "mosaic_header_active_mood",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        MosaicSectionTitle(text = moodTitle)
                    }
                    items(
                        items = activeMoodSongs.take(12),
                        key = { "mosaic_mood_song_${activeMoodParams}_${it.videoId}" },
                    ) { song ->
                        MosaicSongCard(
                            title = song.title.orEmpty(),
                            subtitle = song.artists?.map { it.name }?.connectArtists().orEmpty(),
                            artworkUrl = song.thumbnails?.lastOrNull()?.url,
                            onClick = { onPlayPersonalized(song, moodTitle) },
                        )
                    }
                }
            } else if (personalizedPicks.isNotEmpty()) {
                item(
                    key = "mosaic_header_personalized",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    MosaicSectionTitle(text = shelfTitlePersonalized)
                }
                items(
                    items = personalizedPicks.take(8),
                    key = { "mosaic_pick_${it.videoId}" },
                ) { song ->
                    MosaicSongCard(
                        title = song.title.orEmpty(),
                        subtitle = song.artists?.map { it.name }?.connectArtists().orEmpty(),
                        artworkUrl = song.thumbnails?.lastOrNull()?.url,
                        onClick = { onPlayPersonalized(song, shelfTitlePersonalized) },
                    )
                }
            }

            if (!isMoodFiltered && autoMixSongs.isNotEmpty()) {
                item(
                    key = "mosaic_header_auto_mixes",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    MosaicSectionTitle(text = autoMixTitle)
                }
                items(
                    items = autoMixSongs.take(6),
                    key = { "mosaic_automix_${it.videoId}" },
                    span = { GridItemSpan(maxLineSpan) },
                ) { song ->
                    MosaicCompactMixRow(
                        title = song.title.orEmpty(),
                        subtitle = song.artists?.map { it.name }?.connectArtists().orEmpty(),
                        artworkUrl = song.thumbnails?.lastOrNull()?.url,
                        onClick = { onPlayPersonalized(song, autoMixTitle) },
                    )
                }
            }

            if (!isMoodFiltered) {
                item(
                    key = "mosaic_header_genres",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    MosaicSectionTitle(text = stringResource(Res.string.mosaic_genres_section))
                }

                itemsIndexed(
                    items = orderedGenres.take(18),
                    key = { _, genre -> "mosaic_genre_${genre.id}" },
                ) { _, genre ->
                    val label = stringResource(genre.labelRes)
                    VortexGenreCard(
                        genreId = genre.id,
                        title = label,
                        accentColor = genre.accentColor,
                        onClick = { onOpenGenreFallback(genre.queryEs) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 84.dp,
                        illustrationSize = 46.dp,
                    )
                }
            }

            if (catalogCards.isNotEmpty()) {
                item(
                    key = "mosaic_header_collections",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    MosaicSectionTitle(text = stringResource(Res.string.mosaic_collections_section))
                }
                itemsIndexed(
                    items = catalogCards,
                    key = { index, content ->
                        "mosaic_card_${content.videoId ?: content.browseId ?: content.playlistId ?: content.title}_$index"
                    },
                ) { _, content ->
                    HomeContentCard(
                        temp = content,
                        navController = navController,
                        viewModel = homeViewModel,
                        onLongClick = onContentLongClick,
                        fillMaxWidth = true,
                    )
                }
            }

            item(
                key = "mosaic_vortex_core_footer",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                VortexCoreEcosystemFooter()
            }
        }

        if (isDesktop) {
            VerticalScrollBar(
                scrollState = gridState,
                modifier = Modifier.padding(top = topPadding, bottom = DesktopMiniPlayerClearance),
            )
        }
    }
}

@Composable
private fun MosaicSectionTitle(text: String) {
    Text(
        text = text,
        style = typo().titleLarge.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun MosaicSongCard(
    title: String,
    subtitle: String,
    artworkUrl: String?,
    onClick: () -> Unit,
) {
    val fallback = rememberHolderPainter()
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp),
                ).clickable(onClick = onClick)
                .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(ArtworkShape),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = typo().bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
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
}

@Composable
private fun MosaicGenreTile(
    title: String,
    artworkUrl: String?,
    accentTint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .aspectRatio(1.45f)
                .clip(RoundedCornerShape(12.dp))
                .background(accentTint)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                ).clickable(onClick = onClick),
    ) {
        if (!artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(artworkUrl)
                        .crossfade(true)
                        .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.18f),
                                    Color.Black.copy(alpha = 0.72f),
                                ),
                            ),
                        ),
            )
        } else {
            Icon(
                imageVector = SimpIcons.Category,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(26.dp),
            )
        }
        Text(
            text = title,
            style = typo().titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (!artworkUrl.isNullOrBlank()) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
        )
    }
}


@Composable
private fun MosaicCompactMixRow(
    title: String,
    subtitle: String,
    artworkUrl: String?,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp),
                ).clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(artworkUrl)
                    .crossfade(250)
                    .build(),
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(ArtworkShape),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typo().bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = typo().labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            imageVector = SimpIcons.PlayArrow,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}
