package com.example.techreport_mobile.data.utils

import com.example.techreport_mobile.data.dto.CityDto
import com.example.techreport_mobile.data.dto.ConditionDto
import com.example.techreport_mobile.data.dto.PlaceDto
import com.example.techreport_mobile.data.dto.PlaceTypeDto
import com.example.techreport_mobile.data.dto.VisitationDto
import com.example.techreport_mobile.data.model.City
import com.example.techreport_mobile.data.model.Condition
import com.example.techreport_mobile.data.model.Place
import com.example.techreport_mobile.data.model.PlaceType
import com.example.techreport_mobile.data.model.Visitation

fun VisitationDto.toVisitation(): Visitation = Visitation(
    id = id,
    description = description,
    place = place?.toPlace(),
    condition = condition?.toCondition(),
    createdAt = createdAt
)

fun PlaceDto.toPlace(): Place = Place(
    id = id,
    name = name,
    street = street,
    number = number,
    postalCode = postalCode,
    contact = contact,
    door = door,
    floor = floor,
    description = description,
    placeType = placeType?.toPlaceType(),
    city = city?.toCity()
)

fun CityDto.toCity(): City = City(
    id = id,
    name = name,
    region = region
)

fun PlaceTypeDto.toPlaceType(): PlaceType = PlaceType(
    id = id,
    placeType = placeType
)

fun ConditionDto.toCondition(): Condition = Condition(
    id = id,
    conditionType = conditionType
)
