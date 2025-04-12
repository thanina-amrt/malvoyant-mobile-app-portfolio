package com.example.malvoyantapp.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.malvoyantapp.data.model.AppDatabase
import com.example.malvoyantapp.data.model.device.Device
import com.example.malvoyantapp.data.repository.DeviceRepository
import com.example.malvoyantapp.data.repository.DeviceRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DevicesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DeviceRepository
    
    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = _devices

    init {
        val database = AppDatabase.getDatabase(application)
        repository = DeviceRepositoryImpl(database.deviceDao())
        loadDevices()
    }

    private fun loadDevices() {
        viewModelScope.launch {
            repository.getAllDevices().collect { deviceList ->
                _devices.value = deviceList
            }
        }
    }

    fun insertInitialDevices(devices: List<Device>) {
        viewModelScope.launch {
            repository.insertDevices(devices)
        }
    }
}