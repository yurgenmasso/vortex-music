/*
 * Vortex Music — iOS Country Detection via Locale (v1.7.0)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.intl.Locale

@Composable
actual fun rememberVortexLocationController(
    onCountryDetected: (countryCode: String) -> Unit,
): VortexLocationController {
    val currentOnDetected by rememberUpdatedState(onCountryDetected)
    var currentStatus by remember {
        val detected = Locale.current.region.trim().uppercase().takeIf { it.length == 2 }
        mutableStateOf(
            VortexLocationStatus(
                hasLocationHardware = false,
                permissionGranted = true,
                locationServicesEnabled = true,
                detectedCountryCode = detected,
            ),
        )
    }

    return remember {
        object : VortexLocationController {
            override val status: VortexLocationStatus
                get() = currentStatus

            override fun requestPermissionAndDetect() = refreshStatus()

            override fun refreshStatus() {
                val detected = Locale.current.region.trim().uppercase().takeIf { it.length == 2 }
                currentStatus = currentStatus.copy(detectedCountryCode = detected)
                if (!detected.isNullOrBlank()) {
                    currentOnDetected(detected)
                }
            }

            override fun openLocationSettings() = Unit
        }
    }
}
