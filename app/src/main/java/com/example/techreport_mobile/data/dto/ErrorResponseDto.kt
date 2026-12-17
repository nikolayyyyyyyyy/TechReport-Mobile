package com.example.techreport_mobile.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponseDto(
    val message: String,
    val errors: Map<String, List<String>>? = null
)