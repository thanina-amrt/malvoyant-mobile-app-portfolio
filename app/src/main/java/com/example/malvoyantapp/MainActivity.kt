package com.example.malvoyantapp

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.malvoyantapp.core.PhoneUtils
import com.example.malvoyantapp.data.model.AppDatabase
import com.example.malvoyantapp.data.model.settings.SettingsPreference
import com.example.malvoyantapp.data.repository.SettingsRepository
import com.example.malvoyantapp.ui.theme.MalvoyantAppTheme
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Database and repository scope
    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Initialize database as a public property so it can be accessed directly
    val database by lazy {
        AppDatabase.getDatabase(applicationContext, activityScope)
    }

    // Initialize repository as a public property so it can be accessed directly
    val settingsRepository by lazy {
        SettingsRepository(database.settingsPreferenceDao())
    }

    // Permission launcher for notifications
    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("MainActivityN", "Notification permission granted")
        } else {
            Log.d("MainActivityN", "Notification permission denied")
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    Log.d("MainActivityN", "Notification permission already granted")
                }
                shouldShowRequestPermissionRationale(
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) -> {
                    // Could show UI explaining why notification permission is needed
                    requestNotificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    requestNotificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    private fun initializeDatabase() {
        // Access database to initialize it
        Log.d("MainActivity", "Database initialization started")

        // Ensure settings are created
        activityScope.launch {
            try {
                val settingsDao = database.settingsPreferenceDao()
                settingsDao.getSettings().collect { settings ->
                    if (settings == null) {
                        Log.d("MainActivity", "Settings not found, creating defaults")
                        settingsDao.insertSettings(
                            SettingsPreference(
                                id = 1,
                                isVocalActive = true,
                                isHapticActive = false,
                                isSmsActive = false
                            )
                        )
                    } else {
                        Log.d("MainActivity", "Settings loaded: $settings")
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error initializing settings", e)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        FirebaseApp.initializeApp(this)
        super.onCreate(savedInstanceState)

        try {
            // Initialize database
            initializeDatabase()

            // Check notification permission
            checkNotificationPermission()

            // Start location updates for navigation
            PhoneUtils.startLocationUpdates(this)

            // Enable edge-to-edge display
            enableEdgeToEdge()

            setContent {
                MalvoyantAppTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavigation(context = this@MainActivity, settingsDao = database.settingsPreferenceDao())
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        PhoneUtils.stopLocationUpdates()
        // We don't explicitly close the database here
        // Let the system manage it through the activity lifecycle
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