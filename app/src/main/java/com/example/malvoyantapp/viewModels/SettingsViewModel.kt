package com.example.malvoyantapp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.malvoyantapp.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    // Convert Flow to StateFlow for Jetpack Compose
    val settings: StateFlow<com.example.malvoyantapp.data.model.settings.SettingsPreference> =
        repository.settingsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = com.example.malvoyantapp.data.model.settings.SettingsPreference() // Default values
        )

    fun toggleVocalGuidance(isActive: Boolean) {
        viewModelScope.launch {
            repository.updateVocalSetting(isActive)
        }
    }

    fun toggleHapticGuidance(isActive: Boolean) {
        viewModelScope.launch {
            repository.updateHapticSetting(isActive)
        }
    }

    fun toggleSmsAutoSend(isActive: Boolean) {
        viewModelScope.launch {
            repository.updateSmsSetting(isActive)
        }
    }
}