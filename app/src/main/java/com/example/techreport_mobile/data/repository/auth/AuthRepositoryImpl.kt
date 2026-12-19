package com.example.techreport_mobile.data.repository.auth

import android.util.Log
import com.example.techreport_mobile.data.api.AuthApi
import com.example.techreport_mobile.data.local.TokenManager
import com.example.techreport_mobile.data.dto.ErrorResponseDto
import com.example.techreport_mobile.data.dto.login.LoginRequestDto
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject


class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val json: Json,
    private val tokenManager: TokenManager
): AuthRepository {
    override suspend fun login(
        employeeNumber: String,
        password: String
    ): LoginResult {
        val unexpectedError = "Възникна неочаквана грешка"

        return try {
            val response = api.login(LoginRequestDto(
                employeeNumber = employeeNumber,
                password = password
            ))

            if (response.isSuccessful) {
                val token = response.body()?.token

                if(!token.isNullOrBlank()){
                    tokenManager.setToken(token)
                    LoginResult.Success
                } else {
                    LoginResult.Error(
                        error = "Няма токен"
                    )
                }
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
                        error = errorDto?.message ?: unexpectedError
                    )
                }
            }
        } catch (e: IOException){
            Log.e("AuthRepository", unexpectedError, e)
            LoginResult.Error(
                error = "Неочаквана грешка"
            )
        } catch (e: SerializationException){
            Log.e("AuthRepository", unexpectedError, e)
            LoginResult.Error(
                error = unexpectedError
            )
        }
    }
}