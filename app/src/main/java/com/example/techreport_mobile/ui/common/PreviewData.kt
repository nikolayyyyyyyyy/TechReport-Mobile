package com.example.techreport_mobile.ui.common

import com.example.techreport_mobile.data.model.City
import com.example.techreport_mobile.data.model.Condition
import com.example.techreport_mobile.data.model.Place
import com.example.techreport_mobile.data.model.PlaceType
import com.example.techreport_mobile.data.model.Visitation

/** Fake data used only by @Preview functions. */
internal object PreviewData {
    val cities = listOf(
        City(id = 1, name = "София", region = "София-град"),
        City(id = 2, name = "Шумен", region = "Шумен")
    )

    val conditions = listOf(
        Condition(id = 1, conditionType = "Всичко е наред"),
        Condition(id = 2, conditionType = "Има проблем"),
        Condition(id = 3, conditionType = "Трябва поддръжка")
    )

    val places = listOf(
        Place(
            id = 1,
            name = "Офис Орион",
            street = "ул. \"Васил Левски\"",
            number = "14",
            postalCode = "9700",
            contact = "+359888123456",
            floor = "3",
            door = "14А",
            description = "Офис в бизнес сграда с асансьор.",
            placeType = PlaceType(id = 1, placeType = "Офис"),
            city = cities[1]
        ),
        Place(
            id = 2,
            name = "Склад Балкан",
            street = "бул. \"Христо Ботев\"",
            number = "3",
            postalCode = "1000",
            contact = "+359899654321",
            placeType = PlaceType(id = 2, placeType = "Склад"),
            city = cities[0]
        )
    )

    val visitations = listOf(
        Visitation(
            id = 2,
            description = "Сменен рутер, проверена връзката.",
            place = places[0],
            condition = conditions[0],
            createdAt = "2026-12-20 10:30:00"
        ),
        Visitation(
            id = 1,
            description = null,
            place = places[1],
            condition = conditions[1],
            createdAt = "2026-12-19 15:05:00"
        )
    )

    /** A visitation whose place was deleted on the server. */
    val visitationWithDeletedPlace = Visitation(
        id = 3,
        description = "Обектът вече не съществува.",
        place = null,
        condition = conditions[2],
        createdAt = "2026-12-18 09:00:00"
    )
}
