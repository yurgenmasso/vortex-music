/*
 * Vortex Music
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.screen.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.simpmusic.ui.component.SheetSurface
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.viewModel.EQUALIZER_BAND_LABELS
import com.maxrave.simpmusic.viewModel.SettingsViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.allEqualizerBands
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.eq_bass_boost
import simpmusic.composeapp.generated.resources.eq_enable
import simpmusic.composeapp.generated.resources.eq_preamp
import simpmusic.composeapp.generated.resources.eq_preset_bass_boost
import simpmusic.composeapp.generated.resources.eq_preset_classical
import simpmusic.composeapp.generated.resources.eq_preset_electronic
import simpmusic.composeapp.generated.resources.eq_preset_hip_hop
import simpmusic.composeapp.generated.resources.eq_preset_jazz
import simpmusic.composeapp.generated.resources.eq_preset_normal
import simpmusic.composeapp.generated.resources.eq_preset_pop
import simpmusic.composeapp.generated.resources.eq_preset_rock
import simpmusic.composeapp.generated.resources.eq_preset_salsa_latin
import simpmusic.composeapp.generated.resources.eq_preset_vocal
import simpmusic.composeapp.generated.resources.eq_presets
import simpmusic.composeapp.generated.resources.eq_reset
import simpmusic.composeapp.generated.resources.sound_studio_title
import kotlin.math.roundToInt

private const val VORTEX_EQ_PRESET_KEY = "vortex_eq_preset_id"
private const val VORTEX_EQ_BASS_KEY = "vortex_eq_bass_boost"
private const val EQ_MIN_DB = -12f
private const val EQ_MAX_DB = 12f

private data class StudioEqPreset(
    val id: String,
    val labelRes: StringResource,
    val bandsDb: List<Float>,
    val preampDb: Float = 0f,
)

private val STUDIO_EQ_PRESETS =
    listOf(
        StudioEqPreset("normal", Res.string.eq_preset_normal, listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
        StudioEqPreset("rock", Res.string.eq_preset_rock, listOf(4.5f, 3f, 1.5f, -1f, -2f, 0.5f, 2.5f, 4f, 4.5f, 4.5f)),
        StudioEqPreset("pop", Res.string.eq_preset_pop, listOf(-1f, 1.5f, 3.5f, 4f, 2f, -0.5f, -1f, 1f, 2f, 2.5f)),
        StudioEqPreset("jazz", Res.string.eq_preset_jazz, listOf(2.5f, 1.5f, 0.5f, 1.5f, 2.5f, 2.5f, 1f, 1.5f, 2.5f, 3f)),
        StudioEqPreset("classical", Res.string.eq_preset_classical, listOf(3.5f, 2.5f, 1f, 0f, -0.5f, -0.5f, 1f, 2.5f, 3.5f, 4f)),
        StudioEqPreset("electronic", Res.string.eq_preset_electronic, listOf(5.5f, 4.5f, 2f, 0f, -1.5f, 1.5f, 3.5f, 4.5f, 5f, 4.5f)),
        StudioEqPreset("salsa", Res.string.eq_preset_salsa_latin, listOf(4f, 3f, 1.5f, 0f, 1f, 2.5f, 3.5f, 3f, 2f, 1.5f)),
        StudioEqPreset("hiphop", Res.string.eq_preset_hip_hop, listOf(6f, 5f, 3f, 1f, -1f, 0f, 1.5f, 2.5f, 3f, 3.5f)),
        StudioEqPreset("vocal", Res.string.eq_preset_vocal, listOf(-2f, -1.5f, 0f, 2.5f, 4.5f, 4.5f, 3f, 1.5f, 0f, -1f)),
        StudioEqPreset("bass_boost", Res.string.eq_preset_bass_boost, listOf(7f, 6f, 4.5f, 2.5f, 0.5f, 0f, 0f, 0f, 0f, 0f)),
    )

/**
 * Clean DJ / Studio console Equalizer modal sheet for Android & Desktop.
 * Connected directly to the real 10-band audio engine via [SettingsViewModel] and persisted in DataStore.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VortexEqualizerSheet(
    onDismiss: () -> Unit,
    settingsViewModel: SettingsViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    LaunchedEffect(Unit) {
        settingsViewModel.getEqualizer()
    }

    val eqEnabled by settingsViewModel.equalizerEnabled.collectAsStateWithLifecycle()
    val eqSettings by settingsViewModel.equalizer.collectAsStateWithLifecycle()

    var selectedPresetId by remember { mutableStateOf("normal") }
    var bassBoostFraction by remember { mutableFloatStateOf(0f) }
    var localBands by remember { mutableStateOf(allEqualizerBands(eqSettings.bandsDb)) }
    var localPreampDb by remember { mutableFloatStateOf(eqSettings.preampDb) }

    LaunchedEffect(Unit) {
        sharedViewModel.getString(VORTEX_EQ_PRESET_KEY)?.let { stored ->
            if (stored.isNotBlank()) selectedPresetId = stored
        }
        sharedViewModel.getString(VORTEX_EQ_BASS_KEY)?.toFloatOrNull()?.let { stored ->
            bassBoostFraction = stored.coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(eqSettings.bandsDb, eqSettings.preampDb) {
        localBands = allEqualizerBands(eqSettings.bandsDb)
        localPreampDb = eqSettings.preampDb
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.55f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        SheetSurface(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header: Sound Studio icon + title + ON/OFF switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = SimpIcons.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(Res.string.sound_studio_title),
                                style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(Res.string.eq_enable),
                                style = typo().bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = eqEnabled,
                        onCheckedChange = { settingsViewModel.setEqualizerEnabled(it) },
                    )
                }

                // Quick Presets strip
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(Res.string.eq_presets),
                        style = typo().labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        STUDIO_EQ_PRESETS.forEach { preset ->
                            val isSelected = selectedPresetId == preset.id
                            Box(
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            },
                                        ).border(
                                            width = 1.dp,
                                            color =
                                                if (isSelected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.outlineVariant
                                                },
                                            shape = RoundedCornerShape(20.dp),
                                        ).clickable {
                                            selectedPresetId = preset.id
                                            bassBoostFraction = if (preset.id == "bass_boost") 0.8f else 0f
                                            localBands = preset.bandsDb
                                            localPreampDb = preset.preampDb
                                            if (!eqEnabled) settingsViewModel.setEqualizerEnabled(true)
                                            settingsViewModel.applyEqualizerPreset(null, preset.bandsDb, preset.preampDb)
                                            sharedViewModel.putString(VORTEX_EQ_PRESET_KEY, preset.id)
                                            sharedViewModel.putString(VORTEX_EQ_BASS_KEY, bassBoostFraction.toString())
                                        }.padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(preset.labelRes),
                                    style = typo().labelMedium.copy(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
                                    color =
                                        if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                )
                            }
                        }
                    }
                }

                // Studio 10-band vertical faders rack
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp),
                            ).padding(horizontal = 8.dp, vertical = 14.dp)
                            .alpha(if (eqEnabled) 1f else 0.45f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    localBands.forEachIndexed { index, gainDb ->
                        val label = EQUALIZER_BAND_LABELS.getOrElse(index) { "" }
                        StudioBandFader(
                            label = label,
                            gainDb = gainDb,
                            enabled = eqEnabled,
                            onValueChange = { newDb ->
                                val updated = localBands.toMutableList().apply { this[index] = newDb }
                                localBands = updated
                                selectedPresetId = "custom"
                                settingsViewModel.setEqualizerBands(null, updated)
                                sharedViewModel.putString(VORTEX_EQ_PRESET_KEY, "custom")
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Dedicated Bass Boost slider
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .alpha(if (eqEnabled) 1f else 0.45f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.eq_bass_boost),
                            style = typo().labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${(bassBoostFraction * 100).roundToInt()}%",
                            style = typo().labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = bassBoostFraction,
                        onValueChange = { newVal ->
                            val delta = newVal - bassBoostFraction
                            bassBoostFraction = newVal
                            val updated =
                                localBands.toMutableList().apply {
                                    if (size >= 3) {
                                        this[0] = (this[0] + delta * 8f).coerceIn(EQ_MIN_DB, EQ_MAX_DB)
                                        this[1] = (this[1] + delta * 6.5f).coerceIn(EQ_MIN_DB, EQ_MAX_DB)
                                        this[2] = (this[2] + delta * 4f).coerceIn(EQ_MIN_DB, EQ_MAX_DB)
                                    }
                                }
                            localBands = updated
                            if (!eqEnabled) settingsViewModel.setEqualizerEnabled(true)
                            settingsViewModel.setEqualizerBands(null, updated)
                            sharedViewModel.putString(VORTEX_EQ_BASS_KEY, newVal.toString())
                        },
                        enabled = eqEnabled,
                        colors =
                            SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            ),
                    )
                }

                // Preamp control
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .alpha(if (eqEnabled) 1f else 0.45f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.eq_preamp),
                            style = typo().labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${if (localPreampDb > 0.4f) "+" else ""}${localPreampDb.roundToInt()} dB",
                            style = typo().labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = localPreampDb,
                        valueRange = EQ_MIN_DB..EQ_MAX_DB,
                        onValueChange = { newPreamp ->
                            localPreampDb = newPreamp
                            if (!eqEnabled) settingsViewModel.setEqualizerEnabled(true)
                            settingsViewModel.setEqualizerPreamp(null, newPreamp)
                        },
                        enabled = eqEnabled,
                        colors =
                            SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            ),
                    )
                }

                // Reset button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(
                        onClick = {
                            selectedPresetId = "normal"
                            bassBoostFraction = 0f
                            localPreampDb = 0f
                            localBands = allEqualizerBands(emptyList())
                            settingsViewModel.resetEqualizer(null)
                            sharedViewModel.putString(VORTEX_EQ_PRESET_KEY, "normal")
                            sharedViewModel.putString(VORTEX_EQ_BASS_KEY, "0f")
                        },
                    ) {
                        Text(text = stringResource(Res.string.eq_reset))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioBandFader(
    label: String,
    gainDb: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fraction = ((gainDb - EQ_MIN_DB) / (EQ_MAX_DB - EQ_MIN_DB)).coerceIn(0f, 1f)
    var trackHeightPx by remember { mutableFloatStateOf(1f) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "${if (gainDb > 0.4f) "+" else ""}${gainDb.roundToInt()}",
            style = typo().labelSmall.copy(fontSize = 10.sp),
            color = if (gainDb != 0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Box(
            modifier =
                Modifier
                    .height(140.dp)
                    .width(26.dp)
                    .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                    .pointerInput(enabled) {
                        if (!enabled) return@pointerInput
                        detectTapGestures { offset ->
                            val f = (1f - (offset.y / trackHeightPx)).coerceIn(0f, 1f)
                            onValueChange(EQ_MIN_DB + f * (EQ_MAX_DB - EQ_MIN_DB))
                        }
                    }.pointerInput(enabled) {
                        if (!enabled) return@pointerInput
                        detectVerticalDragGestures { change, _ ->
                            change.consume()
                            val f = (1f - (change.position.y / trackHeightPx)).coerceIn(0f, 1f)
                            onValueChange(EQ_MIN_DB + f * (EQ_MAX_DB - EQ_MIN_DB))
                        }
                    },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .width(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            )
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .width(12.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxHeight(fraction)
                        .width(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.secondary,
                                    MaterialTheme.colorScheme.primary,
                                ),
                            ),
                        ),
            )
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = (126f * fraction).dp)
                        .size(width = 16.dp, height = 10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .border(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f), RoundedCornerShape(4.dp)),
            )
        }
        Text(
            text = label,
            style = typo().labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
