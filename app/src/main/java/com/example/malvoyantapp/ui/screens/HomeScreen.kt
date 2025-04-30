package com.example.malvoyantapp.ui.screens

import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border

import android.os.Build

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.malvoyantapp.ui.theme.AppColors
import com.example.malvoyantapp.ui.theme.Typography

@Composable
fun HomeScreen(
    onNavigationClick: () -> Unit,
    onDispositifStateClick: () -> Unit,
    onUrgenceClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAidantClick: () -> Unit = {} ,
    onNavigateToObjectDetection : () -> Unit = {}
) {
    val context = LocalContext.current

    val hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else true

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Handle permission result if needed
    }

    // Request permission every time this composable is entered
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBlue),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "Accueil",
            color = AppColors.AccentYellow,
            style = Typography.titleLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        val buttons = listOf(
            "Urgence",
            "Navigation",
            "Mes Dispositifs",
            "Settings",
            "Aidant"
        )

        buttons.forEach { buttonText ->
            Button(
                onClick = {
                    if (buttonText == "Urgence") {
                        onUrgenceClick()
                    } else if (buttonText == "Navigation") {
                        onNavigationClick()
                    }
                     else if (buttonText == "Mes Dispositifs") {
                        onDispositifStateClick()
                    } else if (buttonText == "Settings") {
                        onSettingsClick()
                    } else if (buttonText == "Aidant") {
                        onAidantClick()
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
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    contentColor = AppColors.White
                )
            ) {
                Text(
                    text = buttonText,
                    color = AppColors.White,
                    style = Typography.bodyLarge
                )
            }
        }

        Button(
            onClick ={ onNavigateToObjectDetection()},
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
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = AppColors.White
            )

        )
        {
            Text(
                text = "Object detection",
                color = AppColors.White,
                style = Typography.bodyLarge
            )
        }
    }
}
