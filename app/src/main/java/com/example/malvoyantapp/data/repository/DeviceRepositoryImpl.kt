package com.example.malvoyantapp.data.repository

import com.example.malvoyantapp.data.model.device.Device
import com.example.malvoyantapp.data.model.device.DeviceDao
import kotlinx.coroutines.flow.Flow

class DeviceRepositoryImpl(private val deviceDao: DeviceDao) : DeviceRepository {
    override fun getAllDevices(): Flow<List<Device>> {
        return deviceDao.getAllDevices()
    }

    override suspend fun insertDevice(devices: Device) {
        deviceDao.insertDevice(devices)
    }

    override suspend fun getDevice(serialNumber: Int): Device? {
        return deviceDao.getDevice(serialNumber)
    }

    override suspend fun updateDevice(device: Device) {
        deviceDao.updateDevice(device)
    }

    override fun getFirstDevice(): Device? {
        return deviceDao.getFirstDevice()
    }
}