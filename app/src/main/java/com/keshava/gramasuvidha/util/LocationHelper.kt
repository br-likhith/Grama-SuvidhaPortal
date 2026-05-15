package com.keshava.gramasuvidha.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await
import java.util.Locale

class LocationHelper(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        return try {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).await()
        } catch (e: Exception) {
            null
        }
    }

    fun getAddressFromLatLng(lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            // Note: getFromLocation is deprecated in API 33 but still works for backward compatibility
            // For a production app, use the callback-based version for API 33+
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                // Construct a readable address
                val featureName = address.featureName ?: ""
                val thoroughfare = address.thoroughfare ?: ""
                val locality = address.locality ?: ""
                
                val result = StringBuilder()
                if (featureName.isNotEmpty() && featureName != thoroughfare) result.append(featureName).append(", ")
                if (thoroughfare.isNotEmpty()) result.append(thoroughfare).append(", ")
                if (locality.isNotEmpty()) result.append(locality)
                
                if (result.isEmpty()) address.getAddressLine(0) else result.toString()
            } else {
                "Unknown Location"
            }
        } catch (e: Exception) {
            "Gundlupet, Karnataka"
        }
    }
}
