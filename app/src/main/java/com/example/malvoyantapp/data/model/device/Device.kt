package com.example.malvoyantapp.data.model.device

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Device(
    @PrimaryKey val serialNumber: Int,
    val type: DeviceType,
    val operationalStatus: OperationalStatus,
    val connectionStatus: ConnectionStatus,
    val mpuStatus: MpuStatus,
    val ultrasonicStatus: UltrasonicStatus,
    val batteryLevel: Int
)