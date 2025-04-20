package com.example.malvoyantapp.data.model.navigation

data class NavigationInstruction(
    val type: InstructionType,
    val message: String,
    val distance: Double? = null,
    val angle: Double? = null
)

enum class InstructionType {
    TURN_LEFT,
    TURN_RIGHT,
    GO_STRAIGHT,
    STOP,
    DESTINATION_REACHED,
    OBSTACLE_DETECTED,
    RECALCULATING
}