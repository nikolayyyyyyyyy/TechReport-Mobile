package com.example.techreport_mobile.data.dto.login

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    @SerialName("employee_number")
    val employeeNumber: String,
    val password: String
)