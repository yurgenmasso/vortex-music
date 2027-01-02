/*
 * Vortex Music — Settings Screen (v1.4.0)
 * Organized into 7 clean category blocks with dedicated submenus.
 */

package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.LocalPlatformContext
import com.maxrave.common.SUPPORTED_LANGUAGE
import com.maxrave.domain.extension.now
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.simpmusic.expect.ui.DesktopMiniPlayerClearance
import com.maxrave.simpmusic.expect.ui.PlatformBackHandler
import com.maxrave.simpmusic.expect.ui.VerticalScrollBar
import com.maxrave.simpmusic.expect.ui.rememberVortexLocationController
import com.maxrave.simpmusic.extension.barBlurStyle
import com.maxrave.simpmusic.extension.bytesToMB
import com.maxrave.simpmusic.extension.titleMarquee
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.RippleIconButton
import com.maxrave.simpmusic.ui.component.SettingGroup
import com.maxrave.simpmusic.ui.component.SettingItem
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.DownloadForOfflineOutlined
import com.maxrave.simpmusic.ui.icon.Error
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.Info
import com.maxrave.simpmusic.ui.icon.KeyboardArrowRight
import com.maxrave.simpmusic.ui.icon.MusicNote
import com.maxrave.simpmusic.ui.icon.Palette
import com.maxrave.simpmusic.ui.icon.Person
import com.maxrave.simpmusic.ui.icon.PlayCircle
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.CreditDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.MediaQualityDestination
import com.maxrave.simpmusic.ui.screen.home.modes.LocalVortexViewMode
import com.maxrave.simpmusic.ui.screen.home.modes.VortexViewModeSelector
import com.maxrave.simpmusic.ui.screen.onboarding.MusicTasteOnboardingScreen
import com.maxrave.simpmusic.ui.screen.onboarding.VortexLocalePolicy
import com.maxrave.simpmusic.ui.screen.player.VortexEqualizerSheet
import com.maxrave.simpmusic.ui.theme.VORTEX_THEME_TONE_DEFAULT
import com.maxrave.simpmusic.ui.theme.VortexTheme
import com.maxrave.simpmusic.ui.theme.VortexThemeSelector
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.utils.VersionManager
import com.maxrave.simpmusic.viewModel.BlockedContentViewModel
import com.maxrave.simpmusic.viewModel.LyricsSourcesViewModel
import com.maxrave.simpmusic.viewModel.SettingAlertState
import com.maxrave.simpmusic.viewModel.SettingBasicAlertState
import com.maxrave.simpmusic.viewModel.SettingsViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.ChipColors
import com.mikepenz.aboutlibraries.ui.compose.LibraryDefaults
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.m3.libraryColors
import com.mikepenz.aboutlibraries.ui.compose.produceLibraries
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.app_icon
import simpmusic.composeapp.generated.resources.app_name
import simpmusic.composeapp.generated.resources.auto_download_liked_songs
import simpmusic.composeapp.generated.resources.auto_download_liked_songs_description
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.change
import simpmusic.composeapp.generated.resources.change_language_warning
import simpmusic.composeapp.generated.resources.clear
import simpmusic.composeapp.generated.resources.clear_downloaded_cache
import simpmusic.composeapp.generated.resources.clear_player_cache
import simpmusic.composeapp.generated.resources.clear_thumbnail_cache
import simpmusic.composeapp.generated.resources.downloaded_cache
import simpmusic.composeapp.generated.resources.eq_enable
import simpmusic.composeapp.generated.resources.kill_service_on_exit
import simpmusic.composeapp.generated.resources.eq_enable
import simpmusic.composeapp.generated.resources.kill_service_on_exit_description
import simpmusic.composeapp.generated.resources.language
import simpmusic.composeapp.generated.resources.media_quality
import simpmusic.composeapp.generated.resources.music_preferences_title
import simpmusic.composeapp.generated.resources.music_preferences_subtitle
import simpmusic.composeapp.generated.resources.normalize_volume
import simpmusic.composeapp.generated.resources.normalize_volume_description
import simpmusic.composeapp.generated.resources.offline_only
import simpmusic.composeapp.generated.resources.offline_only_description
import simpmusic.composeapp.generated.resources.player_cache
import simpmusic.composeapp.generated.resources.save_last_played
import simpmusic.composeapp.generated.resources.save_last_played_track_and_queue
import simpmusic.composeapp.generated.resources.select_all
import simpmusic.composeapp.generated.resources.settings
import simpmusic.composeapp.generated.resources.settings_cat_about
import simpmusic.composeapp.generated.resources.settings_cat_about_sub
import simpmusic.composeapp.generated.resources.settings_cat_appearance
import simpmusic.composeapp.generated.resources.settings_cat_appearance_sub
import simpmusic.composeapp.generated.resources.settings_cat_language_taste
import simpmusic.composeapp.generated.resources.settings_cat_language_taste_sub
import simpmusic.composeapp.generated.resources.settings_cat_sound_studio_unified
import simpmusic.composeapp.generated.resources.settings_cat_sound_studio_unified_sub
import simpmusic.composeapp.generated.resources.settings_sound_eq_open
import simpmusic.composeapp.generated.resources.settings_sound_eq_open_sub
import simpmusic.composeapp.generated.resources.settings_sound_eq_section
import simpmusic.composeapp.generated.resources.settings_sound_playback_section
import simpmusic.composeapp.generated.resources.settings_cat_storage
import simpmusic.composeapp.generated.resources.settings_cat_storage_sub
import simpmusic.composeapp.generated.resources.skip_silent
import simpmusic.composeapp.generated.resources.skip_silent_description
import simpmusic.composeapp.generated.resources.sleep_timer_active_format
import simpmusic.composeapp.generated.resources.sleep_timer_minutes_format
import simpmusic.composeapp.generated.resources.sleep_timer_off
import simpmusic.composeapp.generated.resources.sleep_timer_stop
import simpmusic.composeapp.generated.resources.sleep_timer_title
import simpmusic.composeapp.generated.resources.sleep_timer_title_active
import simpmusic.composeapp.generated.resources.third_party_libraries
import simpmusic.composeapp.generated.resources.thumbnail_cache
import simpmusic.composeapp.generated.resources.unselect_all
import simpmusic.composeapp.generated.resources.version
import simpmusic.composeapp.generated.resources.version_format
import simpmusic.composeapp.generated.resources.vortex_about_copyright
import simpmusic.composeapp.generated.resources.vortex_about_description
import simpmusic.composeapp.generated.resources.vortex_about_headquarters
import simpmusic.composeapp.generated.resources.vortex_about_licenses_sub
import simpmusic.composeapp.generated.resources.vortex_about_presence
import simpmusic.composeapp.generated.resources.vortex_account
import simpmusic.composeapp.generated.resources.vortex_account_coming_soon
import simpmusic.composeapp.generated.resources.vortex_core_logo
import simpmusic.composeapp.generated.resources.vortex_footer_version
import simpmusic.composeapp.generated.resources.vortex_location_activate_action
import simpmusic.composeapp.generated.resources.vortex_location_country_setting
import simpmusic.composeapp.generated.resources.vortex_location_not_active
import simpmusic.composeapp.generated.resources.vortex_media_quality_sub
import simpmusic.composeapp.generated.resources.vortex_news_notifications_section
import simpmusic.composeapp.generated.resources.vortex_news_notifications_subtitle
import simpmusic.composeapp.generated.resources.vortex_news_notifications_title
import simpmusic.composeapp.generated.resources.warning

