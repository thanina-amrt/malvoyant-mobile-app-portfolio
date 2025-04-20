package com.example.malvoyantapp

sealed class AppRoutes(val route: String) {
    object AidantChoice : AppRoutes("AidantChoice")
    object AidantConfig: AppRoutes("AidantConfig")
    object AidantCall : AppRoutes("AidantCall")
    object Settings : AppRoutes("Settings")
    object GuidageHaptique : AppRoutes("GuidageHaptique")

}