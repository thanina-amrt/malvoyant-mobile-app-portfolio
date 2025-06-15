package com.example.malvoyantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.malvoyantapp.Guidage.GuidageManager
import com.example.malvoyantapp.ui.theme.AppColors
import com.example.malvoyantapp.ui.theme.Typography
import com.example.malvoyantapp.viewModels.NavigationViewModel
import com.example.malvoyantapp.viewModels.NavigationViewModel.NavigationState

@Composable
fun ItineraireScreen(
    viewModel: NavigationViewModel,
    onEndNavigationClick: () -> Unit ,
    onObjectDetectClick: () -> Unit,
    guidageManager: GuidageManager? = null
) {
    val navigationState by viewModel.navigationState.collectAsState()
    val currentInstruction by viewModel.currentInstruction.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBlue),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "Navigation en cours",
            color = AppColors.AccentYellow,
            style = Typography.titleLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = AppColors.White.copy(alpha = 0.1f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (navigationState) {
                    is NavigationState.Navigating -> {
                        currentInstruction?.let { instruction ->
                            Text(
                                text = instruction.message,
                                color = AppColors.White,
                                style = Typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            instruction.distance?.let { distance ->
                                Text(
                                    text = "Distance: ${String.format("%.1f", distance)} mètres",
                                    color = AppColors.White,
                                    style = Typography.bodyMedium
                                )
                            }
                        }
                    }
                    is NavigationState.Recalculating -> {
                        Text(
                            text = "Recalcul de l'itinéraire...",
                            color = AppColors.White,
                            style = Typography.bodyLarge
                        )
                    }
                    is NavigationState.Arrived -> {
                        Text(
                            text = "Vous êtes arrivé à destination!",
                            color = AppColors.White,
                            style = Typography.bodyLarge
                        )
                    }
                    is NavigationState.Error -> {
                        Text(
                            text = (navigationState as NavigationState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            style = Typography.bodyLarge
                        )
                    }
                    else -> {}
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onObjectDetectClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.White.copy(alpha = 0.2f)
            )
        ) {
            Text(
                text = "Object detection",
                color = AppColors.White,
                style = Typography.bodyLarge
            )
        }
        Button(
            onClick = {guidageManager?.terminerNavigation()
                onEndNavigationClick()},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.White.copy(alpha = 0.2f)
            )
        ) {
            Text(
                text = "Arrêter la navigation",
                color = AppColors.White,
                style = Typography.bodyLarge
            )
        }
    }
}