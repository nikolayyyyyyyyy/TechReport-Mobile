package com.example.techreport_mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmployeeNumberChange(value: String){
        _uiState.update { it.copy(
            employeeNumber = value,
            error = null
        ) }
    }

    fun onPasswordChange(value: String){
        _uiState.update { it.copy(
            password = value,
            error = null
        ) }
    }

    fun onTogglePasswordVisibility(){
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLoginClick(){
        if(_uiState.value.canSubmit){
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                delay(1500.milliseconds)

                if(_uiState.value.employeeNumber != "1234"
                    || _uiState.value.password != "admin"){
                    _uiState.update { it.copy(error = "Грешен номер или парола.") }
                }

                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}