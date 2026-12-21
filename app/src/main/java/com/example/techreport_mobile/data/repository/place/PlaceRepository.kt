package com.example.techreport_mobile.data.repository.place

interface PlaceRepository {
    suspend fun getPlaces(cityId: Int): PlaceResult
}
