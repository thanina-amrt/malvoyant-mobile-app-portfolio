package com.example.malvoyantapp.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun VideoCallScreen(onCallButtonClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF3748A5)),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onCallButtonClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White
            ),
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = Color(0xFFFFD700),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(4.dp)
        ) {
            Text(
                text = "Appel Video Aidant",
                color = Color.Black,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VideoCallScreenPreview() {
    VideoCallScreen(onCallButtonClick = {})
}