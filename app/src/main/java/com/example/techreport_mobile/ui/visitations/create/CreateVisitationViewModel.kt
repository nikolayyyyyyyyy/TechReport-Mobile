package com.example.techreport_mobile.ui.visitations.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.techreport_mobile.data.repository.condition.ConditionRepository
import com.example.techreport_mobile.data.repository.condition.ConditionResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateVisitationViewModel @Inject constructor(
    private val conditionRepository: ConditionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateVisitationUiState())
    val uiState: StateFlow<CreateVisitationUiState> = _uiState.asStateFlow()

    init {
        loadConditions()
    }

    /** Called on screen open and by "Try again". */
    fun loadConditions() {
        if (_uiState.value.isLoadingConditions) return

        _uiState.update { it.copy(isLoadingConditions = true, conditionsError = null) }

        viewModelScope.launch {
            when (val result = conditionRepository.getConditions()) {
                is ConditionResult.Success -> _uiState.update {
                    it.copy(conditions = result.conditions)
                }

                is ConditionResult.Error -> _uiState.update {
                    it.copy(conditionsError = result.error)
                }
            }
            _uiState.update { it.copy(isLoadingConditions = false) }
        }
    }

    fun onConditionSelected(conditionId: Int) {
        _uiState.update { it.copy(selectedConditionId = conditionId) }
    }
}
