/*
 * Vortex Music — Locale & Account Location Policy Contract
 */

package com.maxrave.simpmusic.ui.screen.onboarding

/** Default interface language code on first launch (Spanish). */
const val VORTEX_DEFAULT_LANGUAGE_CODE = "es-ES"

/** DataStore flag marking that Vortex Music's initial default locale has been applied. */
const val VORTEX_LOCALE_INITIALIZED_KEY = "vortex_locale_initialized_v1"

/** DataStore key storing the user's detected or manually selected ISO-3166 alpha-2 country code. */
const val VORTEX_DETECTED_COUNTRY_KEY = "vortex_detected_country_code"

/** DataStore key marking whether the startup location prompt was already shown. */
const val VORTEX_LOCATION_PROMPTED_KEY = "vortex_location_prompted_v1"

data class VortexCountryOption(
    val code: String,
    val nameEs: String,
    val nameEn: String,
)

/**
 * Modular business-rule contract for location → regional genres & initial language mapping.
 */
object VortexLocalePolicy {
    /** Active in v1.7.0 so detected/selected country orders music genres and adapts initial language. */
    const val requireLocationOnSignup: Boolean = true

    val MANUAL_COUNTRY_OPTIONS: List<VortexCountryOption> =
        listOf(
            VortexCountryOption("CO", "Colombia", "Colombia"),
            VortexCountryOption("ES", "España", "Spain"),
            VortexCountryOption("AU", "Australia", "Australia"),
            VortexCountryOption("US", "Estados Unidos", "United States"),
            VortexCountryOption("MX", "México", "Mexico"),
            VortexCountryOption("AR", "Argentina", "Argentina"),
            VortexCountryOption("PE", "Perú", "Peru"),
            VortexCountryOption("CL", "Chile", "Chile"),
            VortexCountryOption("EC", "Ecuador", "Ecuador"),
            VortexCountryOption("VE", "Venezuela", "Venezuela"),
            VortexCountryOption("DO", "República Dominicana", "Dominican Republic"),
            VortexCountryOption("PA", "Panamá", "Panama"),
            VortexCountryOption("CR", "Costa Rica", "Costa Rica"),
            VortexCountryOption("UY", "Uruguay", "Uruguay"),
            VortexCountryOption("CA", "Canadá", "Canada"),
            VortexCountryOption("GB", "Reino Unido", "United Kingdom"),
            VortexCountryOption("NZ", "Nueva Zelanda", "New Zealand"),
            VortexCountryOption("BR", "Brasil", "Brazil"),
            VortexCountryOption("FR", "Francia", "France"),
            VortexCountryOption("DE", "Alemania", "Germany"),
            VortexCountryOption("IT", "Italia", "Italy"),
            VortexCountryOption("PT", "Portugal", "Portugal"),
        )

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
