package com.example.techreport_mobile.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class VisitationListResponseDto(
    val data: List<VisitationDto>,
    val meta: PaginatorMetaDto
)
