package com.example.malvoyantapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.malvoyantapp.ui.screens.*
import com.example.malvoyantapp.ui.theme.MalvoyantAppTheme
import com.example.malvoyantapp.viewModels.DeviceStateViewModel
import com.example.malvoyantapp.viewModels.DevicesViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: DeviceStateViewModel by viewModels()
    private val devicesViewModel: DevicesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            viewModel.connect()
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
                                    }
                                )
                            }
                            composable(Route.PointDepart.toString()) {
                                PointDepartScreen(
                                    onBackClick = { navController.popBackStack() },
                                    onPointInteretClick = {
                                        navController.navigate(Route.CategoriesPOI.toString())
                                    }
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

                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate", e)
        }
    }

}