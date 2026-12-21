package com.example.techreport_mobile.ui.visitations.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.techreport_mobile.data.repository.city.CityRepository
import com.example.techreport_mobile.data.repository.city.CityResult
import com.example.techreport_mobile.data.repository.condition.ConditionRepository
import com.example.techreport_mobile.data.repository.condition.ConditionResult
import com.example.techreport_mobile.data.repository.place.PlaceRepository
import com.example.techreport_mobile.data.repository.place.PlaceResult
import com.example.techreport_mobile.data.repository.visitations.CreateVisitationResult
import com.example.techreport_mobile.data.repository.visitations.VisitationRepository
import com.example.techreport_mobile.data.utils.LocationProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateVisitationViewModel @Inject constructor(
    private val cityRepository: CityRepository,
    private val conditionRepository: ConditionRepository,
    private val placeRepository: PlaceRepository,
    private val visitationRepository: VisitationRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateVisitationUiState())
    val uiState: StateFlow<CreateVisitationUiState> = _uiState.asStateFlow()

    /** One-time event: saved -> go back. */
    private val _saved = Channel<Unit>()
    val saved = _saved.receiveAsFlow()

    init {
        loadOptions()
    }

    /** Cities and conditions for the selects. Also used by "Try again". */
    fun loadOptions() {
        _uiState.update { it.copy(error = null) }
        viewModelScope.launch {
            when (val result = cityRepository.getCities()) {
                is CityResult.Success -> _uiState.update { it.copy(cities = result.cities) }
                is CityResult.Error -> _uiState.update { it.copy(error = result.error) }
            }
        }
        viewModelScope.launch {
            when (val result = conditionRepository.getConditions()) {
                is ConditionResult.Success -> _uiState.update { it.copy(conditions = result.conditions) }
                is ConditionResult.Error -> _uiState.update { it.copy(error = result.error) }
            }
        }
    }

    fun onCitySelected(cityId: Int) {
        // New city -> the old place is no longer valid.
        _uiState.update { it.copy(cityId = cityId, placeId = null, places = emptyList()) }
        viewModelScope.launch {
            when (val result = placeRepository.getPlaces(cityId)) {
                is PlaceResult.Success -> _uiState.update { it.copy(places = result.places) }
                is PlaceResult.Error -> _uiState.update { it.copy(error = result.error) }
            }
        }
    }

    fun onPlaceSelected(placeId: Int) = _uiState.update { it.copy(placeId = placeId) }

    fun onConditionSelected(conditionId: Int) = _uiState.update { it.copy(conditionId = conditionId) }

    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value.take(255)) }

    /** Called by the screen after asking for the location permission. */
    fun onLocationPermissionResult(granted: Boolean) {
        if (!granted) return
        _uiState.update { it.copy(isLocating = true) }
        viewModelScope.launch {
            val location = locationProvider.getLocation()
            _uiState.update {
                it.copy(
                    latitude = location?.latitude,
                    longitude = location?.longitude,
                    isLocating = false
                )
            }
        }
    }

    fun onSaveClick() {
        val state = _uiState.value
        if (!state.canSave) return
        val placeId = state.placeId ?: return
        val conditionId = state.conditionId ?: return

        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val result = visitationRepository.createVisitation(
                placeId = placeId,
                conditionId = conditionId,
                description = state.description.trim().ifBlank { null },
                latitude = state.latitude,
                longitude = state.longitude
            )
            when (result) {
                is CreateVisitationResult.Success -> _saved.send(Unit)
                is CreateVisitationResult.Error -> _uiState.update { it.copy(isSaving = false, error = result.error) }
            }
        }
    }
}
