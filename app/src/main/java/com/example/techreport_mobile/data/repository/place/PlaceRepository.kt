package com.example.techreport_mobile.data.repository.place

import com.example.techreport_mobile.data.api.PlaceApi
import com.example.techreport_mobile.data.model.City
import com.example.techreport_mobile.data.model.Place
import com.example.techreport_mobile.data.utils.ApiResult
import com.example.techreport_mobile.data.utils.safeApiCall
import com.example.techreport_mobile.data.utils.toCity
import com.example.techreport_mobile.data.utils.toPlace
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaceRepository @Inject constructor(
    private val api: PlaceApi,
    private val json: Json
) {
    suspend fun getCities(): ApiResult<List<City>> =
        safeApiCall(json, TAG, { api.getCities() }) { body -> body.data.map { it.toCity() } }

    suspend fun getPlaces(cityId: Int): ApiResult<List<Place>> =
        safeApiCall(json, TAG, { api.getPlaces(cityId) }) { body -> body.data.map { it.toPlace() } }

    private companion object {
        const val TAG = "PlaceRepository"
    }
}
