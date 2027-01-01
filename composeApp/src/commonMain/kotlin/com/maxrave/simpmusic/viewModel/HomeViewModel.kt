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
import com.maxrave.common.SUPPORTED_LANGUAGE
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.blocked.withoutBlocked
import com.maxrave.domain.data.model.home.HomeDataCombine
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.mediaservice.handler.PlaylistType
import com.maxrave.domain.mediaservice.handler.QueueData
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.utils.toTrack
import com.maxrave.simpmusic.ui.screen.onboarding.VORTEX_FAVORITE_ARTISTS_KEY
import com.maxrave.simpmusic.ui.screen.onboarding.VORTEX_FAVORITE_GENRES_KEY
import com.maxrave.simpmusic.ui.screen.onboarding.VORTEX_GENRE_OPTIONS
import com.maxrave.simpmusic.ui.screen.onboarding.VORTEX_REGION_INITIALIZED_KEY
import com.maxrave.simpmusic.ui.screen.onboarding.VortexGenreCatalog
import org.koin.core.component.inject
import com.maxrave.domain.data.model.home.chart.Chart
import com.maxrave.domain.data.model.mood.Mood
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.domain.repository.BlockedContentRepository
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.music_video
import simpmusic.composeapp.generated.resources.new_release
import simpmusic.composeapp.generated.resources.song
import simpmusic.composeapp.generated.resources.view_count
import com.maxrave.domain.manager.NetworkPrefs
import com.maxrave.ktorext.network.AppNetwork
import kotlinx.coroutines.flow.map
import com.maxrave.domain.manager.DataStoreManager.Values.FALSE

