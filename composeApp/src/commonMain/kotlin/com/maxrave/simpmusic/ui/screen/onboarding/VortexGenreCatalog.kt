/*
 * Vortex Music — Wide Music Genre Catalog with Regional Affinity Ordering (v1.6.0)
 * Strictly separated from Moods/Moments.
 */

package com.maxrave.simpmusic.ui.screen.onboarding

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.resources.StringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.genre_afrobeats
import simpmusic.composeapp.generated.resources.genre_african
import simpmusic.composeapp.generated.resources.genre_arabic
import simpmusic.composeapp.generated.resources.genre_bachata
import simpmusic.composeapp.generated.resources.genre_ballads
import simpmusic.composeapp.generated.resources.genre_blues
import simpmusic.composeapp.generated.resources.genre_boleros
import simpmusic.composeapp.generated.resources.genre_bollywood
import simpmusic.composeapp.generated.resources.genre_bossa_nova
import simpmusic.composeapp.generated.resources.genre_carranga_folklore
import simpmusic.composeapp.generated.resources.genre_champeta
import simpmusic.composeapp.generated.resources.genre_classical
import simpmusic.composeapp.generated.resources.genre_country
import simpmusic.composeapp.generated.resources.genre_cumbia
import simpmusic.composeapp.generated.resources.genre_electronic
import simpmusic.composeapp.generated.resources.genre_flamenco
import simpmusic.composeapp.generated.resources.genre_folk
import simpmusic.composeapp.generated.resources.genre_funk
import simpmusic.composeapp.generated.resources.genre_gospel
import simpmusic.composeapp.generated.resources.genre_hiphop
import simpmusic.composeapp.generated.resources.genre_house_techno
import simpmusic.composeapp.generated.resources.genre_indie
import simpmusic.composeapp.generated.resources.genre_indie_spanish
import simpmusic.composeapp.generated.resources.genre_jazz
import simpmusic.composeapp.generated.resources.genre_jpop
import simpmusic.composeapp.generated.resources.genre_kpop
import simpmusic.composeapp.generated.resources.genre_latin_pop
import simpmusic.composeapp.generated.resources.genre_latin_trap
import simpmusic.composeapp.generated.resources.genre_merengue
import simpmusic.composeapp.generated.resources.genre_metal
import simpmusic.composeapp.generated.resources.genre_musica_popular
import simpmusic.composeapp.generated.resources.genre_pop
import simpmusic.composeapp.generated.resources.genre_pop_spanish
import simpmusic.composeapp.generated.resources.genre_punk
import simpmusic.composeapp.generated.resources.genre_ranchera
import simpmusic.composeapp.generated.resources.genre_reggae
import simpmusic.composeapp.generated.resources.genre_reggaeton
import simpmusic.composeapp.generated.resources.genre_rnb_soul
import simpmusic.composeapp.generated.resources.genre_rock
import simpmusic.composeapp.generated.resources.genre_rock_spanish
import simpmusic.composeapp.generated.resources.genre_rumba
import simpmusic.composeapp.generated.resources.genre_salsa
import simpmusic.composeapp.generated.resources.genre_soundtracks
import simpmusic.composeapp.generated.resources.genre_tango
import simpmusic.composeapp.generated.resources.genre_tropipop
import simpmusic.composeapp.generated.resources.genre_vallenato
import simpmusic.composeapp.generated.resources.genre_vpop

data class VortexGenreItem(
    val id: String,
    val labelRes: StringResource,
    val queryEs: String,
    val queryEn: String,
    val accentColor: Color,
) {
    fun queryFor(isSpanish: Boolean): String = if (isSpanish) queryEs else queryEn
}

enum class VortexRegionProfile {
    COLOMBIA_LATAM,
    SPAIN_EUROPE,
    NORTH_AMERICA_WEST,
}

/**
 * Lightweight pending-query channel so tapping any genre in Home (MOSAIC / FLOW / DECK)
 * immediately runs a real catalog search for that genre inside SearchScreen without
 * altering navigation route signatures.
 */
object VortexGenreNavigation {
    private val _pendingGenreQuery = MutableStateFlow<String?>(null)
    val pendingGenreQuery: StateFlow<String?> = _pendingGenreQuery

