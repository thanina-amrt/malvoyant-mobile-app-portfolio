package com.example.malvoyantapp.data.network

import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject
import java.net.URISyntaxException
import android.os.Handler
import android.os.Looper
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

class WebSocketService {
    private var socket: Socket? = null
    private var isConnected = false
    private val handler = Handler(Looper.getMainLooper())
    private var serverAddress: String? = null
    private var isNavigating = false

    fun discoverServer(onDiscovered: (String) -> Unit) {
        Thread {
            try {
                val socket = DatagramSocket().apply {
                    broadcast = true
                    soTimeout = 5000
                }
                
                val buffer = ByteArray(1024)
                val packet = DatagramPacket(buffer, buffer.size)
                
                socket.receive(packet)
                serverAddress = "http://${packet.address.hostAddress}:5000"
                handler.post { onDiscovered(serverAddress!!) }
                
                socket.close()
            } catch (e: Exception) {
                Log.e("WebSocket", "Server discovery failed", e)
            }
        }.start()
    }

    fun connect(
        onStateUpdate: (JSONObject) -> Unit,
        onDistanceUpdate: (JSONObject) -> Unit,
        onMpuData: (JSONObject) -> Unit,
        onWifiData: (JSONObject) -> Unit
    ) {
        try {
            val options = IO.Options().apply {
                forceNew = true
                reconnection = true
            }

            socket = IO.socket(serverAddress ?: "http://10.0.2.2:5000", options)

            socket?.let { socket ->
                socket.on(Socket.EVENT_CONNECT) {
                    isConnected = true
                    Log.d("WebSocket", "Connected to server")
                }

                socket.on(Socket.EVENT_DISCONNECT) {
                    isConnected = false
                    isNavigating = false
                    Log.d("WebSocket", "Disconnected from server")
                }

                socket.on("state_update") { args ->
                    if (args.isNotEmpty() && args[0] is JSONObject) {
                        onStateUpdate(args[0] as JSONObject)
                    }
                }

                socket.on("distance_update") { args ->
                    if (args.isNotEmpty() && args[0] is JSONObject) {
                        onDistanceUpdate(args[0] as JSONObject)
                    }
                }

                socket.on("mpu_data") { args ->
                    if (args.isNotEmpty() && args[0] is JSONObject) {
                        onMpuData(args[0] as JSONObject)
                    }
                }

                socket.on("wifi_data") { args ->
                    if (args.isNotEmpty() && args[0] is JSONObject) {
                        onWifiData(args[0] as JSONObject)
                    }
                }

                socket.connect()
            }
        } catch (e: URISyntaxException) {
            Log.e("WebSocket", "Error connecting to server", e)
        }
    }

    fun startNavigation() {
        if (isConnected && !isNavigating) {
            socket?.emit("start_navigation")
            isNavigating = true
            Log.d("WebSocket", "Navigation started")
        }
    }

    fun stopNavigation() {
        if (isConnected && isNavigating) {
            socket?.emit("stop_navigation")
            isNavigating = false
            Log.d("WebSocket", "Navigation stopped")
        }
    }

    fun disconnect() {
        stopNavigation()
        socket?.disconnect()
        socket = null
        isConnected = false
        serverAddress = null
    }

    fun isConnected() = isConnected
    fun isNavigating() = isNavigating
}