package com.example.techreport_mobile.ui.login

sealed interface LoginEvent {
    data object Success: LoginEvent
}