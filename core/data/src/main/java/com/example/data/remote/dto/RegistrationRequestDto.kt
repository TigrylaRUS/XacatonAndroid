package com.example.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegistrationRequestDto(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String
)