package com.example.techreport_mobile.data.repository.auth

import android.util.Log
import com.example.techreport_mobile.data.api.AuthApi
import com.example.techreport_mobile.data.dto.login.LoginRequestDto
import com.example.techreport_mobile.data.utils.TokenManager
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.utils.parseError
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val json: Json,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(
        employeeNumber: String,
        password: String
    ): LoginResult {
        return try {
            val response = api.login(
                LoginRequestDto(
                    employeeNumber = employeeNumber,
                    password = password
                )
            )

            if (response.isSuccessful) {
                val token = response.body()?.token
                if (token.isNullOrBlank()) {
                    Log.e(TAG, "Successful login response without token")
                    return LoginResult.Error(error = AppError.Unexpected)
                }

                tokenManager.setToken(token)
                LoginResult.Success
            } else {
                val errorDto = response.parseError(json)

                val employeeNumberError = errorDto?.errors?.get("employee_number")?.firstOrNull()
                val passwordError = errorDto?.errors?.get("password")?.firstOrNull()

                if (employeeNumberError != null || passwordError != null) {
                    LoginResult.Error(
                        employeeNumberError = employeeNumberError,
                        passwordError = passwordError
                    )
                } else {
                    Log.w(TAG, "Login failed with HTTP ${response.code()}")
                    LoginResult.Error(
                        error = errorDto?.message?.let { AppError.Server(it) } ?: AppError.Unexpected
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network error", e)
            LoginResult.Error(error = AppError.NoConnection)
        } catch (e: SerializationException) {
            Log.e(TAG, "Unexpected response format", e)
            LoginResult.Error(error = AppError.Unexpected)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error", e)
            LoginResult.Error(error = AppError.Unexpected)
        }
    }

    override suspend fun logout() {
        try {
            // The request needs the token (added by the interceptor), so we clear it only afterwards.
            val response = api.logout()
            if (!response.isSuccessful) {
                // 401 = token already invalid on the server. The user is logged out either way.
                Log.w(TAG, "Logout failed with HTTP ${response.code()}")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // No connection or anything else: still log out locally.
            Log.e(TAG, "Logout request failed", e)
        } finally {
            // Always: the user asked to log out, so the token must be gone from the device.
            tokenManager.clearToken()
        }
    }

    private companion object {
        const val TAG = "AuthRepository"
    }
}