class HomeViewModel(
    private val dataStoreManager: DataStoreManager,
    private val homeRepository: HomeRepository,
    private val blockedContentRepository: BlockedContentRepository,
) : BaseViewModel() {
    private val _homeItemList: MutableStateFlow<List<HomeItem>> =
        MutableStateFlow(arrayListOf())
    val homeItemList: StateFlow<List<HomeItem>> = _homeItemList

    private val searchRepository: SearchRepository by inject()
    private val _personalizedPicks = MutableStateFlow<List<SongsResult>>(emptyList())
    val personalizedPicks: StateFlow<List<SongsResult>> = _personalizedPicks

    private val _autoMixSongs = MutableStateFlow<List<SongsResult>>(emptyList())
    val autoMixSongs: StateFlow<List<SongsResult>> = _autoMixSongs

    private val _currentRegionCode = MutableStateFlow(VortexGenreCatalog.DEFAULT_TESTING_REGION_CODE)
    val currentRegionCode: StateFlow<String> = _currentRegionCode

    private val _activeMoodSongs = MutableStateFlow<List<SongsResult>>(emptyList())
    val activeMoodSongs: StateFlow<List<SongsResult>> = _activeMoodSongs

    private var moodSongsJob: Job? = null
    private var autoMixJob: Job? = null

    private var _homeListState = MutableStateFlow<ListState>(ListState.IDLE)
    val homeListState: StateFlow<ListState> = _homeListState

    private var _continuation = MutableStateFlow<String?>(null)
    val continuation: StateFlow<String?> = _continuation

    private val _exploreMoodItem: MutableStateFlow<Mood?> = MutableStateFlow(null)
    val exploreMoodItem: StateFlow<Mood?> = _exploreMoodItem
    private val _accountInfo: MutableStateFlow<Pair<String?, String?>?> = MutableStateFlow(null)
    val accountInfo: StateFlow<Pair<String?, String?>?> = _accountInfo

    private var homeJob: Job? = null

    val showSnackBarErrorState = MutableSharedFlow<String>()

    private val _chart: MutableStateFlow<Chart?> = MutableStateFlow(null)
    val chart: StateFlow<Chart?> = _chart
    private val _newRelease: MutableStateFlow<List<HomeItem>> = MutableStateFlow(arrayListOf())
    val newRelease: StateFlow<List<HomeItem>> = _newRelease
    var regionCodeChart: MutableStateFlow<String?> = MutableStateFlow(null)

    val loading = MutableStateFlow<Boolean>(true)
    val loadingChart = MutableStateFlow<Boolean>(true)
    private var regionCode: String = ""
    private var language: String = ""

    private val _songEntity: MutableStateFlow<SongEntity?> = MutableStateFlow(null)
    val songEntity: StateFlow<SongEntity?> = _songEntity

    private var _params: MutableStateFlow<String?> = MutableStateFlow(null)
    val params: StateFlow<String?> = _params

    // For showing alert that should log in to YouTube
    private val _showLogInAlert: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showLogInAlert: StateFlow<Boolean> = _showLogInAlert

    val dataSyncId =
        dataStoreManager
            .dataSyncId
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _mainHomeThumbnail: MutableStateFlow<String?> = MutableStateFlow(null)
    val mainHomeThumbnail: StateFlow<String?> = _mainHomeThumbnail

    // The page background image YouTube sends with Home, null when it sends none.
    private val _homeBackground: MutableStateFlow<String?> = MutableStateFlow(null)
    val homeBackground: StateFlow<String?> = _homeBackground

    // Downloaded music only: Home shows its own state instead of the feed.
    private val _offlineOnly = MutableStateFlow(false)
    val offlineOnly: StateFlow<Boolean> = _offlineOnly

    fun turnOffOfflineOnly() {
        viewModelScope.launch { dataStoreManager.putString(NetworkPrefs.OFFLINE_ONLY, FALSE) }
    }

    private fun primaryArtistKey(song: SongsResult): String =
        song.artists
            ?.firstOrNull()
            ?.name
            ?.trim()
            ?.lowercase()
            .orEmpty()

    private fun diversifySongs(
        buckets: List<List<SongsResult>>,
        maxPerArtist: Int = 1,
        maxTotal: Int = 16,
    ): List<SongsResult> {
        val seenIds = HashSet<String>()
        val seenTitles = HashSet<String>()
        val artistCounts = HashMap<String, Int>()
        val result = ArrayList<SongsResult>(maxTotal)

        // Round-robin across buckets so one artist or query never dominates consecutive slots.
        val maxLen = buckets.maxOfOrNull { it.size } ?: 0
        for (i in 0 until maxLen) {
            if (result.size >= maxTotal) break
            for (bucket in buckets) {
                if (result.size >= maxTotal) break
                val song = bucket.getOrNull(i) ?: continue
                if (song.videoId.isEmpty() || !seenIds.add(song.videoId)) continue
                val normTitle = song.title?.trim()?.lowercase().orEmpty()
                if (normTitle.isNotEmpty() && !seenTitles.add(normTitle)) continue
                val artistKey = primaryArtistKey(song)
                if (artistKey.isNotEmpty()) {
                    val count = artistCounts[artistKey] ?: 0
                    if (count >= maxPerArtist) continue
                    artistCounts[artistKey] = count + 1
                }
                result.add(song)
            }
        }
        return result
    }

    private fun diversifyHomeShelves(
        shelves: List<HomeItem>,
        maxPerArtistPerShelf: Int = 2,
    ): List<HomeItem> =
        shelves.mapNotNull { shelf ->
            val seenIds = HashSet<String>()
            val artistCounts = HashMap<String, Int>()
            val diverseContents =
                shelf.contents.mapNotNull { content ->
                    if (content == null) return@mapNotNull null
                    val id = content.videoId ?: content.browseId ?: content.playlistId ?: content.title
                    if (id.isEmpty() || !seenIds.add(id)) return@mapNotNull null
                    val artistKey =
                        content.artists
                            ?.firstOrNull()
                            ?.name
                            ?.trim()
                            ?.lowercase()
                            .orEmpty()
                    if (artistKey.isNotEmpty()) {
                        val count = artistCounts[artistKey] ?: 0
                        if (count >= maxPerArtistPerShelf) return@mapNotNull null
                        artistCounts[artistKey] = count + 1
                    }
                    content
                }
            if (diverseContents.isEmpty()) null else shelf.copy(contents = diverseContents)
        }

    private fun moodSearchQueriesFor(
        params: String,
        isSpanish: Boolean,
    ): List<String> =
        when (params) {
            HOME_PARAMS_RELAX ->
                if (isSpanish) listOf("música relax chill acústica", "playlist relajante calma")
                else listOf("relax chill acoustic music", "calm relaxing playlist")

            HOME_PARAMS_SLEEP ->
                if (isSpanish) listOf("música para dormir profundamente", "sonidos relajantes dormir piano suave")
                else listOf("deep sleep ambient music", "peaceful sleep piano instrumental")

            HOME_PARAMS_ENERGIZE ->
                if (isSpanish) listOf("música energía motivación éxitos", "hits animados buen ritmo")
                else listOf("energetic upbeat hits mix", "feel good energy music")

            HOME_PARAMS_SAD ->
                if (isSpanish) listOf("baladas tristes desamor", "canciones melancólicas acústicas")
                else listOf("sad emotional ballads", "melancholic acoustic songs")

            HOME_PARAMS_ROMANCE ->
                if (isSpanish) listOf("música romántica amor baladas", "canciones románticas clásicos")
                else listOf("romantic love songs", "slow romance ballads")

            HOME_PARAMS_FEEL_GOOD ->
                if (isSpanish) listOf("música alegre buen humor", "éxitos felices positivos")
                else listOf("feel good happy hits", "uplifting positive songs")

            HOME_PARAMS_WORKOUT ->
                if (isSpanish) listOf("música gimnasio entrenar cardio", "workout energía motivación")
                else listOf("workout gym cardio mix", "high energy training hits")

            HOME_PARAMS_PARTY ->
                if (isSpanish) listOf("música fiesta baile éxitos", "party mix latino electrónica")
                else listOf("party dance club hits", "weekend party mix")

            HOME_PARAMS_COMMUTE ->
                if (isSpanish) listOf("música viaje carretera éxitos", "canciones para manejar")
                else listOf("road trip driving hits", "commute music mix")

            HOME_PARAMS_FOCUS ->
                if (isSpanish) listOf("música concentración estudiar instrumental", "lo-fi beats estudiar")
                else listOf("focus study instrumental", "lo-fi beats concentration")

            else -> emptyList()
        }

    private fun loadMoodSongs(params: String?) {
        moodSongsJob?.cancel()
        if (params.isNullOrBlank()) {
            _activeMoodSongs.value = emptyList()
            return
        }
        _activeMoodSongs.value = emptyList()
        moodSongsJob =
            viewModelScope.launch {
                val lang =
                    dataStoreManager.getString(SELECTED_LANGUAGE).first()
                        ?: "es-ES"
                val isSpanish = lang.startsWith("es", ignoreCase = true)
                val queries = moodSearchQueriesFor(params, isSpanish)
                if (queries.isEmpty()) return@launch
                val buckets = mutableListOf<List<SongsResult>>()
                for (q in queries) {
                    runCatching {
                        val res = searchRepository.getSearchDataSong(q).first { it !is Resource.Error || it.data != null }
                        if (res is Resource.Success) {
                            res.data?.take(12)?.let { buckets.add(it) }
                        }
                    }
                }
                val diverse = diversifySongs(buckets, maxPerArtist = 1, maxTotal = 16)
                _activeMoodSongs.value =
                    if (diverse.size >= 6) diverse else diversifySongs(buckets, maxPerArtist = 2, maxTotal = 16)
            }
    }

    private suspend fun loadPersonalizedPicks(
        genres: List<String>,
        artists: List<String>,
    ) {
        if (genres.isEmpty() && artists.isEmpty()) {
            _personalizedPicks.value = emptyList()
            return
        }
        val lang =
            dataStoreManager.getString(SELECTED_LANGUAGE).first()
                ?: "es-ES"
        val isSpanish = lang.startsWith("es", ignoreCase = true)
        val genreTerms =
            genres.mapNotNull { id ->
                VORTEX_GENRE_OPTIONS.firstOrNull { it.id == id }?.queryTerm
            }
        // Use onboarding selections as discovery seeds (similar artists, mixes, genre hits)
        // instead of locking recommendations onto the same 1-3 artists.
        val discoveryQueries = buildList {
            genreTerms.take(3).forEach { term ->
                add(if (isSpanish) "$term éxitos mix" else "$term hits mix")
            }
            artists.take(2).forEach { artist ->
                add(if (isSpanish) "artistas similares a $artist mix" else "artists like $artist radio mix")
            }
        }.distinct().take(4)

        val buckets = mutableListOf<List<SongsResult>>()
        for (q in discoveryQueries) {
            runCatching {
                val res = searchRepository.getSearchDataSong(q).first { it !is Resource.Error || it.data != null }
                if (res is Resource.Success) {
                    res.data?.take(10)?.let { buckets.add(it) }
                }
            }
        }
        val strictDiverse = diversifySongs(buckets, maxPerArtist = 1, maxTotal = 15)
        _personalizedPicks.value =
            if (strictDiverse.size >= 6) strictDiverse else diversifySongs(buckets, maxPerArtist = 2, maxTotal = 15)
        loadAutoMixes(genres, artists)
    }

    private fun loadAutoMixes(
        genres: List<String>,
        artists: List<String>,
    ) {
        autoMixJob?.cancel()
        autoMixJob =
            viewModelScope.launch {
                val lang = dataStoreManager.getString(SELECTED_LANGUAGE).first() ?: "es-ES"
                val isSpanish = lang.startsWith("es", ignoreCase = true)
                val regionalTop = VortexGenreCatalog.orderedGenres(_currentRegionCode.value).take(3)
                val userGenreTerms =
                    genres.mapNotNull { id ->
                        VORTEX_GENRE_OPTIONS.firstOrNull { it.id == id }?.queryTerm
                    }
                val mixQueries =
                    buildList {
                        regionalTop.forEach { add(it.queryFor(isSpanish)) }
                        userGenreTerms.take(2).forEach { add(if (isSpanish) "$it mix variado" else "$it discovery mix") }
                        artists.take(1).forEach { add(if (isSpanish) "radio parecida a $it" else "radio similar to $it") }
                    }.distinct().take(4)

                val buckets = mutableListOf<List<SongsResult>>()
                for (q in mixQueries) {
                    runCatching {
                        val res = searchRepository.getSearchDataSong(q).first { it !is Resource.Error || it.data != null }
                        if (res is Resource.Success) {
                            res.data?.take(8)?.let { buckets.add(it) }
                        }
                    }
                }
                val diverse = diversifySongs(buckets, maxPerArtist = 1, maxTotal = 10)
                _autoMixSongs.value =
                    if (diverse.size >= 5) diverse else diversifySongs(buckets, maxPerArtist = 2, maxTotal = 10)
            }
    }

    fun playPersonalizedSong(
        song: SongsResult,
        playlistTitle: String,
    ) {
        val track = song.toTrack()
        setQueueData(
            QueueData.Data(
                listTracks = arrayListOf(track),
                firstPlayedTrack = track,
                playlistId = "RDAMVM${track.videoId}",
                playlistName = playlistTitle,
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(track, type = com.maxrave.common.Config.SONG_CLICK)
    }

    init {
        homeJob = Job()
        viewModelScope.launch {
            if (dataStoreManager.getString(VORTEX_REGION_INITIALIZED_KEY).first() != "true") {
                val currentLoc = dataStoreManager.location.first()
                if (currentLoc.isBlank() || currentLoc.equals("VN", ignoreCase = true)) {
                    val deviceRegion =
                        runCatching {
                            androidx.compose.ui.text.intl.Locale.current.region.uppercase()
                        }.getOrNull().orEmpty()
                    val defaultRegion =
                        if (deviceRegion.length == 2 && deviceRegion != "VN") {
                            deviceRegion
                        } else {
                            "ES"
                        }
                    dataStoreManager.setLocation(defaultRegion)
                    dataStoreManager.setChartKey(defaultRegion)
                }
                dataStoreManager.putString(VORTEX_REGION_INITIALIZED_KEY, "true")
            }
        }
        viewModelScope.launch {
            combine(
                dataStoreManager.getString(VORTEX_FAVORITE_GENRES_KEY),
                dataStoreManager.getString(VORTEX_FAVORITE_ARTISTS_KEY),
            ) { genresRaw, artistsRaw ->
                val genres = genresRaw?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
                val artists = artistsRaw?.split("|")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
                genres to artists
            }.distinctUntilChanged().collect { (genres, artists) ->
                if (genres.isEmpty() && artists.isEmpty()) {
                    _personalizedPicks.value = emptyList()
                    loadAutoMixes(emptyList(), emptyList())
                } else {
                    loadPersonalizedPicks(genres, artists)
                }
            }
        }
        viewModelScope.launch {
            dataStoreManager.getString(NetworkPrefs.OFFLINE_ONLY).map { it == TRUE }.distinctUntilChanged().collect { on ->
                val wasOn = _offlineOnly.value
                _offlineOnly.value = on
                if (wasOn && !on) {
                    // The network gate opens when AppNetwork hears of it, which can be a moment after this.
                    AppNetwork.settings.first { !it.offlineOnly }
                    getHomeItemList(params.value)
                }
            }
        }
        // A page arrives without what was blocked before it; this takes out what is blocked while it is up.
        viewModelScope.launch {
            blockedContentRepository.blocked.collect { blocked ->
                _homeItemList.update { it.withoutBlocked(blocked) }
                _newRelease.update { it.withoutBlocked(blocked) }
            }
        }
        viewModelScope.launch {
            regionCodeChart.value = dataStoreManager.chartKey.first()
            exploreChart(regionCodeChart.value ?: "ZZ")
            language = dataStoreManager.getString(SELECTED_LANGUAGE).first()
                ?: SUPPORTED_LANGUAGE.codes.first()
            //  refresh when region change
            val job1 =
                launch {
                    dataStoreManager.location.distinctUntilChanged().collect {
                        regionCode = it
                        if (it.isNotBlank() && !it.equals("VN", ignoreCase = true)) {
                            _currentRegionCode.value = it.uppercase()
                        }
                        getHomeItemList(params.value)
                    }
                }
            //  refresh when language change
            val job2 =
                launch {
                    dataStoreManager.language.distinctUntilChanged().collect {
                        language = it
                        getHomeItemList(params.value)
                    }
                }
            val job3 =
                launch {
                    dataStoreManager.cookie.distinctUntilChanged().collect {
                        getHomeItemList(params.value)
                        _accountInfo.emit(
                            Pair(
                                dataStoreManager.getString("AccountName").first(),
                                dataStoreManager.getString("AccountThumbUrl").first(),
                            ),
                        )
                    }
                }
            val job4 =
                launch {
                    params.collectLatest {
                        getHomeItemList(it)
                    }
                }
            val job5 =
                launch {
                    dataStoreManager
                        .cookie
                        .distinctUntilChanged()
                        .collectLatest {
                            if (it.isNotEmpty()) {
                                Logger.w(tag, "Cookie changed, refreshing home")
                                loading.value = true
                                delay(1000) // To wait for the cookie to be saved properly
                                getHomeItemList(params.value)
                            }
                        }
                }
            val job6 =
                launch {
                    homeItemList.collectLatest { list ->
                        _mainHomeThumbnail.value =
                            list
                                .firstOrNull()
                                ?.contents
                                ?.firstOrNull()
                                ?.thumbnails
                                ?.lastOrNull()
                                ?.url
                    }
                }
            job1.join()
            job2.join()
            job3.join()
            job4.join()
            job5.join()
            job6.join()
        }
    }

    fun doneShowLogInAlert(neverShowAgain: Boolean = false) {
        viewModelScope.launch {
            _showLogInAlert.update { false }
            if (neverShowAgain) {
                dataStoreManager.setShouldShowLogInRequiredAlert(false)
            }
        }
    }

    fun getHomeItemList(params: String? = null) {
        loading.value = true
        _homeListState.value = ListState.LOADING
        // Clear previous vertical items immediately so switching moods never shows stale content.
        _homeItemList.value = emptyList()
        _continuation.value = null
        loadMoodSongs(params)
        language =
            runBlocking {
                dataStoreManager.getString(SELECTED_LANGUAGE).first()
                    ?: "es-ES"
            }
        regionCode = runBlocking { dataStoreManager.location.first() }
        homeJob?.cancel()
        homeJob =
            viewModelScope.launch {
                combine(
                    homeRepository.getHomeData(
                        params,
                        getString(Res.string.view_count),
                        getString(Res.string.song),
                    ),
                    homeRepository.getMoodAndMomentsData(),
                    homeRepository.getChartData(dataStoreManager.chartKey.first()),
                    homeRepository.getNewRelease(
                        getString(Res.string.new_release),
                        getString(Res.string.music_video),
                    ),
                ) { home, exploreMood, exploreChart, newRelease ->
                    HomeDataCombine(home, exploreMood, exploreChart, newRelease)
                }.collect { result ->
                    val home = result.home
                    Logger.d("home size", "${home.data?.second?.size}")
                    val exploreMoodItem = result.mood
                    val chart = result.chart
                    val newRelease = result.newRelease
                    when (home) {
                        is Resource.Success -> {
                            _continuation.value = home.data?.first
                            _homeItemList.value = diversifyHomeShelves(home.data?.second ?: listOf())
                            _homeBackground.value = home.data?.third
                        }

                        else -> {
                            _continuation.value = null
                            _homeItemList.value = listOf()
                        }
                    }
                    if (continuation.value.isNullOrEmpty()) {
                        _homeListState.value = ListState.PAGINATION_EXHAUST
                    } else {
                        _homeListState.value = ListState.IDLE
                    }
                    when (chart) {
                        is Resource.Success -> {
                            _chart.value = chart.data
                        }

                        else -> {
                            _chart.value = null
                        }
                    }
                    when (newRelease) {
                        is Resource.Success -> {
                            _newRelease.value = newRelease.data ?: arrayListOf()
                        }

                        else -> {
                            _newRelease.value = arrayListOf()
                        }
                    }
                    when (exploreMoodItem) {
                        is Resource.Success -> {
                            _exploreMoodItem.value = exploreMoodItem.data
                        }

                        else -> {
                            _exploreMoodItem.value = null
                        }
                    }
                    regionCodeChart.value = dataStoreManager.chartKey.first()
                    Logger.d("HomeViewModel", "getHomeItemList: $result")
                    dataStoreManager.cookie.first().let {
                        if (it != "") {
                            _accountInfo.emit(
                                Pair(
                                    dataStoreManager.getString("AccountName").first(),
                                    dataStoreManager.getString("AccountThumbUrl").first(),
                                ),
                            )
                        }
                    }
                    when {
                        home is Resource.Error -> home.message
                        exploreMoodItem is Resource.Error -> exploreMoodItem.message
                        chart is Resource.Error -> chart.message
                        else -> null
                    }?.let {
                        showSnackBarErrorState.emit(it)
                        Logger.w("Error", "getHomeItemList: ${home.message}")
                        Logger.w("Error", "getHomeItemList: ${exploreMoodItem.message}")
                        Logger.w("Error", "getHomeItemList: ${chart.message}")
                    }
                    loading.value = false
                }
            }
    }

    /** A shelf's "Play all": YouTube's own finite queue of that shelf's songs. */
    fun playAll(item: HomeItem) {
        item.playAllEndpoint?.let { playFromEndpoint(it, item.title) }
    }

    fun getContinueHomeItem(continuation: String?) {
        viewModelScope.launch {
            if (continuation.isNullOrEmpty()) {
                _homeListState.value = ListState.PAGINATION_EXHAUST
                return@launch
            } else {
                log("Get more home item with continuation: $continuation")
                _homeListState.value = ListState.PAGINATING
                homeRepository
                    .getHomeDataContinue(
                        continuation,
                        getString(Res.string.view_count),
                        getString(Res.string.song),
                    ).collect { home ->
                        when (home) {
                            is Resource.Success -> {
                                _continuation.value = home.data?.first
                                val newItems = diversifyHomeShelves(home.data?.second ?: listOf())
                                _homeItemList.update { it + newItems }
                                if (home.data?.first.isNullOrEmpty()) {
                                    _homeListState.value = ListState.PAGINATION_EXHAUST
                                } else {
                                    _homeListState.value = ListState.IDLE
                                }
                            }

                            is Resource.Error -> {
                                _continuation.value = null
                                Logger.w(tag, "getContinueHomeItem: ${home.message}")
                                showSnackBarErrorState.emit(home.message ?: "Unknown error")
                                _homeListState.value = ListState.PAGINATION_EXHAUST
                            }
                        }
                    }
            }
        }
    }

    fun exploreChart(region: String) {
        viewModelScope.launch {
            loadingChart.value = true
            homeRepository
                .getChartData(
                    region,
                ).collect { values ->
                    regionCodeChart.value = region
                    dataStoreManager.setChartKey(region)
                    when (values) {
                        is Resource.Success -> {
                            _chart.value = values.data
                        }

                        else -> {
                            _chart.value = null
                        }
                    }
                    loadingChart.value = false
                }
        }
    }

    fun setParams(params: String?) {
        _params.value = params
    }

    override fun onCleared() {
        super.onCleared()
        homeJob?.cancel()
        moodSongsJob?.cancel()
        autoMixJob?.cancel()
    }

    companion object {
        // Home params
        const val HOME_PARAMS_RELAX = "ggM8SgQIBxADSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_SLEEP = "ggM8SgQIBxABSgQIBRADSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_ENERGIZE = "ggM8SgQIBxABSgQIBRABSgQICRADSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_SAD = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChADSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_ROMANCE = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRADSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_FEEL_GOOD = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBADSgQIBBABSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_WORKOUT = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBADSgQIDhABSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_PARTY = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhADSgQIAxABSgQIBhAB"
        const val HOME_PARAMS_COMMUTE = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxADSgQIBhAB"
        const val HOME_PARAMS_FOCUS = "ggM8SgQIBxABSgQIBRABSgQICRABSgQIChABSgQIDRABSgQICBABSgQIBBABSgQIDhABSgQIAxABSgQIBhAD"
    }
}