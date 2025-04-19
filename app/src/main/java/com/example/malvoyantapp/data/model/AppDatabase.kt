package com.example.malvoyantapp.data.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.malvoyantapp.data.model.device.Converters
import com.example.malvoyantapp.data.model.device.Device
import com.example.malvoyantapp.data.model.device.DeviceDao
import com.example.malvoyantapp.data.model.settings.SettingsPreference
import com.example.malvoyantapp.data.model.settings.SettingsPreferenceDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Device::class, SettingsPreference::class], version = 2)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun settingsPreferenceDao(): SettingsPreferenceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope? = null): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val builder = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )

                // Add migration strategy
                builder.fallbackToDestructiveMigration()

                // Add callback if scope is provided
                scope?.let { coroutineScope ->
                    builder.addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Initialize with default settings
                            coroutineScope.launch(Dispatchers.IO) {
                                INSTANCE?.settingsPreferenceDao()?.insertSettings(
                                    SettingsPreference(
                                        id = 1,
                                        isVocalActive = true,
                                        isHapticActive = false,
                                        isSmsActive = false
                                    )
                                )
                            }
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            // Check if settings exist and create if not
                            coroutineScope.launch(Dispatchers.IO) {
                                val dao = INSTANCE?.settingsPreferenceDao()
                                dao?.getSettings()?.collect { settings ->
                                    if (settings == null) {
                                        dao.insertSettings(
                                            SettingsPreference(
                                                id = 1,
                                                isVocalActive = true,
                                                isHapticActive = false,
                                                isSmsActive = false
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    })
                }

                val instance = builder.build()
                INSTANCE = instance
                instance
            }
        }
    }
}