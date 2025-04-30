//package com.example.malvoyantapp.data.network
//
//import android.util.Log
//import io.socket.client.IO
//import io.socket.client.Socket
//import org.json.JSONObject
//import java.net.URISyntaxException
//
//import android.os.Handler
//import android.os.Looper
//
//class WebSocketService {
//    private var socket: Socket? = null
//    private var isConnected = false
//
//    private val handler = Handler(Looper.getMainLooper())
//    private var stateRequestRunnable: Runnable? = null
//
//    fun connect(onStateUpdate: (JSONObject) -> Unit) {
//        try {
//            val options = IO.Options().apply {
//                forceNew = true
//                reconnection = true
//            }
//
//            socket = IO.socket("http://10.0.2.2:5000", options)
//
//            socket?.let { socket ->
//                socket.on(Socket.EVENT_CONNECT) {
//                    isConnected = true
//                    Log.d("WebSocket", "Connected to server")
//
//                    //socket.emit("request_state")
//                    //socket.emit("request_distance")
//
//                    // Start periodic state requests
//                    //startPeriodicStateRequest()
//                }
//
//                socket.on(Socket.EVENT_DISCONNECT) {
//                    isConnected = false
//                    Log.d("WebSocket", "Disconnected from server")
//
//                    //stopPeriodicStateRequest()
//
//                }
//
//                socket.on("state_update") { args ->
//                    if (args.isNotEmpty() && args[0] is JSONObject) {
//                        onStateUpdate(args[0] as JSONObject)
//                    }
//                }
//
//                socket.on("distance_update") { args ->
//                    if (args.isNotEmpty() && args[0] is JSONObject) {
//                        //onDistanceUpdate(args[0] as JSONObject)
//                    }
//                }
//
//                socket.connect()
//            }
//        } catch (e: URISyntaxException) {
//            Log.e("WebSocket", "Error connecting to server", e)
//        }
//    }
//
//    /*private fun startPeriodicStateRequest() {
//        stateRequestRunnable = Runnable {
//            if (isConnected) {
//                socket?.emit("request_state")
//                handler.postDelayed(stateRequestRunnable!!, 5000) // 5000ms = 5 seconds
//            }
//        }
//        handler.post(stateRequestRunnable!!)
//    }
//
//    private fun stopPeriodicStateRequest() {
//        stateRequestRunnable?.let { handler.removeCallbacks(it) }
//    }*/
//
//    fun disconnect() {
//        //stopPeriodicStateRequest()
//        socket?.disconnect()
//        socket = null
//        isConnected = false
//    }
//
//    fun isConnected() = isConnected
//}