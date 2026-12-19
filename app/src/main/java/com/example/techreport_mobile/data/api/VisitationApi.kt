package com.example.techreport_mobile.data.api

import com.example.techreport_mobile.data.dto.VisitationListResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface VisitationApi {
    @GET("visitations")
    suspend fun getVisitations(
        @Query("page") page: Int
    ): Response<VisitationListResponseDto>
}