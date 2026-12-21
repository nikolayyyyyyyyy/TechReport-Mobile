package com.example.techreport_mobile.data.api

import com.example.techreport_mobile.data.dto.CityDto
import com.example.techreport_mobile.data.dto.ListResponseDto
import retrofit2.Response
import retrofit2.http.GET

interface CityApi {
    @GET("cities")
    suspend fun getCities(): Response<ListResponseDto<CityDto>>
}
