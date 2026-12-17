package com.example.techreport_mobile.data.repository

interface AuthRepository{
    suspend fun login(
        employeeNumber: String,
        password: String
    ) : LoginResult
}