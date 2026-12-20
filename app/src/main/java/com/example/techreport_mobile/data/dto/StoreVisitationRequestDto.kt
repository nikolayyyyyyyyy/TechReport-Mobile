package com.example.techreport_mobile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StoreVisitationRequestDto(
    @SerialName("place_id")
    val placeId: Int,
    @SerialName("condition_id")
    val conditionId: Int,
    val description: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
