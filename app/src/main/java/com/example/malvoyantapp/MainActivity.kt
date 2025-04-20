package com.example.malvoyantapp

import SettingsScreen
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.malvoyantapp.core.VideoCallUtils
import com.example.malvoyantapp.ui.screens.GuidageHaptiqueScreen

import com.example.malvoyantapp.ui.screens.VideoCallScreen


import com.example.malvoyantapp.ui.theme.MalvoyantAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VideoCallUtils.initialize()
        setContent {
//            AidantScreen(
//                onCallClick = {
//                    PhoneUtils.makePhoneCall(this, "0555454797")
//                },
//                onChangeAidantClick = {}
//            )
          AppNavigation()
        }}}
//            Surface(
//                modifier = Modifier.fillMaxSize(),
//                color = MaterialTheme.colorScheme.background
//            ) {
//                VideoCallScreen(
//                    onCallButtonClick = {
//                        VideoCallUtils.initiateCall(this)
//                    }
//                )
//            }
//
//        }
//
//
//    }
//    override fun onDestroy() {
//        // Nettoyer les ressources lors de la fermeture de l'application
//        VideoCallUtils.cleanup()
//        super.onDestroy()
//    }

