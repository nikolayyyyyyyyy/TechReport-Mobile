package com.example.techreport_mobile.ui.login

data class LoginUiState(
    val employeeNumber: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val employeeNumberError: String? = null,
    val passwordError: String? = null,
    val error: String? = null
){
    val canSubmit: Boolean
        get() = !isLoading
                && employeeNumber.isNotBlank()
                && password.isNotBlank()
}