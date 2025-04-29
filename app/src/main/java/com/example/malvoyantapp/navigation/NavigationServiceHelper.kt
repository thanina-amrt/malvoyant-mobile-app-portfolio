package com.example.malvoyantapp.navigation

import org.json.JSONObject

object NavigationServiceHelper {
    fun processNavigationData(
        distance: String,
        mpuData: JSONObject,
        wifiData: JSONObject
    ): NavigationInstruction {
        // Process the data and return navigation instruction
        // This is where your local navigation logic would go
        return try {
            val distanceValue = distance.toFloatOrNull() ?: 0f
            val obstacleDistance = mpuData.optDouble("distance", 0.0).toFloat()
            
            if (obstacleDistance > 0 && obstacleDistance < 2.0) {
                NavigationInstruction(
                    message = "Attention: Obstacle à $obstacleDistance mètres",
                    distance = obstacleDistance
                )
            } else {
                NavigationInstruction(
                    message = "Avancez de $distanceValue mètres",
                    distance = distanceValue
                )
            }
        } catch (e: Exception) {
            NavigationInstruction(
                message = "Erreur de navigation",
                distance = null
            )
        }
    }
}

data class NavigationInstruction(
    val message: String,
    val distance: Float?
)