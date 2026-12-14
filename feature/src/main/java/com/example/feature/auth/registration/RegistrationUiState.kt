package com.example.feature.auth.registration

sealed interface RegistrationNavigation {
    data object ToLogin : RegistrationNavigation
    data object ToCommunityGames : RegistrationNavigation
}

data class RegistrationUiState(
    val nickname: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigation: RegistrationNavigation? = null
)