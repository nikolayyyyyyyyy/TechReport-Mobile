package com.example.techreport_mobile.data.repository.visitations

sealed interface VisitationsResult {
    data class Error(val message: String): VisitationsResult
}