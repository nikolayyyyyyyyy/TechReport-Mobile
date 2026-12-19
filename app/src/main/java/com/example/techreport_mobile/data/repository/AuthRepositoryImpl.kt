package com.example.techreport_mobile.data.repository

import android.util.Log
import com.example.techreport_mobile.data.api.AuthApi
import com.example.techreport_mobile.data.local.TokenManager
import com.example.techreport_mobile.data.dto.ErrorResponseDto
import com.example.techreport_mobile.data.dto.login.LoginRequestDto
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException


class AuthRepositoryImpl(
    private val api: AuthApi,
    private val json: Json,
    private val tokenManager: TokenManager
): AuthRepository {
    override suspend fun login(
        employeeNumber: String,
        password: String
    ): LoginResult {
        return try {
            val response = api.login(LoginRequestDto(
                employeeNumber = employeeNumber,
                password = password
            ))

            if (response.isSuccessful) {
                tokenManager.setToken(response.body()?.token)
                LoginResult.Success
            } else {
                val errorDto = response
                    .errorBody()?.string()?.let { text ->
                        runCatching { json.decodeFromString<ErrorResponseDto>(text) }.getOrNull()
                    }

                val employeeNumberError = errorDto?.errors?.get("employee_number")?.firstOrNull()
                val passwordError = errorDto?.errors?.get("password")?.firstOrNull()

                if(employeeNumberError != null || passwordError != null){
                    LoginResult.Error(
                        employeeNumberError = employeeNumberError,
                        passwordError = passwordError
                    )
                } else {
                    LoginResult.Error(
                        error = errorDto?.message
                    )
                }

            }
        } catch (e: IOException){
            Log.e("AuthRepository", "Няма връзка със сървъра.", e)
            LoginResult.Error(
                error = "Неочаквана грешка"
            )
        } catch (e: SerializationException){
            Log.e("AuthRepository", "Неправилен формат на данните.", e)
            LoginResult.Error(
                error = "Неочаквана грешка"
            )
        }
    }
}