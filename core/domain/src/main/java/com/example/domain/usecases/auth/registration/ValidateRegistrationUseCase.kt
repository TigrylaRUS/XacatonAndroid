package com.example.domain.usecases.auth.registration

import com.example.domain.result.ValidationResult
import com.example.domain.usecases.auth.common.ValidateNicknameUseCase
import com.example.domain.usecases.auth.common.ValidatePasswordUseCase
import javax.inject.Inject

class ValidateRegistrationUseCase @Inject constructor(
    private val validateNickname: ValidateNicknameUseCase,
    private val validatePassword: ValidatePasswordUseCase
) {

    operator fun invoke(
        nickname: String,
        password: String,
        confirmPassword: String
    ): ValidationResult {
        val nicknameResult = validateNickname(nickname)
        if (nicknameResult is ValidationResult.Error) return nicknameResult

        val passwordResult = validatePassword(password)
        if (passwordResult is ValidationResult.Error) return passwordResult

        if (password != confirmPassword) {
            return ValidationResult.Error("Пароли не совпадают")
        }

        return ValidationResult.Success
    }
}