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
                    AppNavigation(context = this@MainActivity)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        PhoneUtils.stopLocationUpdates()
    }





    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)


        if (PhoneUtils.checkAndHandlePermissionResult(this, requestCode, grantResults)) {
            PhoneUtils.startLocationUpdates(this)
        }
    }
}