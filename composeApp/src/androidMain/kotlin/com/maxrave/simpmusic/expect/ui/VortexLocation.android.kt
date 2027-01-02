/*
 * Vortex Music — Android Approximate Location & Country Detection (v1.7.0)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.expect.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.provider.Settings
import android.telephony.TelephonyManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
actual fun rememberVortexLocationController(
    onCountryDetected: (countryCode: String) -> Unit,
): VortexLocationController {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnDetected by rememberUpdatedState(onCountryDetected)

    fun isPermissionGranted(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

    fun isLocationEnabled(): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching {
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }.getOrDefault(false)
    }

    var currentStatus by remember {
        mutableStateOf(
            VortexLocationStatus(
                hasLocationHardware = true,
                permissionGranted = isPermissionGranted(),
                locationServicesEnabled = isLocationEnabled(),
                detectedCountryCode = null,
            ),
        )
    }

    fun detectCountryAsync() {
        scope.launch {
            val granted = isPermissionGranted()
            val enabled = isLocationEnabled()
            val detected =
                if (granted) {
                    withContext(Dispatchers.IO) {
                        resolveAndroidCountryCode(context)
                    }
                } else {
                    null
                }
            currentStatus =
                VortexLocationStatus(
                    hasLocationHardware = true,
                    permissionGranted = granted,
                    locationServicesEnabled = enabled,
                    detectedCountryCode = detected,
                )
            if (!detected.isNullOrBlank()) {
                currentOnDetected(detected)
            }
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            currentStatus =
                currentStatus.copy(
                    permissionGranted = granted,
                    locationServicesEnabled = isLocationEnabled(),
                )
            if (granted) {
                detectCountryAsync()
            }
        }

    return remember(context, permissionLauncher) {
        object : VortexLocationController {
            override val status: VortexLocationStatus
                get() = currentStatus

            override fun requestPermissionAndDetect() {
                if (isPermissionGranted()) {
                    detectCountryAsync()
                } else {
                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            }

            override fun refreshStatus() {
                val granted = isPermissionGranted()
                val enabled = isLocationEnabled()
                currentStatus =
                    currentStatus.copy(
                        permissionGranted = granted,
                        locationServicesEnabled = enabled,
                    )
                if (granted) {
                    detectCountryAsync()
                }
            }

            override fun openLocationSettings() {
                runCatching {
                    val intent =
                        Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    context.startActivity(intent)
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Suppress("DEPRECATION")
private fun resolveAndroidCountryCode(context: Context): String? {
    // 1. Try last known coarse location + Geocoder
    runCatching {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val providers = lm?.getProviders(true).orEmpty()
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm?.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                bestLocation = loc
            }
        }
        if (bestLocation != null && Geocoder.isPresent()) {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(bestLocation.latitude, bestLocation.longitude, 1)
            val code = addresses?.firstOrNull()?.countryCode?.trim()?.uppercase()
            if (!code.isNullOrBlank() && code.length == 2) {
                return code
            }
        }
    }

    // 2. Fallback to cellular network / SIM country ISO (non-GPS coarse region)
    runCatching {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val netCountry = tm?.networkCountryIso?.trim()?.uppercase()
        if (!netCountry.isNullOrBlank() && netCountry.length == 2) return netCountry
        val simCountry = tm?.simCountryIso?.trim()?.uppercase()
        if (!simCountry.isNullOrBlank() && simCountry.length == 2) return simCountry
    }

    // 3. Fallback to system Locale country
    return Locale.getDefault().country?.trim()?.uppercase()?.takeIf { it.length == 2 }
}
