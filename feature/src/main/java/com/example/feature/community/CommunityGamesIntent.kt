package com.example.feature.community

sealed interface CommunityGamesIntent {
    data object LoadGames : CommunityGamesIntent
}