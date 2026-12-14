package com.example.feature.community

import com.example.domain.model.Game

data class CommunityGamesUiState(
    val isLoading: Boolean = false,
    val games: List<Game> = emptyList(),
    val errorMessage: String? = null,
    val likedGameIds: Set<Long> = emptySet()
)