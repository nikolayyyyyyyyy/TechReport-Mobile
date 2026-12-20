package com.example.techreport_mobile.data.repository.condition

import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.Condition

sealed interface ConditionResult {
    data class Success(val conditions: List<Condition>) : ConditionResult
    data class Error(val error: AppError) : ConditionResult
}
