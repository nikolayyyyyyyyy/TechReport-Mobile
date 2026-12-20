package com.example.techreport_mobile.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CityDto(
    val id: Int,
    val name: String,
    val region: String
)
