package com.example.domain.usecases.auth.common

import com.example.domain.result.ValidationResult
import javax.inject.Inject

class ValidateNicknameUseCase @Inject constructor() {

    operator fun invoke(nickname: String): ValidationResult {
        return when {
            nickname.isBlank() -> ValidationResult.Error("Введите никнейм")
            nickname.length < 3 -> ValidationResult.Error("Никнейм должен быть не меньше 3 символов")
            nickname.length > 16 -> ValidationResult.Error("Никнейм должен быть не больше 16 символов")
            !nickname.matches(Regex("^[a-zA-Zа-яА-Я0-9_]+$")) -> {
                ValidationResult.Error("Только буквы, цифры и _")
            }
            else -> ValidationResult.Success
        }
    }
}