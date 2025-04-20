package com.example.malvoyantapp.data.network

import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject
import java.net.URISyntaxException

class SocketManager {
    private var socket: Socket? = null
    private val _connectionState = MutableStateFlow<SocketState>(SocketState.Disconnected)
    val connectionState: StateFlow<SocketState> = _connectionState

    init {
        setupSocket()
    }

    private fun setupSocket() {
        try {
            val options = IO.Options().apply {
                reconnection = true
                reconnectionAttempts = 3
                reconnectionDelay = 1000
            }
            socket = IO.socket("the_BACKEND_URL", options)
            
            setupSocketListeners()
        } catch (e: URISyntaxException) {
            Log.e("SocketManager", "Error creating socket", e)
            _connectionState.value = SocketState.Error(e.message ?: "Unknown error")
        }
    }

    private fun setupSocketListeners() {
        socket?.apply {
            on(Socket.EVENT_CONNECT) {
                Log.d("SocketManager", "Connected")
                _connectionState.value = SocketState.Connected
            }
            
            on(Socket.EVENT_DISCONNECT) {
                Log.d("SocketManager", "Disconnected")
                _connectionState.value = SocketState.Disconnected
            }
            
            on(Socket.EVENT_CONNECT_ERROR) { args ->
                val error = args.firstOrNull()?.toString() ?: "Unknown error"
                Log.e("SocketManager", "Connection error: $error")
                _connectionState.value = SocketState.Error(error)
            }
        }
    }

    fun connect() {
        if (_connectionState.value !is SocketState.Connected) {
            socket?.connect()
        }
    }

    fun disconnect() {
        socket?.disconnect()
    }

    fun emit(event: String, data: JSONObject) {
        socket?.emit(event, data)
    }

    fun on(event: String, listener: (Array<Any>) -> Unit) {
        socket?.on(event, listener)
    }

    sealed class SocketState {
        object Connected : SocketState()
        object Disconnected : SocketState()
        data class Error(val message: String) : SocketState()
    }
}