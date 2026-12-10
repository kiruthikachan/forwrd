package com.example.forwrd.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import android.util.Log

class LocationTracker (private val context: Context) {
    private val locationClient = LocationServices.getFusedLocationProviderClient(context)

    private var locationCallback: LocationCallback? = null

    fun startTracking(onLocationUpdate: (Location) -> Unit) {
        if (ContextCompat.checkSelfPermission(
            context,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
        )
        {
            return
        }
        stopTracking()

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 1000L
        ).build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (location in result.locations) {
                    onLocationUpdate(location)
                }
            }
        }

        locationCallback = callback

        locationClient.requestLocationUpdates(locationRequest, callback, Looper.getMainLooper())
            .addOnSuccessListener{Log.d("RunLocation","Location Request successful")}.addOnFailureListener { Log.e("RunLocation", "Location Request failed", it) }
    }

    fun stopTracking() {
        val callback = locationCallback
        if (callback != null) {
            locationClient.removeLocationUpdates (callback)
        }
        locationCallback = null
    }
}