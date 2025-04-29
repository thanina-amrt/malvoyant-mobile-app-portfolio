package com.example.malvoyantapp

import android.os.Bundle
import android.util.Log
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
import com.example.malvoyantapp.data.model.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.core.app.ActivityCompat
import com.example.malvoyantapp.data.model.settings.SettingsPreference
import com.example.malvoyantapp.data.repository.SettingsRepository

class MainActivity : ComponentActivity() {
    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Initialize database at class level as a public property so it can be accessed directly
    val database by lazy {
        AppDatabase.getDatabase(applicationContext, activityScope)
    }

    // Initialize repository as a public property so it can be accessed directly
    val settingsRepository by lazy {
        SettingsRepository(database.settingsPreferenceDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        initializeDatabase()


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