private enum class SettingsSection {
    HUB,
    APPEARANCE,
    SOUND_STUDIO,
    LANGUAGE_TASTE,
    STORAGE,
    ABOUT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: SettingsViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
    @Suppress("UNUSED_PARAMETER") lyricsSourcesViewModel: LyricsSourcesViewModel = koinViewModel(),
    @Suppress("UNUSED_PARAMETER") blockedContentViewModel: BlockedContentViewModel = koinViewModel(),
) {
    val platformContext = LocalPlatformContext.current
    val hazeState = rememberHazeState()
    val listState = rememberLazyListState()

    var activeSection by rememberSaveable { mutableStateOf(SettingsSection.HUB) }
    var showSoundStudio by remember { mutableStateOf(false) }
    var showMusicPreferencesDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showThirdPartyLibraries by remember { mutableStateOf(false) }

    // Reactive state
    val currentVortexTheme by sharedViewModel.getVortexTheme().collectAsStateWithLifecycle(initialValue = VortexTheme.DARK)
    val currentVortexTone by sharedViewModel.getVortexThemeTone().collectAsStateWithLifecycle(initialValue = VORTEX_THEME_TONE_DEFAULT)
    val currentViewMode = LocalVortexViewMode.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val normalizeVolume by viewModel.normalizeVolume.collectAsStateWithLifecycle()
    val skipSilent by viewModel.skipSilent.collectAsStateWithLifecycle()
    val savedPlaybackState by viewModel.savedPlaybackState.collectAsStateWithLifecycle()
    val killServiceOnExit by viewModel.killServiceOnExit.collectAsStateWithLifecycle()
    val offlineOnly by viewModel.offlineOnly.collectAsStateWithLifecycle()
    val autoDownloadLikedSongs by viewModel.autoDownloadLikedSongs.collectAsStateWithLifecycle()
    val playerCache by viewModel.cacheSize.collectAsStateWithLifecycle()
    val downloadedCache by viewModel.downloadedCacheSize.collectAsStateWithLifecycle()
    val thumbnailCache by viewModel.thumbCacheSize.collectAsStateWithLifecycle()
    val equalizerEnabled by viewModel.equalizerEnabled.collectAsStateWithLifecycle()
    val sleepTimerState by sharedViewModel.sleepTimerState.collectAsStateWithLifecycle()
    val savedFavoriteGenres by sharedViewModel.getFavoriteGenres().collectAsStateWithLifecycle(initialValue = emptyList())
    val savedFavoriteArtists by sharedViewModel.getFavoriteArtists().collectAsStateWithLifecycle(initialValue = emptyList())
    val detectedCountryCode by sharedViewModel.getDetectedCountryCode().collectAsStateWithLifecycle(initialValue = null)
    val locationController =
        rememberVortexLocationController { country ->
            sharedViewModel.setDetectedCountryCode(country)
        }

    LaunchedEffect(Unit) {
        viewModel.getLanguage()
        viewModel.getEqualizer()
        viewModel.getNormalizeVolume()
        viewModel.getSkipSilent()
        viewModel.getSavedPlaybackState()
        viewModel.getKillServiceOnExit()
        viewModel.getOfflineOnly()
        viewModel.getAutoDownloadLikedSongs()
        viewModel.getPlayerCacheSize()
        viewModel.getDownloadedCacheSize()
        viewModel.getThumbCacheSize(platformContext)
    }

    PlatformBackHandler(enabled = activeSection != SettingsSection.HUB) {
        activeSection = SettingsSection.HUB
    }

    val topBarTitle =
        when (activeSection) {
            SettingsSection.HUB -> stringResource(Res.string.settings)
            SettingsSection.APPEARANCE -> stringResource(Res.string.settings_cat_appearance)
            SettingsSection.SOUND_STUDIO -> stringResource(Res.string.settings_cat_sound_studio_unified)
            SettingsSection.LANGUAGE_TASTE -> stringResource(Res.string.settings_cat_language_taste)
            SettingsSection.STORAGE -> stringResource(Res.string.settings_cat_storage)
            SettingsSection.ABOUT -> stringResource(Res.string.settings_cat_about)
        }

    val onTopBarBack: () -> Unit = {
        if (activeSection == SettingsSection.HUB) {
            navController.navigateUp()
        } else {
            activeSection = SettingsSection.HUB
        }
    }

    val vortexNewsNotificationsEnabled by sharedViewModel.getVortexNewsNotificationsEnabled().collectAsStateWithLifecycle(initialValue = true)
    val footerText = stringResource(Res.string.vortex_footer_version, now().year.toString(), VersionManager.getVersionName())
    val settingBarTint = MaterialTheme.colorScheme.background

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = activeSection,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "vortex_settings_section",
        ) { section ->
            val sectionListState = rememberLazyListState()
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    state = sectionListState,
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 860.dp)
                            .hazeSource(hazeState),
                    contentPadding =
                        PaddingValues(
                            top = innerPadding.calculateTopPadding() + 72.dp,
                            bottom = innerPadding.calculateBottomPadding() + 24.dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (section) {
                        SettingsSection.HUB -> {
                            item(key = "cat_appearance") {
                                VortexSettingsCategoryCard(
                                    icon = SimpIcons.Palette,
                                    title = stringResource(Res.string.settings_cat_appearance),
                                    subtitle = stringResource(Res.string.settings_cat_appearance_sub),
                                    onClick = { activeSection = SettingsSection.APPEARANCE },
                                )
                            }
                            item(key = "cat_sound_studio") {
                                VortexSettingsCategoryCard(
                                    icon = SimpIcons.GraphicEq,
                                    title = stringResource(Res.string.settings_cat_sound_studio_unified),
                                    subtitle = stringResource(Res.string.settings_cat_sound_studio_unified_sub),
                                    onClick = { activeSection = SettingsSection.SOUND_STUDIO },
                                )
                            }
                            item(key = "cat_language_taste") {
                                VortexSettingsCategoryCard(
                                    icon = SimpIcons.MusicNote,
                                    title = stringResource(Res.string.settings_cat_language_taste),
                                    subtitle = stringResource(Res.string.settings_cat_language_taste_sub),
                                    onClick = { activeSection = SettingsSection.LANGUAGE_TASTE },
                                )
                            }
                            item(key = "cat_storage") {
                                VortexSettingsCategoryCard(
                                    icon = SimpIcons.DownloadForOfflineOutlined,
                                    title = stringResource(Res.string.settings_cat_storage),
                                    subtitle = stringResource(Res.string.settings_cat_storage_sub),
                                    onClick = { activeSection = SettingsSection.STORAGE },
                                )
                            }
                            item(key = "cat_account") {
                                VortexSettingsCategoryCard(
                                    icon = SimpIcons.Person,
                                    title = stringResource(Res.string.vortex_account),
                                    subtitle = stringResource(Res.string.vortex_account_coming_soon),
                                    showChevron = false,
                                    enabled = false,
                                    onClick = {},
                                )
                            }
                            item(key = "cat_vortex_news_notifications") {
                                SettingGroup(title = stringResource(Res.string.vortex_news_notifications_section)) {
                                    SettingItem(
                                        title = stringResource(Res.string.vortex_news_notifications_title),
                                        subtitle = stringResource(Res.string.vortex_news_notifications_subtitle),
                                        switch =
                                            vortexNewsNotificationsEnabled to { enabled ->
                                                sharedViewModel.setVortexNewsNotificationsEnabled(enabled)
                                            },
                                    )
                                }
                            }
                            item(key = "cat_about") {
                                VortexSettingsCategoryCard(
                                    icon = SimpIcons.Info,
                                    title = stringResource(Res.string.settings_cat_about),
                                    subtitle = stringResource(Res.string.settings_cat_about_sub),
                                    onClick = { activeSection = SettingsSection.ABOUT },
                                )
                            }
                            item(key = "hub_footer") {
                                Text(
                                    text = footerText,
                                    style = typo().labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(top = 18.dp, bottom = 8.dp),
                                )
                            }
                        }

                        SettingsSection.APPEARANCE -> {
                            item(key = "view_mode_card") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    VortexViewModeSelector(
                                        selectedMode = currentViewMode,
                                        onSelectMode = { sharedViewModel.setVortexViewMode(it) },
                                    )
                                }
                            }
                            item(key = "theme_card") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    VortexThemeSelector(
                                        selectedTheme = currentVortexTheme,
                                        onSelectTheme = { sharedViewModel.setVortexTheme(it) },
                                        selectedTone = currentVortexTone,
                                        onSelectTone = { sharedViewModel.setVortexThemeTone(it) },
                                    )
                                }
                            }
                        }

                        SettingsSection.SOUND_STUDIO -> {
                            item(key = "sound_eq_group") {
                                SettingGroup(title = stringResource(Res.string.settings_sound_eq_section)) {
                                    SettingItem(
                                        title = stringResource(Res.string.eq_enable),
                                        subtitle = stringResource(Res.string.settings_sound_eq_open_sub),
                                        switch = equalizerEnabled to { viewModel.setEqualizerEnabled(it) },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.settings_sound_eq_open),
                                        subtitle = stringResource(Res.string.settings_sound_eq_open_sub),
                                        onClick = { showSoundStudio = true },
                                    )
                                }
                            }
                            item(key = "playback_group") {
                                SettingGroup(title = stringResource(Res.string.settings_sound_playback_section)) {
                                    SettingItem(
                                        title = stringResource(Res.string.media_quality),
                                        subtitle = stringResource(Res.string.vortex_media_quality_sub),
                                        onClick = { navController.navigate(MediaQualityDestination) },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.normalize_volume),
                                        subtitle = stringResource(Res.string.normalize_volume_description),
                                        switch = (normalizeVolume == TRUE) to { viewModel.setNormalizeVolume(it) },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.skip_silent),
                                        subtitle = stringResource(Res.string.skip_silent_description),
                                        switch = (skipSilent == TRUE) to { viewModel.setSkipSilent(it) },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.save_last_played),
                                        subtitle = stringResource(Res.string.save_last_played_track_and_queue),
                                        switch = (savedPlaybackState == TRUE) to { viewModel.setSavedPlaybackState(it) },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.kill_service_on_exit),
                                        subtitle = stringResource(Res.string.kill_service_on_exit_description),
                                        switch = (killServiceOnExit == TRUE) to { viewModel.setKillServiceOnExit(it) },
                                    )
                                    val timerTitle =
                                        if (sleepTimerState.timeRemaining > 0) {
                                            stringResource(Res.string.sleep_timer_title_active, sleepTimerState.timeRemaining)
                                        } else {
                                            stringResource(Res.string.sleep_timer_title)
                                        }
                                    val timerSubtitle =
                                        if (sleepTimerState.timeRemaining > 0) {
                                            stringResource(Res.string.sleep_timer_active_format, sleepTimerState.timeRemaining)
                                        } else {
                                            stringResource(Res.string.sleep_timer_off)
                                        }
                                    SettingItem(
                                        title = timerTitle,
                                        subtitle = timerSubtitle,
                                        onClick = { showSleepTimerDialog = true },
                                    )
                                }
                            }
                        }

                        SettingsSection.LANGUAGE_TASTE -> {
                            item(key = "language_taste_group") {
                                SettingGroup(title = stringResource(Res.string.settings_cat_language_taste)) {
                                    SettingItem(
                                        title = stringResource(Res.string.language),
                                        subtitle = SUPPORTED_LANGUAGE.getLanguageFromCode(language ?: "es-ES"),
                                        onClick = {
                                            viewModel.setAlertData(
                                                SettingAlertState(
                                                    title = runBlocking { getString(Res.string.language) },
                                                    selectOne =
                                                        SettingAlertState.SelectData(
                                                            listSelect =
                                                                SUPPORTED_LANGUAGE.items
                                                                    .sortedBy {
                                                                        when (it.toString()) {
                                                                            "Español" -> 0
                                                                            "English" -> 1
                                                                            else -> 2
                                                                        }
                                                                    }.map {
                                                                        (
                                                                            it.toString() ==
                                                                                SUPPORTED_LANGUAGE.getLanguageFromCode(language ?: "es-ES")
                                                                        ) to it.toString()
                                                                    },
                                                        ),
                                                    confirm =
                                                        runBlocking { getString(Res.string.change) } to { state ->
                                                            val code =
                                                                SUPPORTED_LANGUAGE.getCodeFromLanguage(
                                                                    state.selectOne?.getSelected() ?: "English",
                                                                )
                                                            viewModel.setBasicAlertData(
                                                                SettingBasicAlertState(
                                                                    title = runBlocking { getString(Res.string.warning) },
                                                                    message = runBlocking { getString(Res.string.change_language_warning) },
                                                                    confirm =
                                                                        runBlocking { getString(Res.string.change) } to {
                                                                            sharedViewModel.activityRecreate()
                                                                            viewModel.setBasicAlertData(null)
                                                                            viewModel.changeLanguage(code)
                                                                        },
                                                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                                                ),
                                                            )
                                                        },
                                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                                ),
                                            )
                                        },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.music_preferences_title),
                                        subtitle = stringResource(Res.string.music_preferences_subtitle),
                                        onClick = { showMusicPreferencesDialog = true },
                                    )
                                    val isSpanishUi = (language ?: "es-ES").startsWith("es", ignoreCase = true)
                                    val currentCountryLabel =
                                        VortexLocalePolicy.MANUAL_COUNTRY_OPTIONS
                                            .firstOrNull { it.code.equals(detectedCountryCode, ignoreCase = true) }
                                            ?.let { if (isSpanishUi) it.nameEs else it.nameEn }
                                            ?: detectedCountryCode
                                            ?: stringResource(Res.string.vortex_location_not_active)
                                    SettingItem(
                                        title = stringResource(Res.string.vortex_location_country_setting),
                                        subtitle =
                                            if (locationController.status.hasLocationHardware && !locationController.status.permissionGranted) {
                                                stringResource(Res.string.vortex_location_activate_action)
                                            } else {
                                                currentCountryLabel
                                            },
                                        onClick = {
                                            if (locationController.status.hasLocationHardware) {
                                                if (!locationController.status.permissionGranted) {
                                                    locationController.requestPermissionAndDetect()
                                                } else if (!locationController.status.locationServicesEnabled) {
                                                    locationController.openLocationSettings()
                                                } else {
                                                    locationController.refreshStatus()
                                                }
                                            } else {
                                                // Desktop / PC without GPS: allow manual country selection
                                                val options = VortexLocalePolicy.MANUAL_COUNTRY_OPTIONS
                                                viewModel.setAlertData(
                                                    SettingAlertState(
                                                        title = runBlocking { getString(Res.string.vortex_location_country_setting) },
                                                        selectOne =
                                                            SettingAlertState.SelectData(
                                                                listSelect =
                                                                    options.map { opt ->
                                                                        val label = if (isSpanishUi) opt.nameEs else opt.nameEn
                                                                        (opt.code.equals(detectedCountryCode, ignoreCase = true)) to "$label (${opt.code})"
                                                                    },
                                                            ),
                                                        confirm =
                                                            runBlocking { getString(Res.string.change) } to { state ->
                                                                val selected = state.selectOne?.getSelected().orEmpty()
                                                                val code = selected.substringAfterLast("(").substringBefore(")").trim()
                                                                if (code.length == 2) {
                                                                    sharedViewModel.setDetectedCountryCode(code)
                                                                }
                                                            },
                                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                                    ),
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        SettingsSection.STORAGE -> {
                            item(key = "storage_group") {
                                SettingGroup(title = stringResource(Res.string.settings_cat_storage)) {
                                    SettingItem(
                                        title = stringResource(Res.string.offline_only),
                                        subtitle = stringResource(Res.string.offline_only_description),
                                        switch = offlineOnly to { viewModel.setOfflineOnly(it) },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.auto_download_liked_songs),
                                        subtitle = stringResource(Res.string.auto_download_liked_songs_description),
                                        switch = autoDownloadLikedSongs to { viewModel.setAutoDownloadLikedSongs(it) },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.player_cache),
                                        subtitle = "${playerCache.bytesToMB()} MB",
                                        onClick = {
                                            viewModel.setBasicAlertData(
                                                SettingBasicAlertState(
                                                    title = runBlocking { getString(Res.string.clear_player_cache) },
                                                    message = null,
                                                    confirm =
                                                        runBlocking { getString(Res.string.clear) } to {
                                                            viewModel.clearPlayerCache()
                                                        },
                                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                                ),
                                            )
                                        },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.downloaded_cache),
                                        subtitle = "${downloadedCache.bytesToMB()} MB",
                                        onClick = {
                                            viewModel.setBasicAlertData(
                                                SettingBasicAlertState(
                                                    title = runBlocking { getString(Res.string.clear_downloaded_cache) },
                                                    message = null,
                                                    confirm =
                                                        runBlocking { getString(Res.string.clear) } to {
                                                            viewModel.clearDownloadedCache()
                                                        },
                                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                                ),
                                            )
                                        },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.thumbnail_cache),
                                        subtitle = "${thumbnailCache.bytesToMB()} MB",
                                        onClick = {
                                            viewModel.setBasicAlertData(
                                                SettingBasicAlertState(
                                                    title = runBlocking { getString(Res.string.clear_thumbnail_cache) },
                                                    message = null,
                                                    confirm =
                                                        runBlocking { getString(Res.string.clear) } to {
                                                            viewModel.clearThumbnailCache(platformContext)
                                                        },
                                                    dismiss = runBlocking { getString(Res.string.cancel) },
                                                ),
                                            )
                                        },
                                    )
                                }
                            }
                        }

                        SettingsSection.ABOUT -> {
                            item(key = "about_corporate_card") {
                                // TODO: conectar enlace oficial del ecosistema Vortex / Voicenova en futura versión
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .border(
                                                width = 1.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(18.dp),
                                            ),
                                ) {
                                    Column(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(Res.drawable.app_icon),
                                            contentDescription = stringResource(Res.string.app_name),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(72.dp).clip(CircleShape),
                                        )
                                        Text(
                                            text = "${stringResource(Res.string.app_name)}  v${VersionManager.getVersionName()}",
                                            style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            text = stringResource(Res.string.vortex_about_description),
                                            style = typo().bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Image(
                                            painter = painterResource(Res.drawable.vortex_core_logo),
                                            contentDescription = "Vortex Core Network Systems",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.height(44.dp),
                                        )
                                        Text(
                                            text = stringResource(Res.string.vortex_about_headquarters),
                                            style = typo().bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            text = stringResource(Res.string.vortex_about_presence),
                                            style = typo().labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            text = stringResource(Res.string.vortex_about_copyright),
                                            style = typo().labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                            item(key = "about_group") {
                                SettingGroup(title = stringResource(Res.string.settings_cat_about)) {
                                    SettingItem(
                                        title = stringResource(Res.string.version),
                                        subtitle = stringResource(Res.string.version_format, VersionManager.getVersionName()),
                                        onClick = { navController.navigate(CreditDestination) },
                                    )
                                    SettingItem(
                                        title = stringResource(Res.string.third_party_libraries),
                                        subtitle = stringResource(Res.string.vortex_about_licenses_sub),
                                        onClick = { showThirdPartyLibraries = true },
                                    )
                                }
                            }
                            item(key = "about_footer") {
                                Text(
                                    text = footerText,
                                    style = typo().labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(top = 18.dp, bottom = 8.dp),
                                )
                            }
                        }
                    }

                    item(key = "end_of_page") {
                        EndOfPage(withoutCredit = true)
                    }
                }
                VerticalScrollBar(
                    scrollState = sectionListState,
                    modifier =
                        Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .padding(
                                top = innerPadding.calculateTopPadding() + 72.dp,
                                bottom = innerPadding.calculateBottomPadding() + DesktopMiniPlayerClearance,
                            ),
                )
            }
        }

        SettingTopBar(
            onBack = onTopBarBack,
            title = topBarTitle,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .hazeBlur(HazeInput.Sources(hazeState), barBlurStyle(settingBarTint, 0.3f)),
        )
    }

    if (showSoundStudio) {
        VortexEqualizerSheet(
            onDismiss = { showSoundStudio = false },
            settingsViewModel = viewModel,
        )
    }

    if (showMusicPreferencesDialog) {
        Dialog(
            onDismissRequest = { showMusicPreferencesDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            MusicTasteOnboardingScreen(
                initialGenres = savedFavoriteGenres.toSet(),
                initialArtists = savedFavoriteArtists.toSet(),
                regionCode = detectedCountryCode,
                onComplete = { genres, artists ->
                    sharedViewModel.saveMusicPreferences(genres, artists)
                    showMusicPreferencesDialog = false
                },
                onSkip = { showMusicPreferencesDialog = false },
            )
        }
    }

    if (showSleepTimerDialog) {
        val presets = listOf(15, 30, 45, 60)
        AlertDialog(
            onDismissRequest = { showSleepTimerDialog = false },
            title = {
                Text(
                    text = stringResource(Res.string.sleep_timer_title),
                    style = typo().titleSmall,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { mins ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        sharedViewModel.setSleepTimer(mins)
                                        showSleepTimerDialog = false
                                    },
                        ) {
                            Text(
                                text = stringResource(Res.string.sleep_timer_minutes_format, mins),
                                style = typo().bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                    }
                    if (sleepTimerState.timeRemaining > 0) {
                        TextButton(
                            onClick = {
                                sharedViewModel.stopSleepTimer()
                                showSleepTimerDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(Res.string.sleep_timer_stop),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepTimerDialog = false }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            },
        )
    }

    SettingBasicAlertHost(viewModel)
    SettingAlertHost(viewModel)

    if (showThirdPartyLibraries) {
        val libraries by produceLibraries {
            Res.readBytes("files/aboutlibraries.json").decodeToString()
        }
        val lazyListState = rememberLazyListState()
        val canScrollBackward by remember {
            derivedStateOf {
                lazyListState.canScrollBackward
            }
        }
        val sheetState =
            rememberModalBottomSheetState(
                skipPartiallyExpanded = true,
                confirmValueChange = {
                    !canScrollBackward
                },
            )
        val coroutineScope = rememberCoroutineScope()
        ModalBottomSheet(
            modifier = Modifier.fillMaxHeight(),
            onDismissRequest = { showThirdPartyLibraries = false },
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = {},
            scrimColor = Color.Black.copy(alpha = .5f),
            sheetState = sheetState,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            shape = RectangleShape,
        ) {
            val surfaceContainerHighestColor = MaterialTheme.colorScheme.surfaceContainerHighest
            val onSurfaceColor = MaterialTheme.colorScheme.onSurface
            LibrariesContainer(
                libraries?.copy(
                    libraries =
                        libraries
                            ?.libraries
                            ?.distinctBy { it.name }
                            ?.toImmutableList() ?: emptyList<Library>().toImmutableList(),
                ),
                Modifier.fillMaxSize(),
                lazyListState = lazyListState,
                contentPadding = innerPadding,
                colors =
                    LibraryDefaults.libraryColors(
                        licenseChipColors =
                            object : ChipColors {
                                override val containerColor: Color
                                    get() = surfaceContainerHighestColor
                                override val contentColor: Color
                                    get() = onSurfaceColor
                            },
                    ),
                header = {
                    item {
                        TopAppBar(
                            title = {
                                Text(
                                    text = stringResource(Res.string.third_party_libraries),
                                    style = typo().titleMedium,
                                )
                            },
                            navigationIcon = {
                                RippleIconButton(
                                    imageVector = SimpIcons.Close,
                                    modifier = Modifier.size(32.dp),
                                    fillMaxSize = true,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                ) {
                                    coroutineScope.launch {
                                        sheetState.hide()
                                        showThirdPartyLibraries = false
                                    }
                                }
                            },
                            colors =
                                TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color.Transparent,
                                ),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun VortexSettingsCategoryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showChevron: Boolean = true,
    enabled: Boolean = true,
) {
    val contentAlpha = if (enabled) 1f else 0.55f
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                ).then(
                    if (enabled) Modifier.clickable(onClick = onClick) else Modifier,
                ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 0.14f else 0.07f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = contentAlpha),
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typo().titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (showChevron) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = SimpIcons.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
internal fun SettingBasicAlertHost(viewModel: SettingsViewModel) {
    val basicAlertData by viewModel.basicAlertData.collectAsStateWithLifecycle()
    val alertBasicState = basicAlertData ?: return
    AlertDialog(
        onDismissRequest = { viewModel.setBasicAlertData(null) },
        title = {
            Text(
                text = alertBasicState.title,
                style = typo().titleSmall,
            )
        },
        text = {
            if (alertBasicState.message != null) {
                Text(text = alertBasicState.message)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    alertBasicState.confirm.second.invoke()
                    viewModel.setBasicAlertData(null)
                },
            ) {
                Text(text = alertBasicState.confirm.first)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    viewModel.setBasicAlertData(null)
                },
            ) {
                Text(text = alertBasicState.dismiss)
            }
        },
    )
}

/** The dialog [SettingsViewModel.setAlertData] asks for; shared by Settings and its sub-pages. */
@Composable
internal fun SettingAlertHost(viewModel: SettingsViewModel) {
    val alertData by viewModel.alertData.collectAsStateWithLifecycle()
    if (alertData != null) {
        val alertState = alertData ?: return
        AlertDialog(
            onDismissRequest = { viewModel.setAlertData(null) },
            title = {
                Text(
                    text = alertState.title,
                    style = typo().titleSmall,
                )
            },
            text = {
                if (alertState.message != null) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(text = alertState.message)
                        if (alertState.textField != null) {
                            val verify =
                                alertState.textField.verifyCodeBlock?.invoke(
                                    alertState.textField.value,
                                ) ?: (true to null)
                            TextField(
                                value = alertState.textField.value,
                                onValueChange = {
                                    viewModel.setAlertData(
                                        alertState.copy(
                                            textField =
                                                alertState.textField.copy(
                                                    value = it,
                                                ),
                                        ),
                                    )
                                },
                                isError = !verify.first,
                                label = { Text(text = alertState.textField.label) },
                                supportingText = {
                                    if (!verify.first || alertState.textField.isLong) {
                                        Text(
                                            modifier = Modifier.fillMaxWidth(),
                                            text = verify.second ?: "",
                                            color = if (verify.first) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                        )
                                    }
                                },
                                trailingIcon = {
                                    if (!verify.first) {
                                        SimpIcons.Error
                                    }
                                },
                                minLines = if (alertState.textField.isLong) 4 else 1,
                                maxLines = if (alertState.textField.isLong) 8 else Int.MAX_VALUE,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                            )
                        }
                    }
                } else if (alertState.selectOne != null) {
                    LazyColumn(
                        Modifier
                            .padding(vertical = 6.dp)
                            .heightIn(0.dp, 500.dp),
                    ) {
                        itemsIndexed(alertState.selectOne.listSelect) { index, item ->
                            val onSelect = {
                                viewModel.setAlertData(
                                    alertState.copy(
                                        selectOne =
                                            alertState.selectOne.copy(
                                                listSelect =
                                                    alertState.selectOne.listSelect.toMutableList().map {
                                                        if (it == item) {
                                                            true to it.second
                                                        } else {
                                                            false to it.second
                                                        }
                                                    },
                                            ),
                                    ),
                                )
                            }
                            Row(
                                Modifier
                                    .padding(vertical = 4.dp)
                                    .clickable { onSelect.invoke() }
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = item.first,
                                    onClick = { onSelect.invoke() },
                                )
                                Spacer(Modifier.width(8.dp))
                                alertState.selectOne.icons?.getOrNull(index)?.let { icon ->
                                    Image(
                                        painter = painterResource(icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                    )
                                    Spacer(Modifier.width(12.dp))
                                }
                                Text(
                                    text = item.second,
                                    style = typo().bodyMedium,
                                    maxLines = 1,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .wrapContentHeight(align = Alignment.CenterVertically)
                                            .titleMarquee(
                                                iterations = Int.MAX_VALUE,
                                                animationMode = MarqueeAnimationMode.Immediately,
                                            ).focusable(),
                                )
                            }
                        }
                    }
                } else if (alertState.multipleSelect != null) {
                    val choices = alertState.multipleSelect.listSelect
                    LazyColumn(
                        Modifier.padding(vertical = 6.dp),
                    ) {
                        if (choices.size > 2) {
                            item(key = "all") {
                                val all = choices.all { it.first }
                                Text(
                                    text = stringResource(if (all) Res.string.unselect_all else Res.string.select_all),
                                    style = typo().labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                viewModel.setAlertData(
                                                    alertState.copy(
                                                        multipleSelect =
                                                            alertState.multipleSelect.copy(
                                                                listSelect = choices.map { !all to it.second },
                                                            ),
                                                    ),
                                                )
                                            }.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                        items(choices) { item ->
                            val onCheck = {
                                viewModel.setAlertData(
                                    alertState.copy(
                                        multipleSelect =
                                            alertState.multipleSelect.copy(
                                                listSelect =
                                                    alertState.multipleSelect.listSelect.toMutableList().map {
                                                        if (it == item) {
                                                            !it.first to it.second
                                                        } else {
                                                            it
                                                        }
                                                    },
                                            ),
                                    ),
                                )
                            }
                            Row(
                                Modifier
                                    .padding(vertical = 4.dp)
                                    .clickable { onCheck.invoke() }
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = item.first,
                                    onCheckedChange = { onCheck.invoke() },
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(text = item.second, style = typo().bodyMedium, maxLines = 1)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        alertState.confirm.second.invoke(alertState)
                        viewModel.setAlertData(null)
                    },
                    enabled =
                        if (alertState.textField?.verifyCodeBlock != null) {
                            alertState.textField.verifyCodeBlock
                                .invoke(
                                    alertState.textField.value,
                                ).first
                        } else {
                            true
                        },
                ) {
                    Text(text = alertState.confirm.first)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.setAlertData(null)
                    },
                ) {
                    Text(text = alertState.dismiss)
                }
            },
        )
    }
}

/**
 * The page's toolbar. Shared by Settings and its sub-pages.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    title: String = stringResource(Res.string.settings),
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = typo().titleMedium,
            )
        },
        navigationIcon = {
            Box(Modifier.padding(horizontal = 5.dp)) {
                RippleIconButton(
                    SimpIcons.ArrowBackIosNew,
                    Modifier.size(32.dp),
                    true,
                    tint = MaterialTheme.colorScheme.onSurface,
                ) {
                    onBack()
                }
            }
        },
        windowInsets = windowInsets,
        modifier = modifier,
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
            ),
    )
}
