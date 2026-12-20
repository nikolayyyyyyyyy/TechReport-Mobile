package com.example.techreport_mobile.data.repository.visitations

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.techreport_mobile.data.api.VisitationApi
import com.example.techreport_mobile.data.dto.StoreVisitationRequestDto
import com.example.techreport_mobile.data.utils.toVisitation
import com.example.techreport_mobile.data.model.AppError
import com.example.techreport_mobile.data.model.Visitation
import com.example.techreport_mobile.data.model.VisitationsPage
import com.example.techreport_mobile.data.utils.parseError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject

class VisitationRepositoryImpl @Inject constructor(
    private val visitationApi: VisitationApi,
    private val json: Json
) : VisitationRepository {

    private suspend fun getVisitationsPage(page: Int): VisitationsResult {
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
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network error (page $page)", e)
            VisitationsResult.Error(AppError.NoConnection)
        } catch (e: SerializationException) {
            Log.e(TAG, "Unexpected response format (page $page)", e)
            VisitationsResult.Error(AppError.Unexpected)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error (page $page)", e)
            VisitationsResult.Error(AppError.Unexpected)
        }
    }

    override fun getVisitationsStream(): Flow<PagingData<Visitation>> = Pager(
        config = PagingConfig(
            pageSize = 5,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { VisitationPagingSource(loadPage = ::getVisitationsPage) }
    ).flow

    override suspend fun createVisitation(
        placeId: Int,
        conditionId: Int,
        description: String?,
        latitude: Double?,
        longitude: Double?
    ): CreateVisitationResult {
        return try {
            // The DTO (the JSON shape for Laravel) is created here, inside the data layer.
            val request = StoreVisitationRequestDto(
                placeId = placeId,
                conditionId = conditionId,
                description = description,
                latitude = latitude,
                longitude = longitude
            )
            val response = visitationApi.createVisitation(request)

            if (response.isSuccessful) {
                CreateVisitationResult.Success
            } else {
                Log.w(TAG, "Creating visitation failed with HTTP ${response.code()}")
                CreateVisitationResult.Error(
                    response.parseError(json)?.message?.let { AppError.Server(it) }
                        ?: AppError.Unexpected
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network error while creating visitation", e)
            CreateVisitationResult.Error(AppError.NoConnection)
        } catch (e: SerializationException) {
            Log.e(TAG, "Unexpected response format while creating visitation", e)
            CreateVisitationResult.Error(AppError.Unexpected)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error while creating visitation", e)
            CreateVisitationResult.Error(AppError.Unexpected)
        }
    }

    private companion object {
        const val TAG = "VisitationRepository"
    }
}
