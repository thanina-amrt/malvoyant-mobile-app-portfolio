package com.example.malvoyantapp



import SettingsScreen
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.malvoyantapp.ui.screens.AidantCallScreen
import com.example.malvoyantapp.ui.screens.AidantChoiceScreen
import com.example.malvoyantapp.ui.screens.AidantConfigScreen
import com.example.malvoyantapp.ui.screens.GuidageHaptiqueScreen

@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.AidantChoice.route
    ) {
        composable(AppRoutes.AidantChoice.route) {
            AidantChoiceScreen(
                onConfigurationClick = {
                    navController.navigate(AppRoutes.AidantConfig.route)
                },
                onCallClick = {
                    navController.navigate(AppRoutes.AidantCall.route)
                }
            )
        }

        composable(AppRoutes.AidantConfig.route) {
            AidantConfigScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.AidantCall.route) {
            AidantCallScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(AppRoutes.Settings.route) {
            SettingsScreen ( onBackClick = {navController.popBackStack()
            })
        }
        composable(AppRoutes.GuidageHaptique.route) {
            GuidageHaptiqueScreen(
                onBackClicked = {navController.popBackStack()

                }
            )

        }

    }

}


