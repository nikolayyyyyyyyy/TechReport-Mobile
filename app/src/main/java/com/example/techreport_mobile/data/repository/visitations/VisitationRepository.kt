package com.example.techreport_mobile.data.repository.visitations

import androidx.paging.PagingData
import com.example.techreport_mobile.data.dto.StoreVisitationRequestDto
import com.example.techreport_mobile.data.utils.ApiResult
import com.example.techreport_mobile.data.model.Visitation
import kotlinx.coroutines.flow.Flow

interface VisitationRepository {
    fun getVisitationsStream(): Flow<PagingData<Visitation>>

    suspend fun createVisitation(request: StoreVisitationRequestDto): ApiResult<Unit>
}