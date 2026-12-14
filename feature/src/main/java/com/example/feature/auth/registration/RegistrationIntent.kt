package com.example.feature.auth.registration

sealed interface RegistrationIntent {
    data class NicknameChanged(val value: String) : RegistrationIntent
    data class PasswordChanged(val value: String) : RegistrationIntent
    data class ConfirmPasswordChanged(val value: String) : RegistrationIntent
    data object Submit : RegistrationIntent
    data object NavigateToLogin : RegistrationIntent
}