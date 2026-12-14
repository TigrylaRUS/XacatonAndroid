package com.example.data.repository

import com.example.data.mapper.toDomain
import com.example.data.remote.api.GameApi
import com.example.data.remote.dto.GameGenerateRequestDto
import com.example.domain.model.Game
import com.example.domain.repository.GameRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GameRepositoryImpl @Inject constructor(
    private val api: GameApi
) : GameRepository {

    override suspend fun getCommunityGames(userNickname: String?): Result<List<Game>> = withContext(Dispatchers.IO) {
        try { Result.success(api.getCommunityGames(userNickname).map { it.toDomain() }) }
        catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getMyGames(userNickname: String): Result<List<Game>> = withContext(Dispatchers.IO) {
        try { Result.success(api.getMyGames(userNickname).map { it.toDomain() }) }
        catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun toggleLike(id: Long, userNickname: String): Result<Game> = withContext(Dispatchers.IO) {
        try { Result.success(api.toggleLike(id, userNickname).toDomain()) }
        catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun incrementViews(id: Long): Result<Game> = withContext(Dispatchers.IO) {
        try { Result.success(api.incrementViews(id).toDomain()) }
        catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun generateGame(theme: String, hero: String, goal: String, author: String): Result<Game> =
        withContext(Dispatchers.IO) {
            try {
                val request = GameGenerateRequestDto(theme, hero, goal, author)
                Result.success(api.generateGame(request).toDomain())
            } catch (e: Exception) { Result.failure(e) }
        }

    override suspend fun publishGame(id: Long, userNickname: String): Result<Game> = withContext(Dispatchers.IO) {
        try { Result.success(api.publishGame(id, userNickname).toDomain()) }
        catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun unpublishGame(id: Long, userNickname: String): Result<Game> = withContext(Dispatchers.IO) {
        try { Result.success(api.unpublishGame(id, userNickname).toDomain()) }
        catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteGame(id: Long, userNickname: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.deleteGame(id, userNickname)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(IllegalStateException("HTTP ${response.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getGameById(id: Long): Result<Game> = withContext(Dispatchers.IO) {
        try { Result.success(api.getGameById(id).toDomain()) }
        catch (e: Exception) { Result.failure(e) }
    }
}