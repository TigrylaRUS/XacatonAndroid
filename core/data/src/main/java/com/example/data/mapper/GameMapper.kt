package com.example.data.mapper

import com.example.data.remote.dto.GameResponseDto
import com.example.domain.model.Game

fun GameResponseDto.toDomain(): Game {
    return Game(
        id = id,
        title = title,
        authorNickname = authorNickname,
        gameDataJson = gameDataJson,
        isPublished = isPublished,
        likesCount = likesCount,
        viewsCount = viewsCount,
        isLikedByMe = isLikedByMe, // <-- Маппим
        heroImageUrl = heroImageUrl,
        bgImageUrl = bgImageUrl,
        coinImageUrl = coinImageUrl
    )
}