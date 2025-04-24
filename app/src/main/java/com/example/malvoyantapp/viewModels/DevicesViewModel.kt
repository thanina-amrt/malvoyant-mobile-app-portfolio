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

    private val _navigationDistance = MutableStateFlow<String>("")
    val navigationDistance: StateFlow<String> = _navigationDistance

    private val _mpuData = MutableStateFlow<JSONObject?>(null)
    val mpuData: StateFlow<JSONObject?> = _mpuData

    private val _wifiData = MutableStateFlow<JSONObject?>(null)
    val wifiData: StateFlow<JSONObject?> = _wifiData

    private val _connectionState = MutableStateFlow<Boolean>(false)
    val connectionState: StateFlow<Boolean> = _connectionState

    init {
        try {
            val database = AppDatabase.getDatabase(application)
            repository = DeviceRepositoryImpl(database.deviceDao())
            loadDevices()
            discoverAndConnect()
        } catch (e: Exception) {
            Log.e("DevicesViewModel", "Error initializing ViewModel", e)
            _devices.value = emptyList()
        }
    }

    private fun discoverAndConnect() {
        webSocketService.discoverServer { serverAddress ->
            Log.d("DevicesViewModel", "Server discovered at: $serverAddress")
            connectToServer()
        }
    }

    private fun connectToServer() {
        webSocketService.connect(
            onStateUpdate = { deviceData ->
                updateDeviceFromServer(deviceData)
            },
            onDistanceUpdate = { distanceData ->
                viewModelScope.launch {
                    _navigationDistance.value = distanceData.optString("distance", "")
                    Log.d("DevicesViewModel", "Distance update: ${_navigationDistance.value}")
                }
            },
            onMpuData = { mpuData ->
                viewModelScope.launch {
                    _mpuData.value = mpuData
                    Log.d("DevicesViewModel", "MPU data update: $mpuData")
                }
            },
            onWifiData = { wifiData ->
                viewModelScope.launch {
                    _wifiData.value = wifiData
                    Log.d("DevicesViewModel", "WiFi data update: $wifiData")
                }
            }
        )
        updateConnectionState()
    }

    private fun updateConnectionState() {
        viewModelScope.launch {
            _connectionState.value = webSocketService.isConnected()
        }
    }

    private fun updateDeviceFromServer(data: JSONObject) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val deviceId = data.optInt("device_id", -1)
                if (deviceId == -1) {
                    Log.e("DevicesViewModel", "Invalid device ID received from server")
                    return@launch
                }

                val device = Device(
                    deviceId = deviceId,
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
                        else -> OperationalStatus.EN_PANNE
                    },
                    connectionStatus = if (webSocketService.isConnected()) 
                        ConnectionStatus.ACTIVE 
                    else 
                        ConnectionStatus.INACTIVE
                )
                val existingDevice = repository.getDevice(deviceId)
                if (existingDevice == null) {
                    repository.insertDevice(device)
                    Log.d("DevicesViewModel", "New device inserted: $device")
                } else {
                    repository.updateDevice(device)
                    Log.d("DevicesViewModel", "Device updated: $device")
                }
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

    fun startNavigation() {
        webSocketService.startNavigation()
        Log.d("DevicesViewModel", "Navigation started")
    }

    fun stopNavigation() {
        webSocketService.stopNavigation()
        Log.d("DevicesViewModel", "Navigation stopped")
    }

    fun isNavigating() = webSocketService.isNavigating()

    fun isConnected() = webSocketService.isConnected()

    fun reconnect() {
        discoverAndConnect()
    }

    override fun onCleared() {
        super.onCleared()
        webSocketService.disconnect()
    }
}