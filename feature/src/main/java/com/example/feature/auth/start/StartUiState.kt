package com.example.feature.auth.start

sealed interface StartNavigation {
    data object ToLogin : StartNavigation
    data object ToCommunityGames : StartNavigation
}

data class StartUiState(
    val isLoading: Boolean = true,
    val navigation: StartNavigation? = null
)