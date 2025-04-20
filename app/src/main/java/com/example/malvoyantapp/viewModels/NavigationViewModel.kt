package com.example.malvoyantapp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.malvoyantapp.data.model.navigation.InstructionType
import com.example.malvoyantapp.data.model.navigation.NavigationInstruction
import com.example.malvoyantapp.data.repository.NavigationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.koin.core.component.KoinComponent

class NavigationViewModel(
    private val navigationRepository: NavigationRepository
) : ViewModel(), KoinComponent {

    private val _navigationState = MutableStateFlow<NavigationState>(NavigationState.Idle)
    val navigationState: StateFlow<NavigationState> = _navigationState

    private val _currentInstruction = MutableStateFlow<NavigationInstruction?>(null)
    val currentInstruction: StateFlow<NavigationInstruction?> = _currentInstruction

    init {
        startNavigation()
        observeInstructions()
    }

    private fun startNavigation() {
        viewModelScope.launch {
            try {
                navigationRepository.connectToNavigationService()
                _navigationState.value = NavigationState.Navigating
            } catch (e: Exception) {
                _navigationState.value = NavigationState.Error("Failed to connect: ${e.message}")
            }
        }
    }

    private fun observeInstructions() {
        viewModelScope.launch {
            navigationRepository.getCurrentInstruction().collect { instruction ->
                _currentInstruction.value = instruction
                updateNavigationState(instruction)
            }
        }
    }

    private fun updateNavigationState(instruction: NavigationInstruction?) {
        instruction?.let {
            when (it.type) {
                InstructionType.DESTINATION_REACHED -> _navigationState.value = NavigationState.Arrived
                InstructionType.RECALCULATING -> _navigationState.value = NavigationState.Recalculating
                else -> _navigationState.value = NavigationState.Navigating
            }
        }
    }

    fun updateUserLocation(latitude: Double, longitude: Double) {
        navigationRepository.sendUserLocation(latitude, longitude)
    }

    fun reportObstacle(latitude: Double, longitude: Double, type: String) {
        val obstacleData = JSONObject().apply {
            put("latitude", latitude)
            put("longitude", longitude)
            put("type", type)
        }
        navigationRepository.sendObstacleDetected(obstacleData)
    }

    sealed class NavigationState {
        object Idle : NavigationState()
        object Navigating : NavigationState()
        object Recalculating : NavigationState()
        object Arrived : NavigationState()
        data class Error(val message: String) : NavigationState()
    }
}