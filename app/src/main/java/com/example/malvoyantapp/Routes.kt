package com.example.malvoyantapp

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Home: Route

    @Serializable
    data object Navigation: Route

    @Serializable
    data object PointDepart: Route

    @Serializable
    data object CategoriesPOI: Route

    @Serializable
    data object DispositifState: Route

    @Serializable
    data object Devices: Route
    
    @Serializable
    data object Itineraire : Route

    @Serializable
    data object ObjectDeetector : Route
}