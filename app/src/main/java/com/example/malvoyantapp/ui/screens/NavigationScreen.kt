package com.example.malvoyantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.malvoyantapp.ui.theme.AppColors
import com.example.malvoyantapp.ui.theme.Typography

@Composable
fun NavigationScreen(
    onBackClick: () -> Unit,
    onPointDepartClick: () -> Unit,
    onStartNavigationClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBlue),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "Navigation",
            color = AppColors.AccentYellow,
            style = Typography.titleLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Two-line buttons
        val mainButtons = listOf(
            "Point de depart",
            "Point d'arrive",
            "Navigation"
        )

        mainButtons.forEach { buttonText ->
            Button(
                onClick = {
                    if (buttonText == "Point de depart") {
                        onPointDepartClick()
                    } else if (buttonText == "Navigation") {
                        onStartNavigationClick()
                    }
                  },
                modifier = Modifier
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .fillMaxWidth()
                    .height(100.dp)  // Increased height for two lines
                    .border(
                        width = 2.dp,
                        color = AppColors.White,
                        shape = RoundedCornerShape(8.dp)
                    ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent
                ),
            ) {
                Text(
                    text = buttonText,
                    color = AppColors.White,
                    style = Typography.bodyLarge
                )
            }
        }

        // Single line buttons
        val secondaryButtons = listOf("Aidant", "Retour")

        secondaryButtons.forEach { buttonText ->
            Button(
                onClick = { 
                    if (buttonText == "Retour") {
                        onBackClick()
                    }
                },
                modifier = Modifier
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .fillMaxWidth()
                    .height(80.dp)
                    .border(
                        width = 2.dp,
                        color = AppColors.White,
                        shape = RoundedCornerShape(8.dp)
                    ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent
                )
            ) {
                Text(
                    text = buttonText,
                    color = AppColors.White,
                    style = Typography.bodyLarge
                )
            }
        }
    }
}