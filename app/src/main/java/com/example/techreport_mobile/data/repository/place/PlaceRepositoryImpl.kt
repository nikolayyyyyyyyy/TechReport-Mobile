package com.example.techreport_mobile.data.repository.place

import android.util.Log
import com.example.techreport_mobile.data.api.PlaceApi
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.utils.parseError
import com.example.techreport_mobile.data.utils.toCity
import com.example.techreport_mobile.data.utils.toPlace
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject

class PlaceRepositoryImpl @Inject constructor(
    private val placeApi: PlaceApi,
    private val json: Json
) : PlaceRepository {

    override suspend fun getCities(): CityResult {
        return try {
            val response = placeApi.getCities()

            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    Log.e(TAG, "Successful response without body (cities)")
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
            Log.e(TAG, "Network error (cities)", e)
            CityResult.Error(AppError.NoConnection)
        } catch (e: SerializationException) {
            Log.e(TAG, "Unexpected response format (cities)", e)
            CityResult.Error(AppError.Unexpected)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error (cities)", e)
            CityResult.Error(AppError.Unexpected)
        }
    }

    override suspend fun getPlaces(cityId: Int): PlaceResult {
        return try {
            val response = placeApi.getPlaces(cityId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    Log.e(TAG, "Successful response without body (city $cityId)")
                    return PlaceResult.Error(AppError.Unexpected)
                }
                PlaceResult.Success(body.data.map { it.toPlace() })
            } else {
                Log.w(TAG, "Loading places failed with HTTP ${response.code()} (city $cityId)")
                PlaceResult.Error(
                    response.parseError(json)?.message?.let { AppError.Server(it) }
                        ?: AppError.Unexpected
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network error (city $cityId)", e)
            PlaceResult.Error(AppError.NoConnection)
        } catch (e: SerializationException) {
            Log.e(TAG, "Unexpected response format (city $cityId)", e)
            PlaceResult.Error(AppError.Unexpected)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error (city $cityId)", e)
            PlaceResult.Error(AppError.Unexpected)
        }
    }

    private companion object {
        const val TAG = "PlaceRepository"
    }
}
