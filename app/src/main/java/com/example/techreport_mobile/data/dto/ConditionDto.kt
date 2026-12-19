package com.example.techreport_mobile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ConditionDto(
    val id: Int,
    @SerialName("condition_type")
    val conditionType: String
)