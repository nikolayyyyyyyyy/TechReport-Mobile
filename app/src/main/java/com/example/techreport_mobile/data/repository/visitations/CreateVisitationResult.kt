package com.example.techreport_mobile.data.repository.visitations

import com.example.techreport_mobile.data.model.AppError

sealed interface CreateVisitationResult {
    data object Success : CreateVisitationResult
    data class Error(val error: AppError) : CreateVisitationResult
}
