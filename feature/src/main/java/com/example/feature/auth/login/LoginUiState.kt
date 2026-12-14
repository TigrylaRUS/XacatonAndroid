package com.example.feature.auth.login

sealed interface LoginNavigation {
    data object ToRegistration : LoginNavigation
    data object ToCommunityGames : LoginNavigation
}

data class LoginUiState(
    val nickname: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigation: LoginNavigation? = null
)