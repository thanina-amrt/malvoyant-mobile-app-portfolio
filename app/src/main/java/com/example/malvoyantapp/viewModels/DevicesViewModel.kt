package com.example.malvoyantapp.viewModels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.malvoyantapp.data.model.AppDatabase
import com.example.malvoyantapp.data.model.device.*
import com.example.malvoyantapp.data.network.WebSocketService
import com.example.malvoyantapp.data.repository.DeviceRepository
import com.example.malvoyantapp.data.repository.DeviceRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

class DevicesViewModel(application: Application) : AndroidViewModel(application) {
    private lateinit var repository: DeviceRepository
    private val webSocketService = WebSocketService()
    
    private val _devices = MutableStateFlow<List<Device>>(emptyList())
    val devices: StateFlow<List<Device>> = _devices

    init {
        try {
            val database = AppDatabase.getDatabase(application)
            repository = DeviceRepositoryImpl(database.deviceDao())
            loadDevices()
            connectToServer()
        } catch (e: Exception) {
            Log.e("DevicesViewModel", "Error initializing ViewModel", e)
            _devices.value = emptyList()
        }
    }

    private fun connectToServer() {
        webSocketService.connect("ws://10.0.2.2:5000") { deviceData ->
            updateDeviceFromServer(deviceData)
        }
    }

    private fun updateDeviceFromServer(data: JSONObject) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val device = Device(
                    serialNumber = repository.getFirstDevice()?.serialNumber ?: 123,
                    batteryLevel = data.optString("battery", "0%")
                        .replace("%", "").toIntOrNull() ?: 0,
                    mpuStatus = when(data.optString("mpu_status")) {
                        "OK" -> MpuStatus.OK
                        else -> MpuStatus.EN_PANNE
                    },
                    ultrasonicStatus = when(data.optString("ultrasonic_status")) {
                        "OK" -> UltrasonicStatus.OK
                        else -> UltrasonicStatus.EN_PANNE
                    },
                    operationalStatus = when(data.optString("status")) {
                        "en service" -> OperationalStatus.EN_SERVICE
                        else -> OperationalStatus.EN_MAINTENANCE
                    },
                    connectionStatus = ConnectionStatus.ACTIVE,
                    type = DeviceType.RASPBERRY_PI
                )
                Log.d("WebSocket", device.batteryLevel.toString())

                repository.updateDevice(device)
                loadDevices()
            } catch (e: Exception) {
                Log.e("DevicesViewModel", "Error updating device", e)
            }
        }
    }

    private fun loadDevices() {
        viewModelScope.launch {
            try {
                repository.getAllDevices().collect { deviceList ->
                    _devices.value = deviceList
                }
            } catch (e: Exception) {
                Log.e("DevicesViewModel", "Error loading devices", e)
                _devices.value = emptyList()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        webSocketService.disconnect()
    }
}