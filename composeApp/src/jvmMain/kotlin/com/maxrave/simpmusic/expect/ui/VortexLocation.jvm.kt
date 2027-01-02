/*
 * Vortex Music — Desktop (JVM) Country Detection via TimeZone & Locale (v1.7.0)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import java.util.Locale
import java.util.TimeZone

@Composable
actual fun rememberVortexLocationController(
    onCountryDetected: (countryCode: String) -> Unit,
): VortexLocationController {
    val currentOnDetected by rememberUpdatedState(onCountryDetected)
    var currentStatus by remember {
        val detected = detectDesktopCountryCode()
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

            override fun requestPermissionAndDetect() {
                refreshStatus()
            }

            override fun refreshStatus() {
                val detected = detectDesktopCountryCode()
                currentStatus = currentStatus.copy(detectedCountryCode = detected)
                if (!detected.isNullOrBlank()) {
                    currentOnDetected(detected)
                }
            }

            override fun openLocationSettings() = Unit
        }
    }
}

private fun detectDesktopCountryCode(): String? {
    val tz = TimeZone.getDefault().id
    val fromTz =
        when {
            tz.startsWith("America/Bogota") -> "CO"
            tz.startsWith("Europe/Madrid") || tz.startsWith("Atlantic/Canary") -> "ES"
            tz.startsWith("Australia/") -> "AU"
            tz.startsWith("Pacific/Auckland") -> "NZ"
            tz.startsWith("America/Mexico") || tz.startsWith("America/Monterrey") || tz.startsWith("America/Cancun") -> "MX"
            tz.startsWith("America/Argentina") || tz.startsWith("America/Buenos_Aires") -> "AR"
            tz.startsWith("America/Lima") -> "PE"
            tz.startsWith("America/Santiago") -> "CL"
            tz.startsWith("America/Caracas") -> "VE"
            tz.startsWith("America/Guayaquil") -> "EC"
            tz.startsWith("America/Panama") -> "PA"
            tz.startsWith("America/Costa_Rica") -> "CR"
            tz.startsWith("America/Santo_Domingo") -> "DO"
            tz.startsWith("America/Montevideo") -> "UY"
            tz.startsWith("America/Sao_Paulo") -> "BR"
            tz.startsWith("Europe/London") -> "GB"
            tz.startsWith("Europe/Paris") -> "FR"
            tz.startsWith("Europe/Berlin") -> "DE"
            tz.startsWith("Europe/Rome") -> "IT"
            tz.startsWith("Europe/Lisbon") -> "PT"
            tz.startsWith("America/Toronto") || tz.startsWith("America/Vancouver") -> "CA"
            tz.startsWith("America/New_York") || tz.startsWith("America/Chicago") ||
                tz.startsWith("America/Denver") || tz.startsWith("America/Los_Angeles") -> "US"
            else -> null
        }
    if (fromTz != null) return fromTz
    return Locale.getDefault().country?.trim()?.uppercase()?.takeIf { it.length == 2 }
}
