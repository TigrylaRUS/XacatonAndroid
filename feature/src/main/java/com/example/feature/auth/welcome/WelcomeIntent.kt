package com.example.feature.auth.welcome

sealed interface WelcomeIntent {
    data object NavigateToLogin : WelcomeIntent
    data object NavigationHandled : WelcomeIntent
}