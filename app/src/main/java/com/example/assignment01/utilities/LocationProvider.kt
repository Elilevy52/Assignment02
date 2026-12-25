package com.example.assignment01.utilities

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

class LocationProvider(context: Context) {
    private val context: Context = context.applicationContext
    private val client = LocationServices.getFusedLocationProviderClient(this.context)

    /**
     * Samples the location once. The answer arrives later, in onResult.
     * null = no permission, or the location is not available.
     */
    @SuppressLint("MissingPermission") // checked in the first line
    fun getLocation(onResult: (Location?) -> Unit) {
        if (!context.hasLocationPermission()) {
            onResult(null)
            return
        }
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            // a location from the last minute is good enough:
            .setMaxUpdateAgeMillis(Constants.Location.MAX_AGE)
            .build()

        client.getCurrentLocation(request, CancellationTokenSource().token)
            .addOnSuccessListener { location -> onResult(location) } // may be null
            .addOnFailureListener { exception ->
                Log.d(Constants.Logging.LOCATION, "Location failed: ${exception.message}")
                onResult(null)
            }
    }
}
