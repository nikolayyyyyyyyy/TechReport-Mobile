package com.example.techreport_mobile.ui.visitations.create

import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.Condition
import com.example.techreport_mobile.data.model.Place

data class CreateVisitationUiState(
    // Conditions (loaded once from /conditions)
    val conditions: List<Condition> = emptyList(),
    val isLoadingConditions: Boolean = false,
    val conditionsError: AppError? = null,

    // The form. Nothing is selected when the screen opens -> nullable.
    val selectedConditionId: Int? = null,
    val selectedPlace: Place? = null,
    val description: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
)
