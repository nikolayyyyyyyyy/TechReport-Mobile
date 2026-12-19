package com.example.techreport_mobile.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.techreport_mobile.data.repository.auth.AuthRepository
import com.example.techreport_mobile.data.repository.auth.LoginResult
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
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    private val _events = Channel<LoginEvent>()
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    val events = _events.receiveAsFlow()

    fun onEmployeeNumberChange(value: String){
        _uiState.update { it.copy(
            employeeNumber = value,
            error = null,
            employeeNumberError = null
        ) }
    }

    fun onPasswordChange(value: String){
        _uiState.update { it.copy(
            password = value,
            error = null,
            passwordError = null
        ) }
    }

    fun onTogglePasswordVisibility(){
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLoginClick(){
        if(_uiState.value.canSubmit){
            viewModelScope.launch {
                _uiState.update { it.copy(
                    isLoading = true,
                    error = null,
                    employeeNumberError = null,
                    passwordError = null
                ) }

                when (val result = authRepository.login(
                    _uiState.value.employeeNumber,
                    _uiState.value.password
                )) {
                    is LoginResult.Success -> {
                        _events.send(LoginEvent.Success)
                    }
                    is LoginResult.Error -> _uiState.update { it.copy(
                        error = result.error,
                        employeeNumberError = result.employeeNumberError,
                        passwordError = result.passwordError
                    ) }
                }
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}