package com.example.malvoyantapp.data.network

import com.example.malvoyantapp.data.model.DeviceMessage
import com.google.gson.Gson
import okhttp3.*
import okio.ByteString
import org.json.JSONObject

class WebSocketClient {
    private var webSocket: WebSocket? = null
    private val client = OkHttpClient()
    private val gson = Gson()
    private var onMessageReceived: ((DeviceMessage) -> Unit)? = null

    fun connect(onMessageReceived: (DeviceMessage) -> Unit) {
        this.onMessageReceived = onMessageReceived
        val request = Request.Builder()
            .url("ws://10.0.2.2:8765")
            .build()

        webSocket = client.newWebSocket(request, webSocketListener)
    }

    fun sendMessage(message: String) {
        webSocket?.send(message) ?: throw IllegalStateException("WebSocket not connected")
    }

    fun close() {
        webSocket?.close(1000, "Normal closure")
        webSocket = null
    }

    private fun parseMessage(text: String): DeviceMessage {
        val json = JSONObject(text)
        return when (json.getString("type")) {
            "DEVICE_STATUS" -> gson.fromJson(text, DeviceMessage.DeviceStatus::class.java)
            else -> DeviceMessage.Error("Type de message inconnu")
        }
    }

    private val webSocketListener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            println("WebSocket connecté")
            webSocket.send("SUBSCRIBE_DEVICES")
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            println("Message reçu : $text")
            try {
                val message = parseMessage(text)
                onMessageReceived?.invoke(message)
            } catch (e: Exception) {
                onMessageReceived?.invoke(DeviceMessage.Error("Erreur de parsing: ${e.message}"))
            }
        }

        override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
            // Handle binary messages if needed
            println("Binary message received")
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            println("WebSocket closing: $code - $reason")
            webSocket.close(1000, null)
            this@WebSocketClient.webSocket = null
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            println("WebSocket closed: $code - $reason")
            this@WebSocketClient.webSocket = null
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            println("WebSocket failure: ${t.message}")
            onMessageReceived?.invoke(DeviceMessage.Error("Erreur de connexion: ${t.message}"))
            this@WebSocketClient.webSocket = null
        }
    }
}