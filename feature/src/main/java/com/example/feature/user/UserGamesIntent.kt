package com.example.feature.user

sealed interface UserGamesIntent {
    data object LoadGames : UserGamesIntent
}