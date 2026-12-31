/*
 * Vortex Music — Locale & Account Location Policy Contract
 */

package com.maxrave.simpmusic.ui.screen.onboarding

/** Default interface language code on first launch (Spanish). */
const val VORTEX_DEFAULT_LANGUAGE_CODE = "es-ES"

/** DataStore flag marking that Vortex Music's initial default locale has been applied. */
const val VORTEX_LOCALE_INITIALIZED_KEY = "vortex_locale_initialized_v1"

/**
 * Modular business-rule contract for future Vortex Account signup location → initial language mapping.
 *
 * Currently disabled for testing ([requireLocationOnSignup] = `false`).
 * When Vortex Account registration is enabled in production:
 *  1. Set [requireLocationOnSignup] = `true` so the user's country (ISO-3166 alpha-2) is mandatory at signup.
 *  2. Call [resolveInitialLanguageForCountry] to derive the initial UI language from that country,
 *     while always allowing manual override later in Settings (Spanish / English).
 */
object VortexLocalePolicy {
    /**
     * Disabled during current testing phase.
     * Flip to `true` in production when Vortex Account registration is launched.
     */
    const val requireLocationOnSignup: Boolean = false

    private val SPANISH_COUNTRIES: Set<String> =
        setOf(
            "ES", "MX", "CO", "AR", "PE", "CL", "VE", "EC", "GT", "CU",
            "BO", "DO", "HN", "PY", "SV", "NI", "CR", "PA", "UY", "PR", "GQ",
        )

    private val ENGLISH_COUNTRIES: Set<String> =
        setOf("US", "GB", "CA", "AU", "NZ", "IE")

    /**
     * Maps an ISO-3166 alpha-2 country code to the initial interface language:
     * - LATAM & Spain -> `"es-ES"`
     * - US / GB / CA / AU / NZ / IE -> `"en-US"`
     * - Any other / unknown country -> fallback to Spanish (`"es-ES"`)
     */
    fun resolveInitialLanguageForCountry(countryCode: String?): String {
        val normalized = countryCode?.trim()?.uppercase().orEmpty()
        return when {
            normalized in SPANISH_COUNTRIES -> "es-ES"
            normalized in ENGLISH_COUNTRIES -> "en-US"
            else -> VORTEX_DEFAULT_LANGUAGE_CODE
        }
    }

    /**
     * Validates country selection during Vortex Account registration.
     * Returns `true` unconditionally while [requireLocationOnSignup] is `false`.
     */
    fun validateSignupCountry(countryCode: String?): Boolean {
        if (!requireLocationOnSignup) return true
        val normalized = countryCode?.trim()?.uppercase().orEmpty()
        return normalized.length == 2 && normalized.all { it in 'A'..'Z' }
    }
}
