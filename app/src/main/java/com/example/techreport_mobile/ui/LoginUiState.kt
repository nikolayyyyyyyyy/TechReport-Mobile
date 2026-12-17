package com.example.techreport_mobile.ui

data class LoginUiState(
    val employeeNumber: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isPasswordVisible: Boolean = false
){
    val canSubmit: Boolean
        get() = !isLoading
                && employeeNumber.isNotBlank()
                && password.isNotBlank()
}