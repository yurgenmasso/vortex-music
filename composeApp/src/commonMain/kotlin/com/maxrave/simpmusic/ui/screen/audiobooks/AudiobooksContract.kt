/*
 * Vortex Music (based on SimpMusic by maxrave-dev)
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.screen.audiobooks

/**
 * Domain model placeholder for future audiobook catalog entries
 * (e.g. LibriVox, Internet Archive, or local M4B/MP3 collections).
 */
data class AudiobookItem(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String? = null,
    val durationSeconds: Long = 0L,
)

/**
 * Extension point for plugging external or local audiobook providers in the future.
 * Currently unused so the screen performs zero network or I/O calls.
 */
interface AudiobooksSource {
    val sourceId: String

    suspend fun fetchCatalog(query: String = ""): List<AudiobookItem>
}

/**
 * UI state for [AudiobooksScreen].
 */
sealed interface AudiobooksUiState {
    data object ComingSoon : AudiobooksUiState

    data class Ready(
        val items: List<AudiobookItem>,
    ) : AudiobooksUiState
}
