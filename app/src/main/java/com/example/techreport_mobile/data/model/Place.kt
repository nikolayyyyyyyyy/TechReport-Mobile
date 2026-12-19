package com.example.techreport_mobile.data.model

data class Place(
    val id: Int,
    val name: String,
    val city: String,
    val street: String,
    val postalCode: String,
    val number: String,
    val contact: String,
    val door: String? = null,
    val floor: String? = null,
    val description: String? = null,
    val placeType: PlaceType
)
