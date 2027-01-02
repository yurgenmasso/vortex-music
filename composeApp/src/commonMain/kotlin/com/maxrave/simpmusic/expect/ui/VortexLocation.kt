/*
 * Vortex Music — Multiplatform Approximate Location & Country Detection (v1.7.0)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.expect.ui

import androidx.compose.runtime.Composable

data class VortexLocationStatus(
    val hasLocationHardware: Boolean,
    val permissionGranted: Boolean,
    val locationServicesEnabled: Boolean,
    val detectedCountryCode: String?,
)

interface VortexLocationController {
    val status: VortexLocationStatus

    /** Requests coarse location permission (Android) or refreshes country detection. */
    fun requestPermissionAndDetect()

    /** Refreshes current country from location / timezone / locale without prompting. */
    fun refreshStatus()

    /** Opens platform location settings (Android) if location services are turned off. */
    fun openLocationSettings()
}

@Composable
expect fun rememberVortexLocationController(
    onCountryDetected: (countryCode: String) -> Unit,
): VortexLocationController
