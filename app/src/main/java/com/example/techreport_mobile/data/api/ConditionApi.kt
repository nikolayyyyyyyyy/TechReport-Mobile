package com.example.techreport_mobile.data.api

import com.example.techreport_mobile.data.dto.ConditionDto
import com.example.techreport_mobile.data.dto.ListResponseDto
import retrofit2.Response
import retrofit2.http.GET

interface ConditionApi {
    @GET("conditions")
    suspend fun getConditions(): Response<ListResponseDto<ConditionDto>>
}
