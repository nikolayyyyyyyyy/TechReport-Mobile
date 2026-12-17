package com.example.techreport_mobile.data.dto.login

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    val message: String,
    val token: String
)