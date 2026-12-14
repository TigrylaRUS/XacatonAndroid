package com.example.domain.model

data class Game(
    val id: Long,
    val title: String,
    val authorNickname: String,
    val gameDataJson: String,
    val isPublished: Boolean,
    val likesCount: Int = 0,
    val viewsCount: Int = 0,
    val isLikedByMe: Boolean = false, // <-- Новое поле
    val heroImageUrl: String? = null,
    val bgImageUrl: String? = null,
    val coinImageUrl: String? = null
)