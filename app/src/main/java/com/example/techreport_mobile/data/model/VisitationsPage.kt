package com.example.techreport_mobile.data.model

data class VisitationsPage(
    val visitations: List<Visitation>,
    val currentPage: Int,
    val lastPage: Int
) {
    val hasNextPage: Boolean
        get() = currentPage < lastPage
}
