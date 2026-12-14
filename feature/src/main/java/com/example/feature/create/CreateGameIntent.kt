package com.example.feature.create

sealed interface CreateGameIntent {
    data class ThemeChanged(val value: String) : CreateGameIntent
    data class HeroChanged(val value: String) : CreateGameIntent
    data class GoalChanged(val value: String) : CreateGameIntent
    data object NextStep : CreateGameIntent
    data object PreviousStep : CreateGameIntent
    data object Submit : CreateGameIntent
}