package com.example.techreport_mobile.ui.visitations

sealed interface LogoutEvent {
    data object Success: LogoutEvent
}