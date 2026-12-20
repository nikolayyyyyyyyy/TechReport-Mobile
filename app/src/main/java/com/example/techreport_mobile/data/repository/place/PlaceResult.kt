package com.example.techreport_mobile.data.repository.place

import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.Place

sealed interface PlaceResult {
    data class Success(val places: List<Place>) : PlaceResult
    data class Error(val error: AppError) : PlaceResult
}
