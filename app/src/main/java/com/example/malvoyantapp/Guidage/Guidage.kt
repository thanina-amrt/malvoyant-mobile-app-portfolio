package com.example.malvoyantapp.Guidage

import android.content.Context
import com.example.malvoyantapp.data.model.settings.SettingsPreference
import com.example.malvoyantapp.data.model.settings.SettingsPreferenceDao
import kotlinx.coroutines.flow.Flow

abstract class Guidage(
    protected val context: Context,
    protected val settingsDao: SettingsPreferenceDao
) {


    abstract fun alerterObstacle()


    abstract suspend fun alerterObstacleSuspend()


    abstract suspend fun getSettings(): SettingsPreference?


    abstract fun observeSettings(): Flow<SettingsPreference?>


    abstract fun libererRessources()


    abstract suspend fun isGuidageEnabled(): Boolean
}