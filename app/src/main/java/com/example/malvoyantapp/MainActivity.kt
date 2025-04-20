package com.example.malvoyantapp

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.malvoyantapp.ui.screens.*
import com.example.malvoyantapp.ui.theme.MalvoyantAppTheme
import com.example.malvoyantapp.viewModels.DevicesViewModel
import com.example.malvoyantapp.viewModels.NavigationViewModel
import com.google.firebase.FirebaseApp

import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    private val devicesViewModel: DevicesViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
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
                    requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        FirebaseApp.initializeApp(this)
        super.onCreate(savedInstanceState)
        
        // Check notification permission
        checkNotificationPermission()

        try {
            enableEdgeToEdge()
            setContent {
                MalvoyantAppTheme {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        val navController = rememberNavController()
                        NavHost(
                            navController = navController,
                            startDestination = Route.Home.toString(),
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(Route.Home.toString()) {
                                HomeScreen(
                                    onNavigationClick = {
                                        navController.navigate(Route.Navigation.toString())
                                    },
                                    onDispositifStateClick = {
                                        navController.navigate(Route.Devices.toString())
                                    }
                                )
                            }
                            composable(Route.Navigation.toString()) {
                                NavigationScreen(
                                    onBackClick = { navController.popBackStack() },
                                    onPointDepartClick = {
                                        navController.navigate(Route.PointDepart.toString())
                                    },
                                    onStartNavigationClick = {
                                        navController.navigate(Route.Itineraire.toString())
                                    }
                                )
                            }
                            composable(Route.PointDepart.toString()) {
                                PointDepartScreen(
                                    onBackClick = { navController.popBackStack() },
                                    onPointInteretClick = {
                                        navController.navigate(Route.CategoriesPOI.toString())
                                    },

                                )
                            }
                            composable(Route.CategoriesPOI.toString()) {
                                CategoriesPOIScreen(
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                            composable(Route.Devices.toString()) {
                                DevicesScreen(viewModel = devicesViewModel)
                            }
                            composable(Route.Itineraire.toString()) {
                                val navigationViewModel: NavigationViewModel = koinViewModel() 
                                ItineraireScreen(
                                    viewModel = navigationViewModel,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate", e)
        }
    }
}