package com.example.malvoyantapp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.malvoyantapp.navigation.NavigationServiceHelper
import com.example.malvoyantapp.navigation.NavigationInstruction
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

class NavigationViewModel(
    private val devicesViewModel: DevicesViewModel
) : ViewModel() {
    sealed class NavigationState {
        object Navigating : NavigationState()
        object Recalculating : NavigationState()
        object Arrived : NavigationState()
        data class Error(val message: String) : NavigationState()
    }

    private val _navigationState = MutableStateFlow<NavigationState>(NavigationState.Navigating)
    val navigationState: StateFlow<NavigationState> = _navigationState

    private val _currentInstruction = MutableStateFlow<NavigationInstruction?>(null)
    val currentInstruction: StateFlow<NavigationInstruction?> = _currentInstruction

    init {
        devicesViewModel.startNavigation() 
        observeDeviceData()
    }

    private fun observeDeviceData() {
        viewModelScope.launch {
            combine(
                devicesViewModel.navigationDistance,
                devicesViewModel.mpuData,
                devicesViewModel.wifiData
            ) { distance, mpuData, wifiData ->
                Triple(distance, mpuData, wifiData)
            }.collect { (distance, mpuData, wifiData) ->
                if (mpuData != null && wifiData != null) {
                    processNavigation(distance, mpuData, wifiData)
                }
            }
        }
    }

    private fun processNavigation(distance: String, mpuData: JSONObject, wifiData: JSONObject) {
        viewModelScope.launch {
            try {
                val instruction = NavigationServiceHelper.processNavigationData(
                    distance = distance,
                    mpuData = mpuData,
                    wifiData = wifiData
                )
                _currentInstruction.value = instruction
                _navigationState.value = NavigationState.Navigating
            } catch (e: Exception) {
                _navigationState.value = NavigationState.Error(e.message ?: "Erreur de navigation")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        devicesViewModel.stopNavigation()
    }
}