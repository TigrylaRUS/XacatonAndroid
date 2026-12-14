package com.example.data.repository

import com.example.data.local.UserSessionManager
import com.example.data.mapper.toDomain
import com.example.data.mapper.toDto
import com.example.data.remote.api.AuthApi
import com.example.domain.model.AuthResponse
import com.example.domain.model.LoginRequest
import com.example.domain.model.RegistrationRequest
import com.example.domain.repository.AuthorizationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthorizationRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val sessionManager: UserSessionManager
) : AuthorizationRepository {

    override suspend fun login(request: LoginRequest): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val responseDto = api.login(request.toDto())
            val domainResponse = responseDto.toDomain()
            sessionManager.saveToken(domainResponse.token)
            sessionManager.saveNickname(request.nickname) // <-- Сохраняем никнейм
            Result.success(domainResponse)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(request: RegistrationRequest): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val responseDto = api.register(request.toDto())
            val domainResponse = responseDto.toDomain()
            sessionManager.saveToken(domainResponse.token)
            sessionManager.saveNickname(request.nickname) // <-- Сохраняем никнейм
            Result.success(domainResponse)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isAuthorized(): Boolean {
        return !sessionManager.getToken().isNullOrBlank()
    }

    override suspend fun getNickname(): String? {
        return sessionManager.getNickname()
    }
}