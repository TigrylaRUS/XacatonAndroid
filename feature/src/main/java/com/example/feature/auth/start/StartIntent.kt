package com.example.feature.auth.start

sealed interface StartIntent {
    data object CheckSession : StartIntent
    data object NavigationHandled : StartIntent
}