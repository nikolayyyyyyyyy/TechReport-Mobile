package com.example.techreport_mobile.data.dto

import kotlinx.serialization.Serializable

/** Laravel resource collections: { "data": [ ... ] } */
@Serializable
data class ListResponseDto<T>(
    val data: List<T>
)
