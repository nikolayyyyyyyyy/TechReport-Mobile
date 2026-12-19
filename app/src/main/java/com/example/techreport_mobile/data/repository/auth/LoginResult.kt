package com.example.techreport_mobile.data.repository.auth

import com.example.techreport_mobile.data.model.AppError

sealed interface LoginResult{
    data object Success: LoginResult
    data class Error(
        val employeeNumberError: String? = null,
        val passwordError: String? = null,
        val error: AppError? = null
    ): LoginResult
}