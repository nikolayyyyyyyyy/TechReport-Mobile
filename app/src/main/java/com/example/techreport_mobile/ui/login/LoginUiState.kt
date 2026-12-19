package com.example.techreport_mobile.ui.login

import com.example.techreport_mobile.data.model.AppError

data class LoginUiState(
    val employeeNumber: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val employeeNumberError: String? = null,
    val passwordError: String? = null,
    val error: AppError? = null
){
    val canSubmit: Boolean
        get() = !isLoading
                && employeeNumber.isNotBlank()
                && password.isNotBlank()
}