    fun requestGenreSearch(query: String) {
        _pendingGenreQuery.value = query
    }

    fun consumePendingGenreSearch(): String? {
        val q = _pendingGenreQuery.value
        _pendingGenreQuery.value = null
        return q
    }
}

object VortexGenreCatalog {
    /**
     * Default testing profile: Colombia -> Americas & Western expansion.
     * In production, when [VortexLocalePolicy.requireLocationOnSignup] is enabled or
     * a country code is passed, [profileForRegion] adapts automatically.
     */
    const val DEFAULT_TESTING_REGION_CODE = "CO"

    private val allById: Map<String, VortexGenreItem> =
        listOf(
            // Local / Colombia & LATAM
            VortexGenreItem("vallenato", Res.string.genre_vallenato, "vallenato éxitos clásicos", "vallenato hits", Color(0xFF2B6CB0)),
            VortexGenreItem("salsa", Res.string.genre_salsa, "salsa éxitos clásicos", "salsa music hits", Color(0xFFB8324B)),
            VortexGenreItem("reggaeton", Res.string.genre_reggaeton, "reggaetón éxitos", "reggaeton hits", Color(0xFF6B46C1)),
            VortexGenreItem("musica_popular", Res.string.genre_musica_popular, "música popular despecho colombia", "colombian popular music", Color(0xFF9C4221)),
            VortexGenreItem("cumbia", Res.string.genre_cumbia, "cumbia colombiana éxitos", "cumbia music hits", Color(0xFF2F855A)),
            VortexGenreItem("merengue", Res.string.genre_merengue, "merengue clásicos baile", "merengue music hits", Color(0xFFD69E2E)),
            VortexGenreItem("bachata", Res.string.genre_bachata, "bachata romántica éxitos", "bachata hits", Color(0xFF97266D)),
            VortexGenreItem("champeta", Res.string.genre_champeta, "champeta cartagena éxitos", "champeta music", Color(0xFF0987A0)),
            VortexGenreItem("ranchera", Res.string.genre_ranchera, "rancheras clásicas éxitos", "ranchera music", Color(0xFF8B2635)),
            VortexGenreItem("pop_latino", Res.string.genre_latin_pop, "pop latino éxitos", "latin pop hits", Color(0xFF3182CE)),
            VortexGenreItem("rock_espanol", Res.string.genre_rock_spanish, "rock en español clásicos", "rock en espanol hits", Color(0xFF4A5568)),
            VortexGenreItem("baladas", Res.string.genre_ballads, "baladas románticas en español", "romantic ballads", Color(0xFF805AD5)),
            VortexGenreItem("tropipop", Res.string.genre_tropipop, "tropipop colombia éxitos", "tropipop colombia", Color(0xFF38A169)),
            VortexGenreItem("boleros", Res.string.genre_boleros, "boleros clásicos inolvidables", "classic boleros", Color(0xFF744210)),
            VortexGenreItem("carranga_folclor", Res.string.genre_carranga_folklore, "carranga y folclor colombiano", "colombian folklore carranga", Color(0xFF276749)),
            // Spain & Europe
            VortexGenreItem("pop_espanol", Res.string.genre_pop_spanish, "pop español éxitos", "spanish pop hits", Color(0xFF2B6CB0)),
            VortexGenreItem("indie_espanol", Res.string.genre_indie_spanish, "indie español alternativo", "spanish indie rock", Color(0xFF4C51BF)),
            VortexGenreItem("flamenco", Res.string.genre_flamenco, "flamenco español", "flamenco guitar music", Color(0xFF9B2C2C)),
            VortexGenreItem("rumba", Res.string.genre_rumba, "rumba flamenca española", "spanish rumba music", Color(0xFFC05621)),
            // Americas & Western
            VortexGenreItem("pop", Res.string.genre_pop, "pop internacional éxitos", "pop hits", Color(0xFF3182CE)),
            VortexGenreItem("rock", Res.string.genre_rock, "rock clásicos éxitos", "rock classics hits", Color(0xFF2D3748)),
            VortexGenreItem("hip_hop", Res.string.genre_hiphop, "hip hop rap éxitos", "hip hop rap hits", Color(0xFF553C9A)),
            VortexGenreItem("electronica", Res.string.genre_electronic, "música electrónica edm", "electronic edm hits", Color(0xFF00838F)),
            VortexGenreItem("house_techno", Res.string.genre_house_techno, "house techno electrónica", "house techno mix", Color(0xFF285E61)),
            VortexGenreItem("trap_latino", Res.string.genre_latin_trap, "trap latino éxitos", "latin trap hits", Color(0xFF5A3E7A)),
            VortexGenreItem("rnb_soul", Res.string.genre_rnb_soul, "r&b soul clásicos", "r&b soul hits", Color(0xFF702459)),
            VortexGenreItem("jazz", Res.string.genre_jazz, "jazz instrumental clásico", "jazz classics", Color(0xFF744210)),
            VortexGenreItem("blues", Res.string.genre_blues, "blues clásico guitarra", "classic blues", Color(0xFF2A4365)),
            VortexGenreItem("metal", Res.string.genre_metal, "heavy metal rock", "heavy metal classics", Color(0xFF1A202C)),
            VortexGenreItem("punk", Res.string.genre_punk, "punk rock clásicos", "punk rock hits", Color(0xFF742A2A)),
            VortexGenreItem("indie", Res.string.genre_indie, "indie alternativo música", "indie alternative hits", Color(0xFF4C51BF)),
            VortexGenreItem("country", Res.string.genre_country, "música country éxitos", "country music hits", Color(0xFF975A16)),
            VortexGenreItem("funk", Res.string.genre_funk, "funk groove clásicos", "funk groove classics", Color(0xFFB7791F)),
            VortexGenreItem("reggae", Res.string.genre_reggae, "reggae raíces clásicos", "reggae classics", Color(0xFF2F855A)),
            VortexGenreItem("clasica", Res.string.genre_classical, "música clásica orquesta piano", "classical music essentials", Color(0xFF4A5568)),
            VortexGenreItem("bossa_nova", Res.string.genre_bossa_nova, "bossa nova brasil relajante", "bossa nova classics", Color(0xFF2C7A7B)),
            VortexGenreItem("tango", Res.string.genre_tango, "tango argentino clásicos", "argentine tango classics", Color(0xFF63171B)),
            VortexGenreItem("soundtracks", Res.string.genre_soundtracks, "bandas sonoras cine instrumental", "movie soundtracks instrumental", Color(0xFF3C366B)),
            VortexGenreItem("folk", Res.string.genre_folk, "música folk acústica", "folk acoustic music", Color(0xFF5F6F52)),
            // Global (always present at the end for Western regions, never removed)
            VortexGenreItem("kpop", Res.string.genre_kpop, "k-pop éxitos", "k-pop hits", Color(0xFF805AD5)),
            VortexGenreItem("jpop", Res.string.genre_jpop, "j-pop música japonesa", "j-pop hits", Color(0xFF319795)),
            VortexGenreItem("afrobeats", Res.string.genre_afrobeats, "afrobeats éxitos", "afrobeats hits", Color(0xFF9C4221)),
            VortexGenreItem("africana", Res.string.genre_african, "música africana tradicional moderna", "african music", Color(0xFF7B341E)),
            VortexGenreItem("arabe", Res.string.genre_arabic, "música árabe instrumental pop", "arabic music", Color(0xFF744210)),
            VortexGenreItem("gospel", Res.string.genre_gospel, "música gospel alabanza", "gospel music", Color(0xFF2B6CB0)),
            VortexGenreItem("bollywood", Res.string.genre_bollywood, "música bollywood india", "bollywood hits", Color(0xFFB83280)),
            VortexGenreItem("vpop", Res.string.genre_vpop, "v-pop música vietnamita", "v-pop hits", Color(0xFF3182CE)),
        ).associateBy { it.id }

