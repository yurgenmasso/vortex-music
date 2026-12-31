/*
 * Vortex Music
 * Licensed under GNU General Public License v3.0
 */

package com.maxrave.simpmusic.ui.screen.ai

/**
 * Modular placeholder for future Vortex AI capabilities.
 * No external API or network calls are performed yet.
 */
data class AiSuggestionItem(
    val id: String,
    val title: String,
    val description: String,
)

interface VortexAiProvider {
    val providerId: String

    suspend fun generateSuggestions(prompt: String): List<AiSuggestionItem>
}

sealed interface AiUiState {
    data object ComingSoon : AiUiState

    data class Ready(
        val suggestions: List<AiSuggestionItem>,
    ) : AiUiState
}
