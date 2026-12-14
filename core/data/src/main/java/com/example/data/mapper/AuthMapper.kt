package com.example.data.mapper

import com.example.data.remote.dto.AuthResponseDto
import com.example.data.remote.dto.LoginRequestDto
import com.example.data.remote.dto.RegistrationRequestDto
import com.example.domain.model.AuthResponse
import com.example.domain.model.LoginRequest
import com.example.domain.model.RegistrationRequest

// Domain -> Data
fun LoginRequest.toDto() = LoginRequestDto(username = nickname, password = password)
fun RegistrationRequest.toDto() = RegistrationRequestDto(username = nickname, password = password)

// Data -> Domain
fun AuthResponseDto.toDomain() = AuthResponse(token = token, userId = userId)