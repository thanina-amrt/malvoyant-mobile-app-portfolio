package com.example.malvoyantapp.core

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.firebase.database.*
import com.google.firebase.database.FirebaseDatabase
import org.jitsi.meet.sdk.JitsiMeetActivity
import org.jitsi.meet.sdk.JitsiMeetConferenceOptions
import java.net.URL

object VideoCallUtils {
    private const val TAG = "CallManager"
    private const val ROOM_ID_PREFIX = "VideoCallRoom_"
    private const val CALLER_ID = "UserA"
    private const val CALLEE_ID = "UserB"

    private lateinit var database: FirebaseDatabase
    private lateinit var callsRef: DatabaseReference
    private var currentCallId: String? = null
    private var callStatusListener: ValueEventListener? = null

    fun initialize() {
        database = FirebaseDatabase.getInstance()
        callsRef = database.getReference("calls")
    }

    fun cleanup() {
        // Supprimer les listeners pour éviter les fuites de mémoire
        if (currentCallId != null && callStatusListener != null) {
            callsRef.child(currentCallId!!).removeEventListener(callStatusListener!!)
            currentCallId = null
            callStatusListener = null
        }
    }

    fun initiateCall(context: Context) {

        currentCallId = "videocallkotlintest"

        val callData = mapOf(
            "caller" to CALLER_ID,
            "callee" to CALLEE_ID,
            "status" to "ringing",
            "timestamp" to ServerValue.TIMESTAMP,
            "roomId" to currentCallId
        )

        val newCallRef = callsRef.child(currentCallId!!)

        newCallRef.setValue(callData).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Appel en cours...", Toast.LENGTH_SHORT).show()
                newCallRef.onDisconnect().removeValue()
                listenForCallResponse(context, newCallRef)
            } else {
                Toast.makeText(context, "Échec de l'appel: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Erreur lors de l'initiation de l'appel", task.exception)
            }
        }
    }


    private fun listenForCallResponse(context: Context, callRef: DatabaseReference) {
        callStatusListener = callRef.child("status").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                when (snapshot.getValue(String::class.java)) {
                    "accepted" -> {
                        Toast.makeText(context, "Appel accepté", Toast.LENGTH_SHORT).show()
                        joinJitsiMeeting(context, currentCallId!!)
                    }
                    "declined" -> {
                        Toast.makeText(context, "Appel refusé", Toast.LENGTH_SHORT).show()
                        cleanup()
                        callRef.removeValue() // Nettoyer la base de données
                    }
                    "ended" -> {
                        Toast.makeText(context, "Appel terminé", Toast.LENGTH_SHORT).show()
                        cleanup()
                        callRef.removeValue() // Nettoyer la base de données
                    }
                    "ringing" -> {
                        // État initial, on attend
                    }
                    null -> {
                        // L'appel a été supprimé ou n'existe plus
                        Toast.makeText(context, "L'appel n'est plus disponible", Toast.LENGTH_SHORT).show()
                        cleanup()
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Erreur d'écoute: ${error.message}")
                Toast.makeText(context, "Erreur de connexion", Toast.LENGTH_SHORT).show()
                cleanup()
            }
        })
    }

    private fun joinJitsiMeeting(context: Context, roomId: String) {
        try {
            val options = JitsiMeetConferenceOptions.Builder()
                .setRoom(roomId)
                .setAudioMuted(false)
                .setVideoMuted(false)
                .build()

            JitsiMeetActivity.launch(context, options)
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors du lancement de Jitsi", e)
            Toast.makeText(context, "Erreur de lancement de l'appel vidéo", Toast.LENGTH_SHORT).show()
        }
    }

    // Pour terminer un appel en cours
    fun endCurrentCall() {
        if (currentCallId != null) {
            callsRef.child(currentCallId!!).child("status").setValue("ended")
            cleanup()
        }
    }
}