    private val colombiaLatamOrder =
        listOf(
            // 1. Local / Colombia & LATAM
            "vallenato", "salsa", "reggaeton", "musica_popular", "cumbia", "merengue", "bachata",
            "champeta", "ranchera", "pop_latino", "rock_espanol", "baladas", "tropipop", "boleros",
            "carranga_folclor",
            // 2. Americas & Western expansion
            "pop", "rock", "hip_hop", "electronica", "trap_latino", "rnb_soul", "jazz", "blues",
            "metal", "punk", "indie", "country", "funk", "reggae", "clasica", "bossa_nova",
            "tango", "soundtracks", "house_techno", "folk", "pop_espanol", "indie_espanol", "rumba",
            // 3. Rest of the world (kept at the end)
            "flamenco", "kpop", "jpop", "afrobeats", "africana", "arabe", "gospel", "bollywood", "vpop",
        )

    private val spainEuropeOrder =
        listOf(
            // 1. Local / Spain
            "pop_espanol", "reggaeton", "flamenco", "rumba", "rock_espanol", "indie_espanol",
            "baladas", "electronica", "salsa", "bachata",
            // 2. Europe & Americas expansion
            "pop", "rock", "house_techno", "hip_hop", "jazz", "clasica", "metal", "folk",
            "rnb_soul", "blues", "country", "reggae", "soundtracks", "pop_latino", "trap_latino",
            "punk", "indie", "funk", "bossa_nova", "tango", "boleros", "merengue", "tropipop",
            "champeta", "musica_popular", "carranga_folclor",
            // 3. Rest of the world
            "vallenato", "cumbia", "ranchera", "kpop", "jpop", "afrobeats", "africana", "arabe",
            "gospel", "bollywood", "vpop",
        )

