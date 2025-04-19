package com.example.malvoyantapp.data.repository

import com.example.malvoyantapp.data.model.settings.SettingsPreference
import com.example.malvoyantapp.data.model.settings.SettingsPreferenceDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val settingsPreferenceDao: SettingsPreferenceDao) {
    // Get settings with default values if null
    val settingsFlow: Flow<SettingsPreference> = settingsPreferenceDao.getSettings().map {
        it ?: SettingsPreference()
    }

    suspend fun updateVocalSetting(isActive: Boolean) {
        settingsPreferenceDao.updateVocalSetting(isActive)
    }

    suspend fun updateHapticSetting(isActive: Boolean) {
        settingsPreferenceDao.updateHapticSetting(isActive)
    }

    suspend fun updateSmsSetting(isActive: Boolean) {
        settingsPreferenceDao.updateSmsSetting(isActive)
    }
}
