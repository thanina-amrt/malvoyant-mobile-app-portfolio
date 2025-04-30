package com.example.malvoyantapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malvoyantapp.data.model.device.Device
import com.example.malvoyantapp.ui.theme.AppColors
import com.example.malvoyantapp.ui.theme.Typography
import com.example.malvoyantapp.viewModels.DevicesViewModel

@Composable
fun DevicesScreen(viewModel: DevicesViewModel,onBackClick: () -> Unit) {
    val devices by viewModel.devices.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBlue),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "Mes Dispositifs",
            color = AppColors.AccentYellow,
            style = Typography.titleLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        if (devices.isEmpty()) {
            Text(
                text = "Aucun dispositif trouvé",
                color = AppColors.White,
                style = Typography.bodyLarge,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(devices) { device ->
                    DeviceCard(device = device)

                }
            }
        }
        OutlinedButton(
            onClick = onBackClick,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color.White),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0xFF1E289B),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .height(100.dp)
        ) {
            Text(
                text = "Retour",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium

            )
        }
    }
}

@Composable
fun DeviceCard(device: Device) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = AppColors.White,
                shape = RoundedCornerShape(8.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = AppColors.PrimaryBlue
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Serial Number en haut
            Text(
                text = ("Device id : ${device.deviceId.toString()}"),
                color = AppColors.AccentYellow,
                style = Typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeviceInfoItem(
                    label = "État",
                    value = device.operationalStatus.toString(),
                    modifier = Modifier.fillMaxWidth()
                )
                DeviceInfoItem(
                    label = "Connexion",
                    value = device.connectionStatus.toString(),
                    modifier = Modifier.fillMaxWidth()
                )
                DeviceInfoItem(
                    label = "Ultrasonic / Mpu Status",
                    value = ("ultrasonic : ${device.ultrasonicStatus.toString()} " +
                            "\nmpu : ${device.mpuStatus.toString()}"),
                    modifier = Modifier.fillMaxWidth()
                )
                DeviceInfoItem(
                    label = "Batterie",
                    value = "${device.batteryLevel}%",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DeviceInfoItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = AppColors.White.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                color = AppColors.White,
                style = Typography.bodyMedium
            )
            Text(
                text = value,
                color = AppColors.White,
                style = Typography.bodyLarge
            )
        }
    }
}