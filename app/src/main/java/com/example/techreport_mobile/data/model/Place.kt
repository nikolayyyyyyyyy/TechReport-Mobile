package com.example.techreport_mobile.data.model

data class Place(
    val id: Int,
    val name: String,
    val street: String,
    val number: String,
    val postalCode: String,
    val contact: String,
    val door: String? = null,
    val floor: String? = null,
    val description: String? = null,
    val placeType: PlaceType? = null,
    val city: City? = null
)
