package com.example.techreport_mobile.data.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/** Current GPS position, or null (no permission, GPS off, no signal in 15 s). */
@Singleton
class LocationProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    @SuppressLint("MissingPermission") // the screen asks for the permission before calling this
    suspend fun getLocation(): Location? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> return null
        }

        return try {
            withTimeoutOrNull(15_000) {
                suspendCancellableCoroutine { continuation ->
                    LocationManagerCompat.getCurrentLocation(
                        manager, provider, null as CancellationSignal?, ContextCompat.getMainExecutor(context)
                    ) { location -> continuation.resume(location) }
                }
            } ?: manager.getLastKnownLocation(provider)
        } catch (e: SecurityException) {
            null // permission was not granted
        }
    }
}
