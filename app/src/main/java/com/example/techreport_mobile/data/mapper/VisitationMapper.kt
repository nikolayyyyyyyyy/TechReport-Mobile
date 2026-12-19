package com.example.techreport_mobile.data.mapper

import com.example.techreport_mobile.data.dto.ConditionDto
import com.example.techreport_mobile.data.dto.PlaceDto
import com.example.techreport_mobile.data.dto.PlaceTypeDto
import com.example.techreport_mobile.data.dto.VisitationDto
import com.example.techreport_mobile.data.model.Condition
import com.example.techreport_mobile.data.model.Place
import com.example.techreport_mobile.data.model.PlaceType
import com.example.techreport_mobile.data.model.Visitation

fun VisitationDto.toVisitation(): Visitation = Visitation(
    id = id,
    description = description,
    place = place?.toPlace()!!,
    condition = condition?.toCondition()!!,
    createdAt = createdAt
)

fun PlaceDto.toPlace(): Place = Place(
    id = id,
    name = name,
    city = city,
    street = street,
    postalCode = postalCode,
    number = number,
    contact = contact,
    door = door,
    floor = floor,
    description = description,
    placeType = placeType.toPlaceType()
)

fun PlaceTypeDto.toPlaceType(): PlaceType = PlaceType(
    id = id,
    placeType = placeType
)

fun ConditionDto.toCondition(): Condition = Condition(
    id = id,
    conditionType = conditionType
)