    private val northAmericaWestOrder =
        listOf(
            // 1. Local / US, CA, UK, AU
            "pop", "hip_hop", "country", "rock", "rnb_soul", "electronica", "indie", "pop_latino",
            "jazz", "blues", "metal", "folk", "clasica", "reggae", "funk", "punk", "house_techno",
            "soundtracks",
            // 2. Western expansion
            "salsa", "reggaeton", "bachata", "rock_espanol", "flamenco", "bossa_nova", "vallenato",
            "cumbia", "merengue", "baladas", "trap_latino", "tango", "boleros", "ranchera",
            "pop_espanol", "indie_espanol", "rumba", "tropipop", "champeta", "musica_popular",
            "carranga_folclor",
            // 3. Rest of the world
            "kpop", "jpop", "afrobeats", "africana", "arabe", "gospel", "bollywood", "vpop",
        )

    private val EUROPE_CODES =
        setOf("ES", "PT", "FR", "IT", "DE", "NL", "BE", "CH", "AT", "SE", "NO", "DK", "FI", "PL", "GR")
    private val NORTH_AMERICA_ENGLISH_CODES =
        setOf("US", "CA", "GB", "AU", "NZ", "IE")

    fun profileForRegion(regionCode: String?): VortexRegionProfile {
        val code =
            if (!VortexLocalePolicy.requireLocationOnSignup) {
                // During current testing phase, prioritize Colombia -> Americas & Western expansion
                // unless the user explicitly configured Spain or an English Western region.
                val normalized = regionCode?.trim()?.uppercase().orEmpty()
                when {
                    normalized == "ES" -> return VortexRegionProfile.SPAIN_EUROPE
                    normalized in NORTH_AMERICA_ENGLISH_CODES -> return VortexRegionProfile.NORTH_AMERICA_WEST
                    else -> DEFAULT_TESTING_REGION_CODE
                }
            } else {
                regionCode?.trim()?.uppercase().orEmpty()
            }
        return when {
            code in EUROPE_CODES -> VortexRegionProfile.SPAIN_EUROPE
            code in NORTH_AMERICA_ENGLISH_CODES -> VortexRegionProfile.NORTH_AMERICA_WEST
            else -> VortexRegionProfile.COLOMBIA_LATAM
        }
    }

    /** Returns the full 47-genre catalog ordered by regional affinity (never blind alphabetical). */
    fun orderedGenres(regionCode: String? = null): List<VortexGenreItem> {
        val order =
            when (profileForRegion(regionCode)) {
                VortexRegionProfile.COLOMBIA_LATAM -> colombiaLatamOrder
                VortexRegionProfile.SPAIN_EUROPE -> spainEuropeOrder
                VortexRegionProfile.NORTH_AMERICA_WEST -> northAmericaWestOrder
            }
        val ordered = order.mapNotNull { allById[it] }
        val remaining = allById.values.filter { item -> order.none { it == item.id } }
        return ordered + remaining
    }
}
