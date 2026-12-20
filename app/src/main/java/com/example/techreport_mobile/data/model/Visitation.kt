package com.example.techreport_mobile.data.model

data class Visitation(
    val id: Int,
    val description: String? = null,
    // null when the place / condition was soft-deleted on the server
    val place: Place? = null,
    val condition: Condition? = null,
    val createdAt: String
)
