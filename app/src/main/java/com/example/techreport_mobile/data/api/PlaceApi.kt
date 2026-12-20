package com.example.techreport_mobile.data.api

import com.example.techreport_mobile.data.dto.CityDto
import com.example.techreport_mobile.data.dto.ListResponseDto
import com.example.techreport_mobile.data.dto.PlaceDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PlaceApi {
    @GET("cities")
    suspend fun getCities(): Response<ListResponseDto<CityDto>>

    @GET("places")
    suspend fun getPlaces(@Query("city_id") cityId: Int): Response<ListResponseDto<PlaceDto>>
}
