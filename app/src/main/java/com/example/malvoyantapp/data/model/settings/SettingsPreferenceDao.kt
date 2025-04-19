package com.example.malvoyantapp.data.model.settings

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsPreferenceDao {
    @Query("SELECT * FROM settings_preferences WHERE id = 1")
    fun getSettings(): Flow<SettingsPreference?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settingsPreference: SettingsPreference)

    @Update
    suspend fun updateSettings(settingsPreference: SettingsPreference)

    @Query("UPDATE settings_preferences SET isVocalActive = :isActive WHERE id = 1")
    suspend fun updateVocalSetting(isActive: Boolean)

    @Query("UPDATE settings_preferences SET isHapticActive = :isActive WHERE id = 1")
    suspend fun updateHapticSetting(isActive: Boolean)

    @Query("UPDATE settings_preferences SET isSmsActive = :isActive WHERE id = 1")
    suspend fun updateSmsSetting(isActive: Boolean)
}