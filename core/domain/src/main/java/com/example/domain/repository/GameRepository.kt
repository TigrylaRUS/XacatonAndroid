package com.example.domain.repository

import com.example.domain.model.Game

interface GameRepository {
    suspend fun getCommunityGames(userNickname: String?): Result<List<Game>>
    suspend fun getMyGames(userNickname: String): Result<List<Game>>
    suspend fun toggleLike(id: Long, userNickname: String): Result<Game>
    suspend fun incrementViews(id: Long): Result<Game>
    suspend fun generateGame(theme: String, hero: String, goal: String, author: String): Result<Game>
    suspend fun publishGame(id: Long, userNickname: String): Result<Game>
    suspend fun unpublishGame(id: Long, userNickname: String): Result<Game>
    suspend fun deleteGame(id: Long, userNickname: String): Result<Unit>
    suspend fun getGameById(id: Long): Result<Game>
}