package com.example.techreport_mobile.data.api

import com.example.techreport_mobile.data.dto.login.LoginRequestDto
import com.example.techreport_mobile.data.dto.login.LoginResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<LoginResponseDto>

    @POST("logout")
    suspend fun logout(): Response<Unit>
}