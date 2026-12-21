package com.example.techreport_mobile.data.model

data class Visitation(
    val id: Int,
    val description: String? = null,
    val place: Place? = null,
    val condition: Condition? = null,
    val createdAt: String
)
