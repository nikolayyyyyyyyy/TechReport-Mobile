package com.example.techreport_mobile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaceDto(
    val id: Int,
    val name: String,
    val city: String,
    val street: String,
    @SerialName("postal_code")
    val postalCode: String,
    val number: String,
    val contact: String,
    val door: String?,
    val floor: String?,
    val description: String?,
    @SerialName("place_type")
    val placeType: PlaceTypeDto
)