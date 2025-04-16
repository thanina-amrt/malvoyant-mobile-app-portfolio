package com.example.malvoyantapp.data.repository

import com.example.malvoyantapp.data.model.DeviceMessage
import com.example.malvoyantapp.data.network.WebSocketClient

class DeviceStateRepository {
    private val webSocketClient = WebSocketClient()

    fun connect(onMessageReceived: (DeviceMessage) -> Unit) {
        webSocketClient.connect(onMessageReceived)
    }

    fun sendMessage(message: String) {
        webSocketClient.sendMessage(message)
    }

    fun close() {
        webSocketClient.close()
    }
}
