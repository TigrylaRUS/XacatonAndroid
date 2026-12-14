package com.example.feature.user

import com.example.domain.model.Game

data class UserGamesUiState(
    val isLoading: Boolean = false,
    val games: List<Game> = emptyList(),
    val errorMessage: String? = null,
    val actionInProgressGameId: Long? = null
)