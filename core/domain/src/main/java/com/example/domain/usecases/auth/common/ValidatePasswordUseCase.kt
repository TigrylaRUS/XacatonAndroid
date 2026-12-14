package com.example.domain.usecases.auth.common

import com.example.domain.result.ValidationResult
import javax.inject.Inject

class ValidatePasswordUseCase @Inject constructor() {

    operator fun invoke(password: String): ValidationResult {
        return when {
            password.isBlank() -> ValidationResult.Error("Введите пароль")
            password.length < 6 -> ValidationResult.Error("Пароль должен быть не меньше 6 символов")
            else -> ValidationResult.Success
        }
    }
}