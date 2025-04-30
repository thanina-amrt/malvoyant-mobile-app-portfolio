package com.example.malvoyantapp

sealed class AppRoutes(val route: String) {
    object AidantChoice : AppRoutes("AidantChoice")
    object AidantConfig: AppRoutes("AidantConfig")
    object AidantCall : AppRoutes("AidantCall")
    object Settings : AppRoutes("Settings")
    object GuidageHaptique : AppRoutes("GuidageHaptique")
    object  HomeScreen : AppRoutes("Acceuil")
    object  NavScreen : AppRoutes("Navigation")
    object PointDepart : AppRoutes("Pointdepart")
    object PoiScreen : AppRoutes("PointInteret")
    object UrgenceCall : AppRoutes("UrgenceCall")
    object DeviceScreen : AppRoutes("DeviceScreen")
    object Itineraire : AppRoutes("itineraire")
    object CategoriePOI : AppRoutes("CategoriePOI")
    object ObjectDetector : AppRoutes("ObjectDetector")
}