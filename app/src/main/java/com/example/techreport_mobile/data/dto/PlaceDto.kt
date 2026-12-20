package com.example.techreport_mobile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaceDto(
    val id: Int,
    val name: String,
    val street: String,
    val number: String,
    @SerialName("postal_code")
    val postalCode: String,
    val contact: String,
    val door: String? = null,
    val floor: String? = null,
    val description: String? = null,
    // null when the place type / city was soft-deleted, missing when not loaded
    @SerialName("place_type")
    val placeType: PlaceTypeDto? = null,
    val city: CityDto? = null
)
