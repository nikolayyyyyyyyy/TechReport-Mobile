package com.example.techreport_mobile.di

import com.example.techreport_mobile.data.api.RetrofitClient
import com.example.techreport_mobile.data.local.TokenManager
import com.example.techreport_mobile.data.repository.AuthRepository
import com.example.techreport_mobile.data.repository.AuthRepositoryImpl

object AppContainer {
    val tokenManager = TokenManager()
    val authRepository: AuthRepository = AuthRepositoryImpl(
        api = RetrofitClient.authApi,
        json = RetrofitClient.json,
        tokenManager = tokenManager
    )
}