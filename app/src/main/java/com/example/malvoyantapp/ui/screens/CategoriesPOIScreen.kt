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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.malvoyantapp.ui.theme.AppColors
import com.example.malvoyantapp.ui.theme.Typography







@Composable
fun CategoriesPOIScreen(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBlue),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "Liste catégories POIs",
            color = AppColors.AccentYellow,
            style = Typography.titleLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )



        Column (
            horizontalAlignment = Alignment.CenterHorizontally,

            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.8f)
                .border(
                    width = 1.dp,
                    color = Color.Black,
                )
                .verticalScroll(rememberScrollState())

        ){
            Spacer(modifier = Modifier.height(30.dp))

            val buttons = listOf("Restaurants", "Toilettes", "Sorties", "Espaces Verts",
                "Pharmacies", "Magasins", "OK", "Annuler", "Retour")

            buttons.forEach { buttonText ->
                Button(
                    onClick = {
                    },
                    modifier = Modifier
                        .padding(horizontal = 2.dp, vertical = 4.dp)
                        .fillMaxWidth(.85f)
                        .height(80.dp)
                        .border(
                            width = 1.dp,
                            color = AppColors.White,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = AppColors.White
                    ),

                    ) {
                    Text(
                        text = buttonText,
                        color = AppColors.White,
                        style = Typography.bodyLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }

        // Back button
        Button(
            onClick = { onBackClick() },
            modifier = Modifier
                .padding(start = 2.dp, end = 2.dp ,top = 10.dp)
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