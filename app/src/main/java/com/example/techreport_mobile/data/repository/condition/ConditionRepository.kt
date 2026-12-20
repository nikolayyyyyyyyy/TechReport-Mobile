package com.example.techreport_mobile.data.repository.condition

interface ConditionRepository {
    suspend fun getConditions(): ConditionResult
}