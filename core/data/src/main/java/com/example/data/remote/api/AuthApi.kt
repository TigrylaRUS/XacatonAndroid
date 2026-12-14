package com.example.data.remote.api

import com.example.data.remote.dto.AuthResponseDto
import com.example.data.remote.dto.LoginRequestDto
import com.example.data.remote.dto.RegistrationRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("api/auth/register")
    suspend fun register(@Body request: RegistrationRequestDto): AuthResponseDto
}