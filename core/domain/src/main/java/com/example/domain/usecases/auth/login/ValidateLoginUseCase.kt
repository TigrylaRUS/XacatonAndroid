package com.example.domain.usecases.auth.login

import com.example.domain.result.ValidationResult
import javax.inject.Inject

class ValidateLoginUseCase @Inject constructor() {

    operator fun invoke(nickname: String, password: String): ValidationResult {
        return when {
            nickname.isBlank() || password.isBlank() -> {
                ValidationResult.Error("Заполни все поля")
            }
            else -> ValidationResult.Success
        }
    }
}