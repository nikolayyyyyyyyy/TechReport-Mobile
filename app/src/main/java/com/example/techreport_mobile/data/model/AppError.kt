package com.example.techreport_mobile.data.model

sealed interface AppError {
    data object NoConnection: AppError
    data object Unexpected: AppError
    data class Server(val message: String): AppError
}