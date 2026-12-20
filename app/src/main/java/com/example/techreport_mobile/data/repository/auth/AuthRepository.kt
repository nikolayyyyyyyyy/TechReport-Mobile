package com.example.techreport_mobile.data.repository.auth

interface AuthRepository{
    suspend fun login(
        employeeNumber: String,
        password: String
    ) : LoginResult

    suspend fun logout()
}