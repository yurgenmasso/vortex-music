/*
 * SimpMusic - https://github.com/maxrave-dev/SimpMusic
 * Copyright (C) 2023-present maxrave-dev and contributors
 *
 * Licensed under the GNU General Public License v3.0 with additional terms
 * under section 7 (see the LICENSE file). In short:
 * - Do not use this code in closed-source or non-GPL software. Any software
 *   that includes it and is distributed must be released, with its full
 *   source code, under the GPL v3.
 * - Keep this notice intact and show "Based on SimpMusic by maxrave-dev"
 *   in the app's About or Credits screen.
 * - Give modified versions a different name, application ID and icon, and do
 *   not use the SimpMusic name or logo.
 * - Do not use this code to train, fine-tune or evaluate AI models.
 *
 * Violations will be reported, including DMCA takedown notices to the
 * hosting service or app store.
 */

package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.viewModelScope
import com.maxrave.common.SELECTED_LANGUAGE
import com.maxrave.domain.data.entities.SearchHistory
import com.maxrave.domain.data.model.searchResult.albums.AlbumsResult
import com.maxrave.domain.data.model.searchResult.artists.ArtistsResult
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.domain.data.model.searchResult.videos.VideosResult
import com.maxrave.domain.data.type.SearchResultType
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.toQueryList
import com.maxrave.logger.LogLevel
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.albums
import simpmusic.composeapp.generated.resources.all
import simpmusic.composeapp.generated.resources.artists
import simpmusic.composeapp.generated.resources.featured_playlists
import simpmusic.composeapp.generated.resources.playlists
import simpmusic.composeapp.generated.resources.podcasts
import simpmusic.composeapp.generated.resources.songs
import simpmusic.composeapp.generated.resources.videos

// State cho tìm kiếm
data class SearchScreenState(
    val searchType: SearchType = SearchType.ALL,
    val searchAllResult: List<SearchResultType> = emptyList(),
    val searchSongsResult: List<SongsResult> = emptyList(),
    val searchVideosResult: List<VideosResult> = emptyList(),
    val searchAlbumsResult: List<AlbumsResult> = emptyList(),
    val searchArtistsResult: List<ArtistsResult> = emptyList(),
    val searchPlaylistsResult: List<PlaylistsResult> = emptyList(),
    val searchFeaturedPlaylistsResult: List<PlaylistsResult> = emptyList(),
    val searchPodcastsResult: List<PlaylistsResult> = emptyList(),
    val suggestQueries: List<String> = emptyList(),
    val suggestYTItems: List<SearchResultType> = emptyList(),
)

// Loại tìm kiếm
enum class SearchType {
    ALL,
    SONGS,
    VIDEOS,
    ALBUMS,
    ARTISTS,
    PLAYLISTS,
    FEATURED_PLAYLISTS,
    PODCASTS,
}

fun SearchType.toStringRes(): StringResource =
    when (this) {
        SearchType.ALL -> Res.string.all
        SearchType.SONGS -> Res.string.songs
        SearchType.VIDEOS -> Res.string.videos
        SearchType.ALBUMS -> Res.string.albums
        SearchType.ARTISTS -> Res.string.artists
        SearchType.PLAYLISTS -> Res.string.playlists
        SearchType.FEATURED_PLAYLISTS -> Res.string.featured_playlists
        SearchType.PODCASTS -> Res.string.podcasts
    }

// UI state cho tìm kiếm
sealed class SearchScreenUIState {
    object Empty : SearchScreenUIState()

    object Loading : SearchScreenUIState()

    object Success : SearchScreenUIState()

    object Error : SearchScreenUIState()
}

