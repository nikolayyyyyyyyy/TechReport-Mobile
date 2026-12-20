package com.example.techreport_mobile.ui.visitations.index

sealed interface LogoutEvent {
    data object Success: LogoutEvent
}