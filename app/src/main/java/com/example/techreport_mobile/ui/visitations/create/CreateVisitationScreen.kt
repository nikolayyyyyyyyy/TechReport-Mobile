package com.example.techreport_mobile.ui.visitations.create

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.techreport_mobile.R
import com.example.techreport_mobile.ui.common.asString
import androidx.compose.ui.tooling.preview.Preview
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.ui.common.PreviewData

@Composable
fun CreateVisitationScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CreateVisitationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.saved.collect { onSaved() }
    }

    // Ask for location when the screen opens. Without permission we just save without GPS.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result -> viewModel.onLocationPermissionResult(result.values.any { it }) }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    CreateVisitationContent(
        uiState = uiState,
        onBack = onBack,
        onCitySelected = viewModel::onCitySelected,
        onPlaceSelected = viewModel::onPlaceSelected,
        onConditionSelected = viewModel::onConditionSelected,
        onDescriptionChange = viewModel::onDescriptionChange,
        onRetry = viewModel::loadOptions,
        onSaveClick = viewModel::onSaveClick
    )
}

/** Only draws the form: no ViewModel, so it works in @Preview. */
@Composable
fun CreateVisitationContent(
    uiState: CreateVisitationUiState,
    onBack: () -> Unit,
    onCitySelected: (Int) -> Unit,
    onPlaceSelected: (Int) -> Unit,
    onConditionSelected: (Int) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onRetry: () -> Unit,
    onSaveClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Text(
                text = stringResource(R.string.create_visitation_title),
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }

        Select(
            label = stringResource(R.string.city_label),
            options = uiState.cities.map { it.id to it.name },
            selectedId = uiState.cityId,
            onSelect = onCitySelected
        )

        Select(
            label = stringResource(R.string.place_label),
            options = uiState.places.map { it.id to "${it.name}, ${it.street} ${it.number}" },
            selectedId = uiState.placeId,
            onSelect = onPlaceSelected,
            enabled = uiState.cityId != null
        )

        Select(
            label = stringResource(R.string.condition_label),
            options = uiState.conditions.map { it.id to it.conditionType },
            selectedId = uiState.conditionId,
            onSelect = onConditionSelected
        )

        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            label = { Text(stringResource(R.string.description_label)) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = when {
                uiState.isLocating -> stringResource(R.string.location_searching)
                uiState.latitude != null && uiState.longitude != null ->
                    stringResource(R.string.location_found, uiState.latitude!!, uiState.longitude!!)
                else -> stringResource(R.string.location_none)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        uiState.error?.let { error ->
            Text(text = error.asString(), color = MaterialTheme.colorScheme.error)
            // "Try again" only when the options did not load (not for save errors).
            if (uiState.cities.isEmpty() || uiState.conditions.isEmpty()) {
                OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }
        }

        Button(
            onClick = onSaveClick,
            enabled = uiState.canSave,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.save))
            }
        }
    }
}

/** Material 3 "select": a read-only field that opens a menu. Options are (id, text). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Select(
    label: String,
    options: List<Pair<Int, String>>,
    selectedId: Int?,
    onSelect: (Int) -> Unit,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it }
    ) {
        OutlinedTextField(
            value = options.find { it.first == selectedId }?.second ?: "",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (id, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onSelect(id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateVisitationEmptyPreview() {
    CreateVisitationContent(
        uiState = CreateVisitationUiState(
            cities = PreviewData.cities,
            conditions = PreviewData.conditions,
            isLocating = true
        ),
        onBack = {}, onCitySelected = {}, onPlaceSelected = {}, onConditionSelected = {},
        onDescriptionChange = {}, onRetry = {}, onSaveClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun CreateVisitationFilledPreview() {
    CreateVisitationContent(
        uiState = CreateVisitationUiState(
            cities = PreviewData.cities,
            places = PreviewData.places,
            conditions = PreviewData.conditions,
            cityId = 2,
            placeId = 1,
            conditionId = 2,
            description = "Сменен рутер.",
            latitude = 43.27064,
            longitude = 26.92290
        ),
        onBack = {}, onCitySelected = {}, onPlaceSelected = {}, onConditionSelected = {},
        onDescriptionChange = {}, onRetry = {}, onSaveClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun CreateVisitationErrorPreview() {
    CreateVisitationContent(
        uiState = CreateVisitationUiState(error = AppError.NoConnection),
        onBack = {}, onCitySelected = {}, onPlaceSelected = {}, onConditionSelected = {},
        onDescriptionChange = {}, onRetry = {}, onSaveClick = {}
    )
}
