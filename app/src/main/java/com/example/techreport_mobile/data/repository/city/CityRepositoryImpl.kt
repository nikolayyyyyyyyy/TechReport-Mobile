package com.example.techreport_mobile.data.repository.city

import android.util.Log
import com.example.techreport_mobile.data.api.CityApi
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.utils.parseError
import com.example.techreport_mobile.data.utils.toCity
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject

class CityRepositoryImpl @Inject constructor(
    private val cityApi: CityApi,
    private val json: Json
) : CityRepository {

    override suspend fun getCities(): CityResult {
        return try {
            val response = cityApi.getCities()

            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    Log.e(TAG, "Successful response without body")
                    return CityResult.Error(AppError.Unexpected)
                }
                CityResult.Success(body.data.map { it.toCity() })
            } else {
                Log.w(TAG, "Loading cities failed with HTTP ${response.code()}")
                CityResult.Error(
                    response.parseError(json)?.message?.let { AppError.Server(it) }
                        ?: AppError.Unexpected
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network error", e)
            CityResult.Error(AppError.NoConnection)
        } catch (e: SerializationException) {
            Log.e(TAG, "Unexpected response format", e)
            CityResult.Error(AppError.Unexpected)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error", e)
            CityResult.Error(AppError.Unexpected)
        }
    }

    private companion object {
        const val TAG = "CityRepository"
    }
}
