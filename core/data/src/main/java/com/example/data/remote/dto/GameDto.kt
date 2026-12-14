package com.example.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameGenerateRequestDto(
    val theme: String,
    val hero: String,
    val goal: String,
    @SerialName("author_nickname") val authorNickname: String
)

@Serializable
data class GameResponseDto(
    val id: Long,
    val title: String,
    @SerialName("author_nickname") val authorNickname: String,
    @SerialName("game_data_json") val gameDataJson: String,
    @SerialName("is_published") val isPublished: Boolean,
    @SerialName("likes_count") val likesCount: Int = 0,
    @SerialName("views_count") val viewsCount: Int = 0,
    @SerialName("is_liked_by_me") val isLikedByMe: Boolean = false, // <-- Новое поле
    @SerialName("hero_image_url") val heroImageUrl: String? = null,
    @SerialName("bg_image_url") val bgImageUrl: String? = null,
    @SerialName("coin_image_url") val coinImageUrl: String? = null
)