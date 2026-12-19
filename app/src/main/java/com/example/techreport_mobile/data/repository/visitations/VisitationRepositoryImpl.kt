package com.example.techreport_mobile.data.repository.visitations

import com.example.techreport_mobile.data.api.VisitationApi
import kotlinx.serialization.json.Json
import javax.inject.Inject

class VisitationRepositoryImpl @Inject constructor(
    private val visitationApi: VisitationApi,
    private val json: Json
): VisitationRepository {

    override suspend fun getVisitations(): VisitationsResult {
        TODO("Not yet implemented")
    }
}