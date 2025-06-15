package com.example.malvoyantapp



import SettingsScreen
import android.content.Context
import android.os.Build
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.malvoyantapp.Guidage.GuidageManager
import com.example.malvoyantapp.core.PhoneUtils
import com.example.malvoyantapp.data.model.AppDatabase
import com.example.malvoyantapp.data.model.settings.SettingsPreferenceDao
import com.example.malvoyantapp.data.repository.SettingsRepository
import com.example.malvoyantapp.ui.screens.AidantCallScreen
import com.example.malvoyantapp.ui.screens.AidantChoiceScreen
import com.example.malvoyantapp.ui.screens.AidantConfigScreen
import com.example.malvoyantapp.ui.screens.CategoriesPOIScreen
import com.example.malvoyantapp.ui.screens.DevicesScreen
import com.example.malvoyantapp.ui.screens.GuidageHaptiqueScreen
import com.example.malvoyantapp.ui.screens.HomeScreen
import com.example.malvoyantapp.ui.screens.ItineraireScreen
import com.example.malvoyantapp.ui.screens.ListePOIScreen
import com.example.malvoyantapp.ui.screens.NavigationScreen
import com.example.malvoyantapp.ui.screens.ObjectDetectionScreen
import com.example.malvoyantapp.ui.screens.PointDepartScreen
import com.example.malvoyantapp.ui.screens.UrgenceScreen
import com.example.malvoyantapp.viewModels.DevicesViewModel
import com.example.malvoyantapp.viewModels.NavigationViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppNavigation(context: Context, navController: NavHostController = rememberNavController(),settingsDao: SettingsPreferenceDao) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()


    val guidageManager = remember {
        GuidageManager(context, settingsDao, coroutineScope)
    }
    NavHost(
        navController = navController,
        startDestination = AppRoutes.HomeScreen.route
    ) {

        composable(AppRoutes.AidantChoice.route) {
            AidantChoiceScreen(
                onConfigurationClick = {
                    navController.navigate(AppRoutes.AidantConfig.route)
                },
                onCallClick = {
                    navController.navigate(AppRoutes.AidantCall.route)
                },
                onBackClick = { navController.popBackStack()}
            )
        }

        composable(AppRoutes.AidantConfig.route) {
            AidantConfigScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(AppRoutes.DeviceScreen.route) {

            val devicesViewModel: DevicesViewModel = koinViewModel()
            DevicesScreen(
                viewModel = devicesViewModel,
                onBackClick = {navController.popBackStack()}
            )
        }
        composable(AppRoutes.Itineraire.route) {
            val navigationViewModel: NavigationViewModel = koinViewModel()
            ItineraireScreen(

                onEndNavigationClick = { navController.popBackStack() },
                onObjectDetectClick = { navController.navigate(AppRoutes.ObjectDetector.route) },
                viewModel = navigationViewModel,
                guidageManager = guidageManager
            )
        }

        composable(AppRoutes.AidantCall.route) {
            AidantCallScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(AppRoutes.UrgenceCall.route) {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val settingsRepository = SettingsRepository(AppDatabase.getDatabase(context).settingsPreferenceDao())

            UrgenceScreen(
                onEmergencyButtonClick = {
                    scope.launch {
                        PhoneUtils.handleEmergency(context, "1234") {

                            settingsRepository.settingsFlow.first().isSmsActive
                        }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.Settings.route) {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onHapticDetailClick = {navController.navigate(AppRoutes.GuidageHaptique.route)}
            )
        }
        composable(AppRoutes.GuidageHaptique.route) {
            GuidageHaptiqueScreen(
                onBackClicked = {navController.popBackStack()

                }
            )

        }
        composable(AppRoutes.NavScreen.route) {
            NavigationScreen(
                onBackClick = { navController.popBackStack() },
                onPointDepartClick = { navController.navigate(AppRoutes.PointDepart.route) },
                onStartNavigationClick = {
                    navController.navigate(AppRoutes.Itineraire.route)
                },
                guidageManager = guidageManager
            )


        }
        composable(AppRoutes.PointDepart.route) {
            PointDepartScreen(
                onBackClick = {navController.popBackStack()},
                onPointInteretClick = {navController.navigate(AppRoutes.CategoriePOI.route)}
            ) 


        }
        composable(AppRoutes.PoiScreen.route) {
            ListePOIScreen(
                onBackClick = {navController.popBackStack()}
            )


        }
        composable(AppRoutes.CategoriePOI.route) {
            CategoriesPOIScreen(
                onBackClick = {navController.popBackStack()}
            )


        }

        composable(AppRoutes.ObjectDetector.route) {
            ObjectDetectionScreen (
                onBackPressed = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.HomeScreen.route){
            HomeScreen(
                onNavigationClick = {navController.navigate(AppRoutes.NavScreen.route)},
                onDispositifStateClick = {navController.navigate(AppRoutes.DeviceScreen.route)},
                onUrgenceClick = {navController.navigate(AppRoutes.UrgenceCall.route)},
                onSettingsClick = {navController.navigate(AppRoutes.Settings.route)},
                onAidantClick = {navController.navigate(AppRoutes.AidantChoice.route)} ,
                onNavigateToObjectDetection = {navController.navigate((AppRoutes.ObjectDetector.route))}

            )
        }

    }

}


