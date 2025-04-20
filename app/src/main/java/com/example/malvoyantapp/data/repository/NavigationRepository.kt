package com.example.malvoyantapp.data.repository

import com.example.malvoyantapp.data.model.navigation.InstructionType
import com.example.malvoyantapp.data.model.navigation.NavigationInstruction
import com.example.malvoyantapp.data.network.SocketManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONObject

class NavigationRepository(
    private val socketManager: SocketManager
) {
    private val _currentInstruction = MutableStateFlow<NavigationInstruction?>(null)

    fun connectToNavigationService() {
        socketManager.connect()
        setupNavigationListeners()
    }

    private fun setupNavigationListeners() {
        socketManager.on("navigation_instruction") { args ->
            if (args.isNotEmpty() && args[0] is JSONObject) {
                val data = args[0] as JSONObject
                parseAndUpdateInstruction(data)
            }
        }
    }

    fun sendUserLocation(latitude: Double, longitude: Double) {
        val data = JSONObject().apply {
            put("latitude", latitude)
            put("longitude", longitude)
        }
        socketManager.emit("user_location", data)
    }

    fun sendObstacleDetected(obstacleData: JSONObject) {
        socketManager.emit("obstacle_detected", obstacleData)
    }

    private fun parseAndUpdateInstruction(data: JSONObject) {
        try {
            val instruction = NavigationInstruction(
                type = parseInstructionType(data.getString("type")),
                message = data.getString("message"),
                distance = data.optDouble("distance"),
                angle = data.optDouble("angle")
            )
            _currentInstruction.value = instruction
        } catch (e: Exception) {
            
        }
    }
    
    private fun parseInstructionType(type: String): InstructionType {
        return when (type.uppercase()) {
            "TURN_LEFT" -> InstructionType.TURN_LEFT
            "TURN_RIGHT" -> InstructionType.TURN_RIGHT
            "GO_STRAIGHT" -> InstructionType.GO_STRAIGHT
            "STOP" -> InstructionType.STOP
            "DESTINATION_REACHED" -> InstructionType.DESTINATION_REACHED
            "OBSTACLE_DETECTED" -> InstructionType.OBSTACLE_DETECTED
            "RECALCULATING" -> InstructionType.RECALCULATING
            else -> InstructionType.GO_STRAIGHT
        }
    }

    fun getCurrentInstruction(): Flow<NavigationInstruction?> = _currentInstruction
}