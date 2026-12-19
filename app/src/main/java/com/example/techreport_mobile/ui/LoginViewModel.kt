package com.example.techreport_mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.techreport_mobile.data.repository.AuthRepository
import com.example.techreport_mobile.data.repository.LoginResult
import com.example.techreport_mobile.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LoginViewModel(
                    authRepository = AppContainer.authRepository
                )
            }
        }
    }
}