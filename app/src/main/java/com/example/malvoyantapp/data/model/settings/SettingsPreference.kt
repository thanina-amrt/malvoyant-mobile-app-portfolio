package com.example.malvoyantapp.data.model.settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings_preferences")
data class SettingsPreference(
    @PrimaryKey val id: Int = 1, // Single row for app settings
    val isVocalActive: Boolean = true,
    val isHapticActive: Boolean = false,
    val isSmsActive: Boolean = false
)