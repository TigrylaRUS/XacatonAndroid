package com.example.domain.repository

import com.example.domain.model.AuthResponse
import com.example.domain.model.LoginRequest
import com.example.domain.model.RegistrationRequest

interface AuthorizationRepository {
    suspend fun login(request: LoginRequest): Result<AuthResponse>
    suspend fun register(request: RegistrationRequest): Result<AuthResponse>
    suspend fun isAuthorized(): Boolean
    suspend fun getNickname(): String?
}