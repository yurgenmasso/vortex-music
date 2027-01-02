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

data class VortexGenreSearchRequest(
    val id: Long,
    val query: String,
)

/**
 * Lightweight pending-query channel so tapping any genre in Home (MOSAIC / FLOW / DECK)
 * immediately runs a real catalog search for that genre inside SearchScreen without
 * altering navigation route signatures.
 */
object VortexGenreNavigation {
    private var nextId = 0L
    private val _pendingGenreRequest = MutableStateFlow<VortexGenreSearchRequest?>(null)
    val pendingGenreRequest: StateFlow<VortexGenreSearchRequest?> = _pendingGenreRequest

    fun requestGenreSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        _pendingGenreRequest.value = VortexGenreSearchRequest(id = ++nextId, query = clean)
    }

    fun consumePendingGenreSearch(requestId: Long) {
        if (_pendingGenreRequest.value?.id == requestId) {
            _pendingGenreRequest.value = null
        }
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
            VortexGenreItem("vallenato", Res.string.genre_vallenato, "Vallenato", "Vallenato", Color(0xFF2B6CB0)),
            VortexGenreItem("salsa", Res.string.genre_salsa, "Salsa", "Salsa", Color(0xFFB8324B)),
            VortexGenreItem("reggaeton", Res.string.genre_reggaeton, "Reggaeton", "Reggaeton", Color(0xFF6B46C1)),
            VortexGenreItem("musica_popular", Res.string.genre_musica_popular, "Musica Popular", "Colombian Popular Music", Color(0xFF9C4221)),
            VortexGenreItem("cumbia", Res.string.genre_cumbia, "Cumbia", "Cumbia", Color(0xFF2F855A)),
            VortexGenreItem("merengue", Res.string.genre_merengue, "Merengue", "Merengue", Color(0xFFD69E2E)),
            VortexGenreItem("bachata", Res.string.genre_bachata, "Bachata", "Bachata", Color(0xFF97266D)),
            VortexGenreItem("champeta", Res.string.genre_champeta, "Champeta", "Champeta", Color(0xFF0987A0)),
            VortexGenreItem("ranchera", Res.string.genre_ranchera, "Rancheras", "Ranchera", Color(0xFF8B2635)),
            VortexGenreItem("pop_latino", Res.string.genre_latin_pop, "Pop Latino", "Latin Pop", Color(0xFF3182CE)),
            VortexGenreItem("rock_espanol", Res.string.genre_rock_spanish, "Rock en Espanol", "Rock en Espanol", Color(0xFF4A5568)),
            VortexGenreItem("baladas", Res.string.genre_ballads, "Baladas", "Romantic Ballads", Color(0xFF805AD5)),
            VortexGenreItem("tropipop", Res.string.genre_tropipop, "Tropipop", "Tropipop", Color(0xFF38A169)),
            VortexGenreItem("boleros", Res.string.genre_boleros, "Boleros", "Boleros", Color(0xFF744210)),
            VortexGenreItem("carranga_folclor", Res.string.genre_carranga_folklore, "Carranga", "Carranga Colombia", Color(0xFF276749)),
            // Spain & Europe
            VortexGenreItem("pop_espanol", Res.string.genre_pop_spanish, "Pop Espanol", "Spanish Pop", Color(0xFF2B6CB0)),
            VortexGenreItem("indie_espanol", Res.string.genre_indie_spanish, "Indie Espanol", "Spanish Indie", Color(0xFF4C51BF)),
            VortexGenreItem("flamenco", Res.string.genre_flamenco, "Flamenco", "Flamenco", Color(0xFF9B2C2C)),
            VortexGenreItem("rumba", Res.string.genre_rumba, "Rumba Flamenca", "Spanish Rumba", Color(0xFFC05621)),
            // Americas & Western
            VortexGenreItem("pop", Res.string.genre_pop, "Pop", "Pop", Color(0xFF3182CE)),
            VortexGenreItem("rock", Res.string.genre_rock, "Rock", "Rock", Color(0xFF2D3748)),
            VortexGenreItem("hip_hop", Res.string.genre_hiphop, "Hip Hop", "Hip Hop", Color(0xFF553C9A)),
            VortexGenreItem("electronica", Res.string.genre_electronic, "Electronica", "Electronic", Color(0xFF00838F)),
            VortexGenreItem("house_techno", Res.string.genre_house_techno, "House Techno", "House Techno", Color(0xFF285E61)),
            VortexGenreItem("trap_latino", Res.string.genre_latin_trap, "Trap Latino", "Latin Trap", Color(0xFF5A3E7A)),
            VortexGenreItem("rnb_soul", Res.string.genre_rnb_soul, "R&B Soul", "R&B Soul", Color(0xFF702459)),
            VortexGenreItem("jazz", Res.string.genre_jazz, "Jazz", "Jazz", Color(0xFF744210)),
            VortexGenreItem("blues", Res.string.genre_blues, "Blues", "Blues", Color(0xFF2A4365)),
            VortexGenreItem("metal", Res.string.genre_metal, "Heavy Metal", "Heavy Metal", Color(0xFF1A202C)),
            VortexGenreItem("punk", Res.string.genre_punk, "Punk Rock", "Punk Rock", Color(0xFF742A2A)),
            VortexGenreItem("indie", Res.string.genre_indie, "Indie", "Indie", Color(0xFF4C51BF)),
            VortexGenreItem("country", Res.string.genre_country, "Country", "Country", Color(0xFF975A16)),
            VortexGenreItem("funk", Res.string.genre_funk, "Funk", "Funk", Color(0xFFB7791F)),
            VortexGenreItem("reggae", Res.string.genre_reggae, "Reggae", "Reggae", Color(0xFF2F855A)),
            VortexGenreItem("clasica", Res.string.genre_classical, "Musica Clasica", "Classical Music", Color(0xFF4A5568)),
            VortexGenreItem("bossa_nova", Res.string.genre_bossa_nova, "Bossa Nova", "Bossa Nova", Color(0xFF2C7A7B)),
            VortexGenreItem("tango", Res.string.genre_tango, "Tango", "Tango", Color(0xFF63171B)),
            VortexGenreItem("soundtracks", Res.string.genre_soundtracks, "Soundtracks", "Movie Soundtracks", Color(0xFF3C366B)),
            VortexGenreItem("folk", Res.string.genre_folk, "Folk", "Folk", Color(0xFF5F6F52)),
            // Global (always present at the end for Western regions, never removed)
            VortexGenreItem("kpop", Res.string.genre_kpop, "K-Pop", "K-Pop", Color(0xFF805AD5)),
            VortexGenreItem("jpop", Res.string.genre_jpop, "J-Pop", "J-Pop", Color(0xFF319795)),
            VortexGenreItem("afrobeats", Res.string.genre_afrobeats, "Afrobeats", "Afrobeats", Color(0xFF9C4221)),
            VortexGenreItem("africana", Res.string.genre_african, "Musica Africana", "African Music", Color(0xFF7B341E)),
            VortexGenreItem("arabe", Res.string.genre_arabic, "Musica Arabe", "Arabic Music", Color(0xFF744210)),
            VortexGenreItem("gospel", Res.string.genre_gospel, "Gospel", "Gospel", Color(0xFF2B6CB0)),
            VortexGenreItem("bollywood", Res.string.genre_bollywood, "Bollywood", "Bollywood", Color(0xFFB83280)),
            VortexGenreItem("vpop", Res.string.genre_vpop, "V-Pop", "V-Pop", Color(0xFF3182CE)),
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
    private val NORTH_AMERICA_OCEANIA_WEST_CODES =
        setOf("US", "CA", "GB", "AU", "NZ", "IE")

    fun profileForRegion(regionCode: String?): VortexRegionProfile {
        val normalized = regionCode?.trim()?.uppercase().orEmpty().ifBlank { DEFAULT_TESTING_REGION_CODE }
        return when {
            normalized in EUROPE_CODES -> VortexRegionProfile.SPAIN_EUROPE
            normalized in NORTH_AMERICA_OCEANIA_WEST_CODES -> VortexRegionProfile.NORTH_AMERICA_WEST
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
