package com.example.techreport_mobile.data.model

data class Visitation(
    val id: Int,
    val description: String? = null,
    val place: Place,
    val condition: Condition,
    val createdAt: String
)