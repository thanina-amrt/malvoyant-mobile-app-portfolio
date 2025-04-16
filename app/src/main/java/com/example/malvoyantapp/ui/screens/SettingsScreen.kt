package com.example.malvoyantapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malvoyantapp.ui.components.DoubleClickToggleButton
import com.example.malvoyantapp.ui.components.SettingsButton

@Composable
fun SettingsScreen(onBackClick: () -> Unit) {
    // États pour chaque bouton
    var isVocalActive by remember { mutableStateOf(true) }
    var isHapticActive by remember { mutableStateOf(false) }
    var isSmsActive by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E289B)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Settings",
            color = Color(0xFFFFD700),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        DoubleClickToggleButton(
            label = "Guidage Vocal",
            isActive = isVocalActive,
            onToggle = { isVocalActive = !isVocalActive },
            activeBorderColor = Color(0xFFFFD700)
        )

        DoubleClickToggleButton(
            label = "Guidage Haptique",
            isActive = isHapticActive,
            onToggle = { isHapticActive = !isHapticActive }
        )

        DoubleClickToggleButton(
            label = "Envoi de SMS automatique",
            isActive = isSmsActive,
            onToggle = { isSmsActive = !isSmsActive }
        )

        // Bouton d'infos
        SettingsButton(text = "Details sur le guidage haptique")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onBackClick,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color.White),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0xFF1E289B),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .height(56.dp)
        ) {
            Text(
                text = "Retour",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
