package com.example.techreport_mobile.data.repository.visitations

import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.VisitationsPage

sealed interface VisitationsResult {
    data class Success(val page: VisitationsPage): VisitationsResult
    data class Error(val error: AppError): VisitationsResult
}