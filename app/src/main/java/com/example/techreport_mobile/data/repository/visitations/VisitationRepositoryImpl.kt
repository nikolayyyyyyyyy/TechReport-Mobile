package com.example.techreport_mobile.data.repository.visitations

import android.util.Log
import com.example.techreport_mobile.data.api.VisitationApi
import com.example.techreport_mobile.data.mapper.toVisitation
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.VisitationsPage
import com.example.techreport_mobile.data.remote.parseError
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject

class VisitationRepositoryImpl @Inject constructor(
    private val visitationApi: VisitationApi,
    private val json: Json
) : VisitationRepository {

    override suspend fun getVisitations(page: Int): VisitationsResult {
        return try {
            val response = visitationApi.getVisitations(page)

            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    Log.e(TAG, "Successful response without body (page $page)")
                    return VisitationsResult.Error(AppError.Unexpected)
                }

                VisitationsResult.Success(
                    page = VisitationsPage(
                        visitations = body.data.map { it.toVisitation() },
                        currentPage = body.meta.currentPage,
                        lastPage = body.meta.lastPage
                    )
                )
            } else {
                Log.w(TAG, "Loading visitations failed with HTTP ${response.code()} (page $page)")
                VisitationsResult.Error(
                    error = response.parseError(json)?.message?.let { AppError.Server(it) }
                        ?: AppError.Unexpected
                )
            }
        } catch (e: CancellationException) {
            // The coroutine was cancelled (e.g. the screen was closed). Let it stop.
            throw e
        } catch (e: IOException) {
            // No internet, server not running, timeout, adb reverse not active...
            Log.e(TAG, "Network error (page $page)", e)
            VisitationsResult.Error(AppError.NoConnection)
        } catch (e: SerializationException) {
            // The server answered with JSON that does not match the DTOs.
            Log.e(TAG, "Unexpected response format (page $page)", e)
            VisitationsResult.Error(AppError.Unexpected)
        } catch (e: Exception) {
            // Anything else we did not foresee. Better an error message than a crash.
            Log.e(TAG, "Unexpected error (page $page)", e)
            VisitationsResult.Error(AppError.Unexpected)
        }
    }

    private companion object {
        const val TAG = "VisitationRepository"
    }
}
