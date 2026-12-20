package com.example.techreport_mobile.ui.visitations.index

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.techreport_mobile.R
import com.example.techreport_mobile.data.model.Condition
import com.example.techreport_mobile.data.model.Place
import com.example.techreport_mobile.data.model.Visitation
import androidx.compose.ui.tooling.preview.Preview
import com.example.techreport_mobile.ui.common.PreviewData

@Composable
fun VisitationCard(
    visitation: Visitation,
    modifier: Modifier = Modifier
) {
    val place = visitation.place

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Header: place name + condition
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (place != null) {
                        Text(
                            text = place.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        place.placeType?.let { placeType ->
                            Text(
                                text = placeType.placeType,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        // The place was deleted on the server.
                        Text(
                            text = stringResource(R.string.visitation_deleted_place),
                            style = MaterialTheme.typography.titleMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                visitation.condition?.let { ConditionBadge(condition = it) }
            }

            if (place != null) {
                HorizontalDivider()
                PlaceDetails(place)
            }

            visitation.description?.takeIf { it.isNotBlank() }?.let { description ->
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                text = visitation.createdAt,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
private fun PlaceDetails(place: Place) {
    // "ул. Васил Левски 14, 9700 Шумен" (city part only if the city exists)
    val cityPart = place.city?.let { "${place.postalCode} ${it.name}" } ?: place.postalCode
    Text(
        text = "${place.street} ${place.number}, $cityPart",
        style = MaterialTheme.typography.bodyMedium
    )

    val floorAndDoor = listOfNotNull(
        place.floor?.takeIf { it.isNotBlank() }
            ?.let { stringResource(R.string.visitation_floor, it) },
        place.door?.takeIf { it.isNotBlank() }
            ?.let { stringResource(R.string.visitation_door, it) }
    )
    if (floorAndDoor.isNotEmpty()) {
        Text(
            text = floorAndDoor.joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Text(
        text = stringResource(R.string.visitation_contact, place.contact),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ConditionBadge(condition: Condition) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = condition.conditionType,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VisitationCardPreview() {
    VisitationCard(visitation = PreviewData.visitations[0])
}

@Preview(showBackground = true)
@Composable
private fun VisitationCardWithoutDescriptionPreview() {
    VisitationCard(visitation = PreviewData.visitations[1])
}

@Preview(showBackground = true)
@Composable
private fun VisitationCardDeletedPlacePreview() {
    VisitationCard(visitation = PreviewData.visitationWithDeletedPlace)
}
