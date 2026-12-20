package com.example.techreport_mobile.ui.visitations.create

import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.City
import com.example.techreport_mobile.data.model.Condition
import com.example.techreport_mobile.data.model.Place

data class CreateVisitationUiState(
    // Options for the selects
    val cities: List<City> = emptyList(),
    val places: List<Place> = emptyList(),
    val conditions: List<Condition> = emptyList(),

    // The form
    val cityId: Int? = null,
    val placeId: Int? = null,
    val conditionId: Int? = null,
    val description: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,

    val isLocating: Boolean = false,
    val isSaving: Boolean = false,
    val error: AppError? = null
) {
    val canSave: Boolean
        get() = placeId != null && conditionId != null && !isSaving
}
