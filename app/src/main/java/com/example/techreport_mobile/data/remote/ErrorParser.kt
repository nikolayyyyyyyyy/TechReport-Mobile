package com.example.techreport_mobile.data.remote

import com.example.techreport_mobile.data.dto.ErrorResponseDto
import kotlinx.serialization.json.Json
import retrofit2.Response

fun Response<*>.parseError(json: Json): ErrorResponseDto? {
    val text = errorBody()?.string() ?: return null
    return runCatching { json.decodeFromString<ErrorResponseDto>(text) }.getOrNull()
}