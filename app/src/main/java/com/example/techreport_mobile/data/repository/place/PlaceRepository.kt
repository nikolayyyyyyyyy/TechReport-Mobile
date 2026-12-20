package com.example.techreport_mobile.data.repository.place

interface PlaceRepository {
    suspend fun getCities(): CityResult

    suspend fun getPlaces(cityId: Int): PlaceResult
}
