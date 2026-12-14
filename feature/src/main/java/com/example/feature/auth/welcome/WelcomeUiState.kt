package com.example.feature.auth.welcome

sealed interface WelcomeNavigation {
    data object ToLogin : WelcomeNavigation
}

data class WelcomeUiState(
    val navigation: WelcomeNavigation? = null
)