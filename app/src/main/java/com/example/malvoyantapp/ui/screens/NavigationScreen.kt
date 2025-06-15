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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.malvoyantapp.ui.theme.AppColors
import com.example.malvoyantapp.ui.theme.Typography
import com.example.malvoyantapp.Guidage.GuidageManager
import com.example.malvoyantapp.data.model.settings.SettingsPreferenceDao
import kotlinx.coroutines.CoroutineScope

@Composable
fun NavigationScreen(
    onBackClick: () -> Unit,
    onPointDepartClick: () -> Unit,
    onStartNavigationClick: () -> Unit,
    guidageManager: GuidageManager? = null // Paramètre optionnel pour le guidage
) {
    val context = LocalContext.current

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
                    when (buttonText) {
                        "Point de depart" -> {
                            onPointDepartClick()
                        }
                        "Navigation" -> {
                            // Déclencher le début de navigation avec sons et vibrations
                            guidageManager?.commencerNavigation()

                            // Puis appeler la fonction de navigation
                            onStartNavigationClick()
                        }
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
        val secondaryButtons = listOf("Retour")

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

// Version alternative si vous voulez créer le GuidageManager directement dans le composable
@Composable
fun NavigationScreenWithBuiltInGuidage(
    onBackClick: () -> Unit,
    onPointDepartClick: () -> Unit,
    onStartNavigationClick: () -> Unit,
    settingsDao: SettingsPreferenceDao,
    coroutineScope: CoroutineScope
) {
    val context = LocalContext.current

    // Créer le GuidageManager localement
    val guidageManager = remember {
        GuidageManager(context, settingsDao, coroutineScope)
    }

    // Gérer la libération des ressources quand le composable est détruit
    DisposableEffect(Unit) {
        onDispose {
            guidageManager.libererToutesRessources()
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
                    when (buttonText) {
                        "Point de depart" -> {
                            onPointDepartClick()
                        }
                        "Navigation" -> {
                            // Déclencher le début de navigation avec sons et vibrations
                            guidageManager.commencerNavigation()

                            // Puis appeler la fonction de navigation
                            onStartNavigationClick()
                        }
                    }
                },
                modifier = Modifier
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .fillMaxWidth()
                    .height(100.dp)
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
        val secondaryButtons = listOf("Retour")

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