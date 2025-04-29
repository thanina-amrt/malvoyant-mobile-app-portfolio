package com.example.malvoyantapp

import android.app.Application
import com.example.malvoyantapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class MalvoyantApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger(Level.ERROR) // Use ERROR level to avoid Koin Android logger issues
            androidContext(this@MalvoyantApp)
            modules(appModule)
        }
    }
}