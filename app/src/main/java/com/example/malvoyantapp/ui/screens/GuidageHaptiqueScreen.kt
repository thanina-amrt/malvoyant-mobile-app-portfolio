package com.example.malvoyantapp.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GuidageHaptiqueScreen(
    onBackClicked: () -> Unit
) {
    val darkBlue = Color(0xFF1E3A8A)
    val buttonBlue = Color(0xFF2952CC)
    val lightBlue = Color(0xFF4C7DFF)
    val goldYellow = Color(0xFFFFD700)
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Guidage\nHaptique",
                color = goldYellow,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DirectionButton(
                    text = "Bip court : Succès",
                    buttonColor = buttonBlue,
                    borderColor = lightBlue
                ) {
                    vibrate(context, VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
                }

                DirectionButton(
                    text = "Bip long : Erreur",
                    buttonColor = buttonBlue,
                    borderColor = lightBlue
                ) {
                    vibrate(context, VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
                }

                DirectionButton(
                    text = "Bip répétitif : Danger",
                    buttonColor = buttonBlue,
                    borderColor = lightBlue
                ) {
                    val pattern = longArrayOf(0, 300, 200, 300, 200, 300)
                    vibrate(context, VibrationEffect.createWaveform(pattern, -1))
                }
            }


            Button(
                onClick = { onBackClicked() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = darkBlue,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, lightBlue),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
                    .height(56.dp)
            ) {
                Text(
                    text = "Retour",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


@Composable
fun DirectionButton(
    text: String,
    buttonColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = Color.White
        ),
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

// Fonction de vibration compatible toutes versions
fun vibrate(context: Context, effect: VibrationEffect) {
    val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    // Vérifie si la vibration est supportée
    if (vibrator?.hasVibrator() == true) {
        vibrator.vibrate(effect)
    }
}

