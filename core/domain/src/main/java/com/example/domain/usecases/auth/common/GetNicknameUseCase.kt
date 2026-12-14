package com.example.domain.usecases.auth.common

import com.example.domain.repository.AuthorizationRepository
import javax.inject.Inject

class GetNicknameUseCase @Inject constructor(
    private val repository: AuthorizationRepository
) {
    suspend operator fun invoke(): String? {
        return repository.getNickname()
    }
}