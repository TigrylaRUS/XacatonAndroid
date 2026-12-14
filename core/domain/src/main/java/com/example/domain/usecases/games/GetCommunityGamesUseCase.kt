package com.example.domain.usecases.games

import com.example.domain.model.Game
import com.example.domain.repository.GameRepository
import javax.inject.Inject

class GetCommunityGamesUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(userNickname: String): Result<List<Game>> {
        return repository.getCommunityGames(userNickname)
    }
}