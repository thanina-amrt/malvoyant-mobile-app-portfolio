package com.example.malvoyantapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AidantScreen(
    onCallClick: () -> Unit,
    onChangeAidantClick: () -> Unit
) {
    var emailValue by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF3748A5)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Aidant",
            color = Color(0xFFFFD700),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 24.dp)
        )

        OutlinedButton(
            onClick = onCallClick,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color.White),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0xFF3748A5),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp) // 🔵 updated height
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Appel",
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Informations sur votre aidant",
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Button(
            onClick = { },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2B3F8E),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Nom: Amirat",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Prénom: Thanina",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Email:",
            color = Color.White,
            fontSize = 16.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 4.dp),
            textAlign = TextAlign.Start
        )

        OutlinedTextField(
            value = emailValue,
            onValueChange = { emailValue = it },
            placeholder = {
                Text(
                    "Entrez l'email de l'aidant",
                    color = Color.White.copy(alpha = 0.7f)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF1E3A8A),
                unfocusedContainerColor = Color(0xFF1E3A8A),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color(0xFFFFD700),
                unfocusedIndicatorColor = Color(0xFFFFD700)
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp) // 🟨 updated height
                .padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onChangeAidantClick,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0xFFFFD700)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0xFF3748A5),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp) // 🟩 updated height
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Changer l'aidant",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
