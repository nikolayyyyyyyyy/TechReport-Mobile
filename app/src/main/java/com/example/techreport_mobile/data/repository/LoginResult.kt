package com.example.techreport_mobile.data.repository

sealed interface LoginResult{
    data class Success(val token: String): LoginResult
    data class Error(val message: String): LoginResult
}