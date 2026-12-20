package com.example.techreport_mobile.data.dto

import kotlinx.serialization.Serializable

// Laravel wraps the collection: { "data": [ ... ] }
@Serializable
data class ConditionListResponseDto(
    val data: List<ConditionDto>
)
