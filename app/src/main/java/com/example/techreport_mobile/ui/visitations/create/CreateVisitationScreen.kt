package com.example.techreport_mobile.ui.visitations.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.techreport_mobile.R
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.Condition
import com.example.techreport_mobile.ui.common.ErrorWithRetry
import com.example.techreport_mobile.ui.common.asString

@Composable
fun CreateVisitationScreen(
    onBack: () -> Unit,
    viewModel: CreateVisitationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CreateVisitationContent(
        uiState = uiState,
        onBack = onBack,
        onConditionSelected = viewModel::onConditionSelected,
        onRetryConditions = viewModel::loadConditions
    )
}

@Composable
fun CreateVisitationContent(
    uiState: CreateVisitationUiState,
    onBack: () -> Unit,
    onConditionSelected: (Int) -> Unit,
    onRetryConditions: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header: back + title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.back))
            }
            Text(
                text = stringResource(R.string.create_visitation_title),
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }

        ConditionsSection(
            uiState = uiState,
            onConditionSelected = onConditionSelected,
            onRetry = onRetryConditions
        )
    }
}

@Composable
private fun ConditionsSection(
    uiState: CreateVisitationUiState,
    onConditionSelected: (Int) -> Unit,
    onRetry: () -> Unit
) {
    when {
        uiState.isLoadingConditions -> {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionTitle()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        uiState.conditionsError != null -> {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionTitle()
                ErrorWithRetry(
                    message = uiState.conditionsError.asString(),
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // The field's label already says "Констатация", no separate title needed.
        else -> ConditionsDropdown(
            conditions = uiState.conditions,
            selectedConditionId = uiState.selectedConditionId,
            onConditionSelected = onConditionSelected
        )
    }
}

@Composable
private fun SectionTitle() {
    Text(
        text = stringResource(R.string.condition_label),
        style = MaterialTheme.typography.titleMedium
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConditionsDropdown(
    conditions: List<Condition>,
    selectedConditionId: Int?,
    onConditionSelected: (Int) -> Unit
) {
    // Open / closed is purely visual state, so it lives here and not in the ViewModel.
    var expanded by remember { mutableStateOf(false) }
    val selected = conditions.find { it.id == selectedConditionId }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selected?.conditionType ?: "",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(stringResource(R.string.condition_label)) },
            placeholder = { Text(stringResource(R.string.condition_placeholder)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                // Tells the menu to open under this field.
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            conditions.forEach { condition ->
                DropdownMenuItem(
                    text = { Text(condition.conditionType) },
                    leadingIcon = {
                        // onClick = null: the whole menu item handles the click.
                        RadioButton(
                            selected = condition.id == selectedConditionId,
                            onClick = null
                        )
                    },
                    onClick = {
                        onConditionSelected(condition.id)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

// ---------- Previews ----------

private val previewConditions = listOf(
    Condition(id = 1, conditionType = "Всичко е наред"),
    Condition(id = 2, conditionType = "Има проблем"),
    Condition(id = 3, conditionType = "Трябва поддръжка")
)

@Preview(showBackground = true)
@Composable
private fun CreateVisitationPreview() {
    CreateVisitationContent(
        uiState = CreateVisitationUiState(
            conditions = previewConditions,
            selectedConditionId = 2
        ),
        onBack = {}, onConditionSelected = {}, onRetryConditions = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun CreateVisitationErrorPreview() {
    CreateVisitationContent(
        uiState = CreateVisitationUiState(conditionsError = AppError.NoConnection),
        onBack = {}, onConditionSelected = {}, onRetryConditions = {}
    )
}
