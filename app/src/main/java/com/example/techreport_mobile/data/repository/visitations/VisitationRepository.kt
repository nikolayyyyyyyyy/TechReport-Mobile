package com.example.techreport_mobile.data.repository.visitations

import androidx.paging.PagingData
import com.example.techreport_mobile.data.model.Visitation
import kotlinx.coroutines.flow.Flow

interface VisitationRepository {
    fun getVisitationsStream(): Flow<PagingData<Visitation>>
}