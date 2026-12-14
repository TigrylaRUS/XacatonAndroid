package com.example.data.remote.api

import com.example.data.remote.dto.GameGenerateRequestDto
import com.example.data.remote.dto.GameResponseDto
import retrofit2.Response
import retrofit2.http.*

interface GameApi {
    @GET("api/games/feed")
    suspend fun getCommunityGames(@Query("userNickname") userNickname: String?): List<GameResponseDto>

    @GET("api/games/my")
    suspend fun getMyGames(@Query("userNickname") userNickname: String): List<GameResponseDto>

    @POST("api/games/{id}/like")
    suspend fun toggleLike(@Path("id") id: Long, @Query("userNickname") userNickname: String): GameResponseDto

    @POST("api/games/{id}/view")
    suspend fun incrementViews(@Path("id") id: Long): GameResponseDto

    @POST("api/games/generate")
    suspend fun generateGame(@Body request: GameGenerateRequestDto): GameResponseDto

    @POST("api/games/{id}/publish")
    suspend fun publishGame(@Path("id") id: Long, @Query("userNickname") userNickname: String): GameResponseDto

    @POST("api/games/{id}/unpublish")
    suspend fun unpublishGame(@Path("id") id: Long, @Query("userNickname") userNickname: String): GameResponseDto

    @DELETE("api/games/{id}")
    suspend fun deleteGame(@Path("id") id: Long, @Query("userNickname") userNickname: String): Response<Unit>

    @GET("api/games/{id}")
    suspend fun getGameById(@Path("id") id: Long): GameResponseDto
}