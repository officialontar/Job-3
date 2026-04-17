package com.example.locationsharing.utils

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LocationHelper(private val context: Context) {

    private val client =
        LocationServices.getFusedLocationProviderClient(context)

    private val firestore =
        FirebaseFirestore.getInstance()

    private val auth =
        FirebaseAuth.getInstance()

    private val request = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        5000
    ).build()

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {

        if (auth.currentUser == null) return

        client.requestLocationUpdates(
            request,
            callback,
            context.mainLooper
        )
    }

    private val callback = object : LocationCallback() {

        override fun onLocationResult(result: LocationResult) {

            val loc = result.lastLocation ?: return

            val user = auth.currentUser ?: return

            val uid = user.uid

            val data = hashMapOf(
                "uid" to uid,
                "displayName" to (user.displayName ?: "User"),
                "email" to (user.email ?: ""),
                "latitude" to loc.latitude,
                "longitude" to loc.longitude
            )

            firestore.collection("users")
                .document(uid)
                .set(data, com.google.firebase.firestore.SetOptions.merge())

        }
    }
}