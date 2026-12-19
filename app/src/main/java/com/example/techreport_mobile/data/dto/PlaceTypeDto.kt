package com.example.techreport_mobile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaceTypeDto(
    val id: Int,
    @SerialName("place_type")
    val placeType: String
)