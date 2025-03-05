package com.example.malvoyantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malvoyantapp.ui.theme.AppColors

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    var selectedButton by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBlue),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(modifier = Modifier.height(64.dp))

        Text(
            text = "Accueil",
            color = AppColors.AccentYellow,
            fontSize = 36.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        val buttons = listOf("Urgence", "Navigation", "Mes Dispositifs", "Settings", "Aidant")

        buttons.forEach { buttonText ->
            Button(
                onClick = { selectedButton = buttonText },
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .height(80.dp)
                    .border(
                        width = 2.dp,
                        color = if (selectedButton == buttonText) AppColors.AccentYellow else AppColors.White
                    ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent
                )
            ) {
                Text(
                    text = buttonText,
                    color = AppColors.White,
                    fontSize = 24.sp,
                    fontWeight = if (selectedButton == buttonText) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}