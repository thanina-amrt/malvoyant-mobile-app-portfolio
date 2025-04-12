package com.example.malvoyantapp.data.repository

import com.example.malvoyantapp.data.model.device.Device
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    fun getAllDevices(): Flow<List<Device>>
    suspend fun insertDevices(devices: List<Device>)
}