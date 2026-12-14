package com.example.feature.auth.login

sealed interface LoginIntent {
    data class NicknameChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
    data object NavigateToRegistration : LoginIntent
}