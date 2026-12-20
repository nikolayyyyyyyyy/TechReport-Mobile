package com.example.techreport_mobile.data.api

import com.example.techreport_mobile.data.dto.VisitationListResponseDto
import com.example.techreport_mobile.data.dto.StoreVisitationRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Query

interface VisitationApi {
    @GET("visitations")
    suspend fun getVisitations(
        @Query("page") page: Int
    ): Response<VisitationListResponseDto>

    @POST("visitations")
    suspend fun createVisitation(@Body request: StoreVisitationRequestDto): Response<Unit>
}
