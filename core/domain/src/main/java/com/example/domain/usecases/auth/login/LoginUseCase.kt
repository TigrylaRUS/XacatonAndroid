package com.example.domain.usecases.auth.login


import com.example.domain.model.AuthResponse
import com.example.domain.model.LoginRequest
import com.example.domain.repository.AuthorizationRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthorizationRepository
) {
    suspend operator fun invoke(nickname: String, password: String): Result<AuthResponse> {
        return repository.login(LoginRequest(nickname, password))
    }
}