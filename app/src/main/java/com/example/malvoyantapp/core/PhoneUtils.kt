package com.example.malvoyantapp.core

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.malvoyantapp.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object PhoneUtils {
    const val PERMISSION_REQUEST_CODE = 1
    const val LOCATION_PERMISSION_REQUEST_CODE = 2

    // Add location manager and listener as properties
    private var locationManager: LocationManager? = null
    private var locationListener: LocationListener? = null
    private var lastKnownLocation: Location? = null

    fun makePhoneCall(context: Context, phoneNumber: String) {
        val intent = Intent(Intent.ACTION_CALL)
        intent.data = Uri.parse("tel:$phoneNumber")

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            context.startActivity(intent)
        } else {
            ActivityCompat.requestPermissions(
                context as MainActivity,
                arrayOf(Manifest.permission.CALL_PHONE),
                PERMISSION_REQUEST_CODE
            )
        }
    }

    fun sendSms(context: Context, phoneNumber: String, message: String) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
        } else {
            ActivityCompat.requestPermissions(
                context as MainActivity,
                arrayOf(Manifest.permission.SEND_SMS),
                PERMISSION_REQUEST_CODE
            )
        }
    }

    // Start tracking location
    fun startLocationUpdates(context: Context) {
        // Check if we have the necessary permissions
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request permissions
            ActivityCompat.requestPermissions(
                context as MainActivity,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        // Get the location manager
        locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

        // Define the location listener
        locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                lastKnownLocation = location
            }

            override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {}

            @Deprecated("Deprecated in Java")
            override fun onProviderEnabled(provider: String) {}

            @Deprecated("Deprecated in Java")
            override fun onProviderDisabled(provider: String) {}
        }

        // Request location updates
        try {
            // Try GPS provider first
            if (locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true) {
                locationManager?.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    5000, // Update every 5 seconds
                    10f,  // Or every 10 meters
                    locationListener as LocationListener
                )
            }

            // Also try network provider for better indoor accuracy
            if (locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true) {
                locationManager?.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    5000, // Update every 5 seconds
                    10f,  // Or every 10 meters
                    locationListener as LocationListener
                )
            }

            // Get last known location to have something immediately
            lastKnownLocation = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Stop location updates to save battery
    fun stopLocationUpdates() {
        locationListener?.let { locationManager?.removeUpdates(it) }
    }

    // Send SMS with current location
    fun sendLocationSms(context: Context, phoneNumber: String, message: String) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            // Request both permissions if not granted
            ActivityCompat.requestPermissions(
                context as MainActivity,
                arrayOf(Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION),
                PERMISSION_REQUEST_CODE
            )
            return
        }

        // Ensure we have location updates
        if (locationManager == null) {
            startLocationUpdates(context)
        }

        // Prepare message with location
        val locationMessage = if (lastKnownLocation != null) {
            val latitude = lastKnownLocation!!.latitude
            val longitude = lastKnownLocation!!.longitude
            // Include Google Maps link for easy access
            "$message\nMy location: $latitude, $longitude\nhttps://maps.google.com/?q=$latitude,$longitude"
        } else {
            "$message\nLocation unavailable"
        }

        // Send the SMS
        val smsManager = SmsManager.getDefault()
        smsManager.sendTextMessage(phoneNumber, null, locationMessage, null, null)
    }

    // Helper method to check permission results
    fun checkAndHandlePermissionResult(context: Context, requestCode: Int, grantResults: IntArray): Boolean {
        return when (requestCode) {
            PERMISSION_REQUEST_CODE, LOCATION_PERMISSION_REQUEST_CODE -> {
                grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            }
            else -> false
        }
    }
    fun handleEmergency(
        context: Context,
        phoneNumber: String,
        shouldSendSms: suspend () -> Boolean // lambda to check SMS setting
    ) {
        // Using coroutine because Room operations are suspend functions
        CoroutineScope(Dispatchers.Main).launch {
            val sendSms = shouldSendSms()
            if (sendSms) {
                sendLocationSms(
                    context,
                    phoneNumber,
                    "HELP! I need urgent assistance!"
                )
            }
            makePhoneCall(context, phoneNumber)
        }
    }




}