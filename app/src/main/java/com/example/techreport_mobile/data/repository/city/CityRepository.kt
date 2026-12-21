package com.example.techreport_mobile.data.repository.city

interface CityRepository {
    suspend fun getCities(): CityResult
}
