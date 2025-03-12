package com.example.malvoyantapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import com.example.malvoyantapp.ui.screens.PointDepartScreen
import androidx.compose.runtime.*
import com.example.malvoyantapp.ui.screens.*

import com.example.malvoyantapp.ui.theme.MalvoyantAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
            setContent {
                MalvoyantAppTheme {

                    var currentScreen by remember { mutableStateOf("Home") }

                    when (currentScreen) {
                        "Home" -> HomeScreen(
                            onNavigationClick = { currentScreen = "Navigation" }
                        )
                        "Navigation" -> NavigationScreen(
                            onBackClick = { currentScreen = "Home" },
                            onPointDepartClick = { currentScreen = "PointDepart" }
                        )
                        "PointDepart" -> PointDepartScreen(
                            onBackClick = { currentScreen = "Navigation" },
                            onPointInteretClick = { currentScreen = "CategoriesPOI" }
                        )
                        "CategoriesPOI" -> CategoriesPOIScreen(
                            onBackClick = { currentScreen = "PointDepart" },

                        )
                    }
                }

            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate", e)
        }
    }
}

            /*

             */