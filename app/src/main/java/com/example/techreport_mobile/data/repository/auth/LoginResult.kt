package com.example.techreport_mobile.data.repository.auth

sealed interface LoginResult{
    data object Success: LoginResult
    data class Error(
        val employeeNumberError: String? = null,
        val passwordError: String? = null,
        val error: String? = null
    ): LoginResult
}