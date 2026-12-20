package com.example.techreport_mobile.data.utils

import android.util.Log
import com.example.techreport_mobile.data.model.AppError
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val error: AppError) : ApiResult<Nothing>
}

/** Runs a Retrofit call and turns every outcome into ApiResult (no try/catch in each repository). */
suspend fun <T, R> safeApiCall(
    json: Json,
    tag: String,
    call: suspend () -> Response<T>,
    transform: (T) -> R
): ApiResult<R> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            ApiResult.Success(transform(body))
        } else {
            Log.w(tag, "HTTP ${response.code()}")
            ApiResult.Error(
                response.parseError(json)?.message?.let { AppError.Server(it) } ?: AppError.Unexpected
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Log.e(tag, "Network error", e)
        ApiResult.Error(AppError.NoConnection)
    } catch (e: Exception) {
        Log.e(tag, "Unexpected error", e)
        ApiResult.Error(AppError.Unexpected)
    }
}
