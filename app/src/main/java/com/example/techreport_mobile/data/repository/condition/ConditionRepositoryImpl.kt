package com.example.techreport_mobile.data.repository.condition

import android.util.Log
import com.example.techreport_mobile.data.api.ConditionApi
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.utils.parseError
import com.example.techreport_mobile.data.utils.toCondition
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject

class ConditionRepositoryImpl @Inject constructor(
    private val conditionApi: ConditionApi,
    private val json: Json
) : ConditionRepository {

    override suspend fun getConditions(): ConditionResult {
        return try {
            val response = conditionApi.getConditions()

            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    Log.e(TAG, "Successful response without body")
                    return ConditionResult.Error(AppError.Unexpected)
                }
                ConditionResult.Success(body.data.map { it.toCondition() })
            } else {
                Log.w(TAG, "Loading conditions failed with HTTP ${response.code()}")
                ConditionResult.Error(
                    response.parseError(json)?.message?.let { AppError.Server(it) }
                        ?: AppError.Unexpected
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network error", e)
            ConditionResult.Error(AppError.NoConnection)
        } catch (e: SerializationException) {
            Log.e(TAG, "Unexpected response format", e)
            ConditionResult.Error(AppError.Unexpected)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error", e)
            ConditionResult.Error(AppError.Unexpected)
        }
    }

    private companion object {
        const val TAG = "ConditionRepository"
    }
}
