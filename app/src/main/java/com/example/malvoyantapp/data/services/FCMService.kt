package com.example.malvoyantapp.data.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context.NOTIFICATION_SERVICE
import android.os.Build
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat.getSystemService
import androidx.media3.common.BuildConfig
import com.example.malvoyantapp.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlin.text.get


class FCMService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                sendDeviceTokenToSupabase(token)
            } catch (e: Exception) {
                Log.e(e.toString(), "FCMService: Error sending FCM token")
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.e("FCM Service","FCMService: Message received: $remoteMessage")
    
        remoteMessage.notification?.let {
            val title = it.title ?: "New Notification"
            val body = it.body ?: ""
            showNotification(title, body)
        }
    
        if (remoteMessage.data.isNotEmpty()) {
            Log.e("FCM Service","FCMService: Data payload: ${remoteMessage.data}")
            val title = remoteMessage.data["title"] ?: "New Notification"
            val body = remoteMessage.data["body"] ?: remoteMessage.data["message"] ?: ""
            showNotification(title, body)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun showNotification(title: String, message: String) {
        val channelId = "default_channel_id"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    
        val channel = NotificationChannel(
            channelId,
            "Default Channel",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)

        val builder = Notification.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
    
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    private fun sendDeviceTokenToSupabase(token: String) {
        val client = OkHttpClient()
        val json = """
            {
                "user_id": 1,
                "device_token": "$token",
                "platform": "android",
                "is_active": true
            }
        """.trimIndent()
        val body = json.toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("https://iidhoeaiqxvtydpqgnhy.supabase.co/rest/v1/user_devices")
            .addHeader("apikey", Constants.SUPABASE_API_KEY)
            .addHeader("Authorization", "Bearer ${Constants.SUPABASE_API_KEY}")
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "return=representation")
            .post(body)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Failed to send device token: ${response.code}")
            }
        }
    }
    
}