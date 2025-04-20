package com.example.malvoyantapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.malvoyantapp.core.PhoneUtils
import com.example.malvoyantapp.ui.screens.UrgenceScreen
import com.example.malvoyantapp.ui.theme.MalvoyantAppTheme
import androidx.core.app.ActivityCompat

class MainActivity : ComponentActivity() {

    // Define emergency contact number
    private val emergencyContactNumber = "112" // Change to your emergency number

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Start location updates when app starts
        PhoneUtils.startLocationUpdates(this)

        setContent {
            MalvoyantAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainNavigation()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop location updates when app is closed
        PhoneUtils.stopLocationUpdates()
    }

    @Composable
    fun MainNavigation() {
        val navController = rememberNavController()

        NavHost(navController, startDestination = "urgence") {
            composable("urgence") {
                UrgenceScreen(
                    onEmergencyButtonClick = {
                        handleEmergency()
                    }
                )
            }
            // Add other screen routes here
        }
    }

    private fun handleEmergency() {
        // Send SMS with location
        PhoneUtils.sendLocationSms(
            this,
            emergencyContactNumber,
            "HELP! I need urgent assistance!"
        )

        // Optional: Also make a phone call
        // Uncomment if you want to automatically call after sending SMS
        // PhoneUtils.makePhoneCall(this, emergencyContactNumber)
    }

    // Fix the method signature to properly override the parent method
    // Use @Deprecated annotation to match the parent method in newer Android versions
    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>, // Remove the 'out' modifier that caused the type mismatch
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        // Re-start location updates if permissions were granted
        if (PhoneUtils.checkAndHandlePermissionResult(this, requestCode, grantResults)) {
            PhoneUtils.startLocationUpdates(this)
        }
    }
}