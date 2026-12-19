package com.example.techreport_mobile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VisitationDto(
    val id: Int,
    val description: String? = null,
    val place: PlaceDto? = null,
    val condition: ConditionDto? = null,
    @SerialName("created_at")
    val createdAt: String
)