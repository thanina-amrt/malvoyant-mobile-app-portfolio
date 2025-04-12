package com.example.malvoyantapp.data.model

sealed class DeviceMessage {
    data class DeviceStatus(
        val deviceId: String,
        val type: String,
        val batteryLevel: Int,
        val operationalStatus: String,
        val connectionStatus: String
    ) : DeviceMessage()

    data class Error(
        val message: String
    ) : DeviceMessage()
}