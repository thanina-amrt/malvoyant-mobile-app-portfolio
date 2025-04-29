package com.example.malvoyantapp.ui.components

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


@Composable
fun DoubleClickToggleButton(
    label: String,
    isActive: Boolean,
    onToggle: () -> Unit,
    activeBorderColor: Color = Color(0xFF60AFFF)
) {
    var lastClickTime by remember { mutableStateOf(0L) }

    val buttonText = "$label : ${if (isActive) "Activé" else "Desactivé"}"
    val borderColor = if (isActive) activeBorderColor else Color(0xFF60AFFF)

    OutlinedButton(
        onClick = {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastClickTime <= 500) {
                // Double-clic détecté
                onToggle()
            }
            lastClickTime = currentTime
        },
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0xFF1E289B),
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 6.dp)
            .height(100.dp)
    ) {
        Text(
            text = buttonText,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
