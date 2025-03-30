package com.example.malvoyantapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import com.example.malvoyantapp.ui.screens.PointDepartScreen
import androidx.compose.runtime.*
import com.example.malvoyantapp.core.PhoneUtils
import com.example.malvoyantapp.ui.screens.*

import com.example.malvoyantapp.ui.theme.MalvoyantAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UrgenceScreen(
                onEmergencyButtonClick = {
                    PhoneUtils.makePhoneCall(this,"0555454797")
                    PhoneUtils.sendSms(this,"0555454797","hey you")
                }
            )

        }


    }
}