class SearchViewModel(
    private val dataStoreManager: DataStoreManager,
    private val searchRepository: SearchRepository,
    private val homeRepository: HomeRepository,
) : BaseViewModel() {
    private val _searchScreenUIState = MutableStateFlow<SearchScreenUIState>(SearchScreenUIState.Empty)
    val searchScreenUIState: StateFlow<SearchScreenUIState> get() = _searchScreenUIState.asStateFlow()

    private val _searchScreenState = MutableStateFlow(SearchScreenState())
    val searchScreenState: StateFlow<SearchScreenState> get() = _searchScreenState.asStateFlow()

    private val _searchHistory: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())
    val searchHistory: StateFlow<List<String>> get() = _searchHistory.asStateFlow()

    /** Browse categories shown on the empty search screen, the way YouTube Music itself does. */
    private val _moodAndGenres: MutableStateFlow<Mood?> = MutableStateFlow(null)
    val moodAndGenres: StateFlow<Mood?> get() = _moodAndGenres.asStateFlow()

    /** Cover art per category params, filled in as tiles scroll into view. */
    private val _moodArtwork: MutableStateFlow<Map<String, String>> = MutableStateFlow(emptyMap())
    val moodArtwork: StateFlow<Map<String, String>> get() = _moodArtwork.asStateFlow()

    private val requestedArtwork = mutableSetOf<String>()
    private var activeSearchJob: Job? = null
    private val lastQueryByType = mutableMapOf<SearchType, String>()

    var regionCode: String? = null
    var language: String? = null

    init {
        regionCode = runBlocking { dataStoreManager.location.first() }
        language = runBlocking { dataStoreManager.getString(SELECTED_LANGUAGE).first() }
        getSearchHistory()
        getMoodAndGenres()
    }

    /**
     * Fetched once for the app's lifetime — this ViewModel is a Koin `single`, and the category
     * list changes about as often as YouTube ships a new mood, so re-fetching on every visit to
     * the search tab would be pure waste.
     */
    private fun getMoodAndGenres() {
        if (_moodAndGenres.value != null) return
        viewModelScope.launch {
            homeRepository.getMoodAndMomentsData().collect { resource ->
                if (resource is Resource.Success) {
                    _moodAndGenres.value = resource.data
                }
            }
        }
    }

    /**
     * Resolve the cover for one category. Called from the tile itself, so only categories the user
     * actually scrolls to cost a request — [requestedArtwork] keeps a tile scrolling in and out of
     * view from firing it again.
     */
    fun loadMoodArtwork(params: String) {
        if (!requestedArtwork.add(params)) return
        viewModelScope.launch {
            homeRepository.getMoodCategoryArtwork(params).collect { url ->
                if (url != null) {
                    _moodArtwork.update { it + (params to url) }
                }
            }
        }
    }

    private fun getSearchHistory() {
        viewModelScope.launch {
            searchRepository.getSearchHistory().collect { values ->
                if (values.isNotEmpty()) {
                    values.toQueryList().reversed().let { list ->
                        _searchHistory.value = list
                        log("Search history updated: $list")
                    }
                } else {
                    _searchHistory.value = emptyList()
                    log("Search history is empty")
                }
            }
        }
    }

    fun insertSearchHistory(query: String) {
        viewModelScope.launch {
            searchRepository.insertSearchHistory(SearchHistory(query = query)).collectLatest {
                Logger.d(tag, "Inserted search history: $query, $it")
                getSearchHistory()
            }
        }
    }

    fun deleteSearchHistory() {
        viewModelScope.launch {
            searchRepository.deleteSearchHistory()
            delay(1000)
            getSearchHistory()
        }
    }

    private fun simplifyFallbackQuery(query: String): String {
        val stripped =
            query
                .trim()
                .replace("á", "a", ignoreCase = true)
                .replace("é", "e", ignoreCase = true)
                .replace("í", "i", ignoreCase = true)
                .replace("ó", "o", ignoreCase = true)
                .replace("ú", "u", ignoreCase = true)
                .replace("ñ", "n", ignoreCase = true)
        val tokens =
            stripped
                .split(Regex("\\s+"))
                .filter { token ->
                    token.isNotBlank() &&
                        token.lowercase() !in setOf("exitos", "clasicos", "hits", "music", "musica", "baile", "inolvidables")
                }
        return tokens.joinToString(" ").ifBlank { stripped }
    }

    fun searchSongs(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        activeSearchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        activeSearchJob =
            viewModelScope.launch {
                var songsList = ArrayList<SongsResult>()
                var hadError = false
                searchRepository.getSearchDataSong(cleanQuery).collect { values ->
                    when (values) {
                        is Resource.Success -> values.data?.let { songsList = it }
                        is Resource.Error -> hadError = true
                    }
                }
                if (songsList.isEmpty()) {
                    val fallback = simplifyFallbackQuery(cleanQuery)
                    if (!fallback.equals(cleanQuery, ignoreCase = true)) {
                        searchRepository.getSearchDataSong(fallback).collect { values ->
                            if (values is Resource.Success) {
                                values.data?.let { songsList = it }
                                hadError = false
                            }
                        }
                    }
                }
                if (songsList.isNotEmpty() || !hadError) {
                    lastQueryByType[SearchType.SONGS] = cleanQuery
                    _searchScreenState.update { state ->
                        state.copy(
                            searchType = SearchType.SONGS,
                            searchSongsResult = songsList,
                        )
                    }
                    _searchScreenUIState.value = SearchScreenUIState.Success
                } else {
                    _searchScreenUIState.value = SearchScreenUIState.Error
                }
            }
    }

    fun searchAll(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        activeSearchJob?.cancel()
        _searchScreenUIState.value = SearchScreenUIState.Loading
        activeSearchJob =
            viewModelScope.launch {
                suspend fun fetchBundle(q: String): SearchBundle {
                    var song = ArrayList<SongsResult>()
                    val video = ArrayList<VideosResult>()
                    var album = ArrayList<AlbumsResult>()
                    var artist = ArrayList<ArtistsResult>()
                    var playlist = ArrayList<PlaylistsResult>()
                    var featuredPlaylist = ArrayList<PlaylistsResult>()
                    var podcast = ArrayList<PlaylistsResult>()

                    val job1 =
                        launch {
                            searchRepository.getSearchDataSong(q).collect { values ->
                                if (values is Resource.Success) values.data?.let { song = it }
                            }
                        }
                    val job2 =
                        launch {
                            searchRepository.getSearchDataArtist(q).collect { values ->
                                if (values is Resource.Success) values.data?.let { artist = it }
                            }
                        }
                    val job3 =
                        launch {
                            searchRepository.getSearchDataAlbum(q).collect { values ->
                                if (values is Resource.Success) values.data?.let { album = it }
                            }
                        }
                    val job4 =
                        launch {
                            searchRepository.getSearchDataPlaylist(q).collect { values ->
                                if (values is Resource.Success) values.data?.let { playlist = it }
                            }
                        }
                    val job5 =
                        launch {
                            searchRepository.getSearchDataVideo(q).collect { values ->
                                if (values is Resource.Success) values.data?.let { video.addAll(it) }
                            }
                        }
                    val job6 =
                        launch {
                            searchRepository.getSearchDataFeaturedPlaylist(q).collect { values ->
                                if (values is Resource.Success) values.data?.let { featuredPlaylist = it }
                            }
                        }
                    val job7 =
                        launch {
                            searchRepository.getSearchDataPodcast(q).collect { values ->
                                if (values is Resource.Success) values.data?.let { podcast = it }
                            }
                        }
                    job1.join()
                    job2.join()
                    job3.join()
                    job4.join()
                    job5.join()
                    job6.join()
                    job7.join()
                    return SearchBundle(song, video, album, artist, playlist, featuredPlaylist, podcast)
                }

                try {
                    var bundle = fetchBundle(cleanQuery)
                    if (bundle.song.isEmpty() && bundle.video.isEmpty() && bundle.album.isEmpty() && bundle.playlist.isEmpty()) {
                        val fallback = simplifyFallbackQuery(cleanQuery)
                        if (!fallback.equals(cleanQuery, ignoreCase = true) && fallback.isNotBlank()) {
                            bundle = fetchBundle(fallback)
                        }
                        if (bundle.song.isEmpty() && bundle.video.isEmpty()) {
                            bundle = fetchBundle("$fallback music")
                        }
                    }

                    val temp = ArrayList<SearchResultType>()
                    if (bundle.artist.size >= 3) {
                        for (i in 0..2) {
                            temp += bundle.artist[i]
                        }
                        temp.addAll(bundle.song)
                        temp.addAll(bundle.video)
                        temp.addAll(bundle.album)
                        temp.addAll(bundle.playlist)
                        temp.addAll(bundle.featuredPlaylist)
                        temp.addAll(bundle.podcast)
                    } else {
                        temp.addAll(bundle.artist)
                        temp.addAll(bundle.song)
                        temp.addAll(bundle.video)
                        temp.addAll(bundle.album)
                        temp.addAll(bundle.playlist)
                        temp.addAll(bundle.featuredPlaylist)
                        temp.addAll(bundle.podcast)
                    }

                    lastQueryByType[SearchType.ALL] = cleanQuery
                    if (bundle.song.isNotEmpty()) lastQueryByType[SearchType.SONGS] = cleanQuery
                    if (bundle.video.isNotEmpty()) lastQueryByType[SearchType.VIDEOS] = cleanQuery
                    if (bundle.album.isNotEmpty()) lastQueryByType[SearchType.ALBUMS] = cleanQuery
                    if (bundle.artist.isNotEmpty()) lastQueryByType[SearchType.ARTISTS] = cleanQuery
                    if (bundle.playlist.isNotEmpty()) lastQueryByType[SearchType.PLAYLISTS] = cleanQuery
                    if (bundle.featuredPlaylist.isNotEmpty()) lastQueryByType[SearchType.FEATURED_PLAYLISTS] = cleanQuery

                    _searchScreenState.update { state ->
                        state.copy(
                            searchType = SearchType.ALL,
                            searchAllResult = temp,
                            searchSongsResult = bundle.song,
                            searchArtistsResult = bundle.artist,
                            searchAlbumsResult = bundle.album,
                            searchPlaylistsResult = bundle.playlist,
                            searchVideosResult = bundle.video,
                            searchFeaturedPlaylistsResult = bundle.featuredPlaylist,
                            searchPodcastsResult = bundle.podcast,
                        )
                    }
                    _searchScreenUIState.value = SearchScreenUIState.Success
                } catch (e: Exception) {
                    e.printStackTrace()
                    _searchScreenUIState.value = SearchScreenUIState.Error
                }
            }
    }

    private data class SearchBundle(
        val song: ArrayList<SongsResult>,
        val video: ArrayList<VideosResult>,
        val album: ArrayList<AlbumsResult>,
        val artist: ArrayList<ArtistsResult>,
        val playlist: ArrayList<PlaylistsResult>,
        val featuredPlaylist: ArrayList<PlaylistsResult>,
        val podcast: ArrayList<PlaylistsResult>,
    )

    fun suggestQuery(query: String) {
        viewModelScope.launch {
            searchRepository.getSuggestQuery(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { suggestData ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    suggestQueries = suggestData.queries,
                                    suggestYTItems = suggestData.recommendedItems,
                                )
                            }
                        }
                    }

                    is Resource.Error -> {
                        // Không cần xử lý lỗi đặc biệt cho gợi ý
                        log("Error fetching suggest queries: ${values.message}", LogLevel.ERROR)
                    }
                }
            }
        }
    }

    fun searchAlbums(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataAlbum(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { albumsList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.ALBUMS,
                                    searchAlbumsResult = albumsList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchFeaturedPlaylist(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataFeaturedPlaylist(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { featuredPlaylistList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.FEATURED_PLAYLISTS,
                                    searchFeaturedPlaylistsResult = featuredPlaylistList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchPodcast(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataPodcast(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { podcastList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.PODCASTS,
                                    searchPodcastsResult = podcastList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchArtists(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataArtist(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { artistsList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.ARTISTS,
                                    searchArtistsResult = artistsList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchPlaylists(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataPlaylist(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { playlistsList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.PLAYLISTS,
                                    searchPlaylistsResult = playlistsList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchVideos(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataVideo(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { videosList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.VIDEOS,
                                    searchVideosResult = videosList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun setSearchType(searchType: SearchType) {
        _searchScreenState.update { state ->
            state.copy(searchType = searchType)
        }
    }

    fun selectSearchType(
        searchType: SearchType,
        query: String,
    ) {
        setSearchType(searchType)
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        val state = _searchScreenState.value
        val currentListEmpty =
            when (searchType) {
                SearchType.ALL -> state.searchAllResult.isEmpty()
                SearchType.SONGS -> state.searchSongsResult.isEmpty()
                SearchType.VIDEOS -> state.searchVideosResult.isEmpty()
                SearchType.ALBUMS -> state.searchAlbumsResult.isEmpty()
                SearchType.ARTISTS -> state.searchArtistsResult.isEmpty()
                SearchType.PLAYLISTS -> state.searchPlaylistsResult.isEmpty()
                SearchType.FEATURED_PLAYLISTS -> state.searchFeaturedPlaylistsResult.isEmpty()
                SearchType.PODCASTS -> state.searchPodcastsResult.isEmpty()
            }
        if (currentListEmpty || lastQueryByType[searchType] != cleanQuery) {
            when (searchType) {
                SearchType.ALL -> searchAll(cleanQuery)
                SearchType.SONGS -> searchSongs(cleanQuery)
                SearchType.VIDEOS -> searchVideos(cleanQuery)
                SearchType.ALBUMS -> searchAlbums(cleanQuery)
                SearchType.ARTISTS -> searchArtists(cleanQuery)
                SearchType.PLAYLISTS -> searchPlaylists(cleanQuery)
                SearchType.FEATURED_PLAYLISTS -> searchFeaturedPlaylist(cleanQuery)
                SearchType.PODCASTS -> searchPodcast(cleanQuery)
            }
        }
    }
}