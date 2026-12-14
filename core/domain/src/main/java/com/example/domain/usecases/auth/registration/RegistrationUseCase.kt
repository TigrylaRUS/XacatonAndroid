package com.example.domain.usecases.auth.registration

import com.example.domain.model.AuthResponse
import com.example.domain.model.RegistrationRequest
import com.example.domain.repository.AuthorizationRepository
import javax.inject.Inject

class RegistrationUseCase @Inject constructor(
    private val repository: AuthorizationRepository
) {
    suspend operator fun invoke(nickname: String, password: String): Result<AuthResponse> {
        return repository.register(RegistrationRequest(nickname, password))
    }
}