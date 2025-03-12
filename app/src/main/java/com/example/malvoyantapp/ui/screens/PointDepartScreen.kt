package com.example.malvoyantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.malvoyantapp.ui.theme.AppColors
import com.example.malvoyantapp.ui.theme.Typography
import androidx.compose.ui.platform.LocalDensity

@Composable
fun PointDepartScreen(
    onBackClick: () -> Unit,
    onPointInteretClick: () -> Unit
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
            text = "Point de départ",
            color = AppColors.AccentYellow,
            style = Typography.titleLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Current position button with dynamic height

        val text = "Position actuelle : ESI - Zone de déplacement "
        val maxCharsPerLine = 30
        val lines = text.chunked(maxCharsPerLine)
        val height = minOf((80 + ((lines.size - 1) * 20)),120)
        val buttonHeight = height.dp

        Button(
            onClick = { },
            modifier = Modifier
                .padding(horizontal = 2.dp, vertical = 2.dp)
                .fillMaxWidth()
                .height(buttonHeight)
                .verticalScroll(rememberScrollState())
        
                .border(
                    width = 2.dp,
                    color = AppColors.White,
                    shape = RoundedCornerShape(8.dp)
                ),
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color.Transparent
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = text,
                color = AppColors.White,
                style = Typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }

        // Choose POI button
        Button(
            onClick = {
                onPointInteretClick()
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
            ),

        ) {
            Text(
                text = "Choisir un point d'intérêt",
                color = AppColors.White,
                style = Typography.bodyLarge
            )
        }

        // Back button
        Button(
            onClick = { onBackClick() },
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
            ),

        ) {
            Text(
                text = "Retour",
                color = AppColors.White,
                style = Typography.bodyLarge
            )
        }
    }
}