package com.example.techreport_mobile.data.repository.visitations

interface VisitationRepository {
    suspend fun getVisitations(page: Int): VisitationsResult
}