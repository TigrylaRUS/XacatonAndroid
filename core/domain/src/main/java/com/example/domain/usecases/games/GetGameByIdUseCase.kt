package com.example.domain.usecases.games

import com.example.domain.model.Game
import com.example.domain.repository.GameRepository
import javax.inject.Inject

class GetGameByIdUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(id: Long): Result<Game> = repository.getGameById(id)
}