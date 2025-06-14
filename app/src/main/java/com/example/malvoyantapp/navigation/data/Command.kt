package com.example.malvoyantapp.navigation.data

sealed interface Command {
    data class Walk(val distance: Double) : Command
    data class Rotate(val degree: Int) : Command
}