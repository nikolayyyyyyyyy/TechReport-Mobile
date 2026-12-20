package com.example.techreport_mobile.ui.visitations.index

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.techreport_mobile.data.model.Visitation
import com.example.techreport_mobile.data.repository.auth.AuthRepository
import com.example.techreport_mobile.data.repository.visitations.VisitationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VisitationsViewModel @Inject constructor(
    visitationRepository: VisitationRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // The list: Paging takes care of it.
    val visitations: Flow<PagingData<Visitation>> = visitationRepository
        .getVisitationsStream()
        .cachedIn(viewModelScope)

    // Everything else on the screen.
    private val _uiState = MutableStateFlow(VisitationsUiState())
    val uiState: StateFlow<VisitationsUiState> = _uiState.asStateFlow()

    // One-time events (navigation).
    private val _events = Channel<LogoutEvent>()
    val events = _events.receiveAsFlow()

    fun onLogoutClick() {
        if (_uiState.value.isLoggingOut) return

        _uiState.update { it.copy(isLoggingOut = true) }

        viewModelScope.launch {
            authRepository.logout()
            // isLoggingOut stays true: we are leaving the screen anyway.
            _events.send(LogoutEvent.Success)
        }
    }
}
