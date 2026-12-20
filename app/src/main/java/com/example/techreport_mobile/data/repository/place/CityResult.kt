package com.example.techreport_mobile.data.repository.place

import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.City

sealed interface CityResult {
    data class Success(val cities: List<City>) : CityResult
    data class Error(val error: AppError) : CityResult
}
