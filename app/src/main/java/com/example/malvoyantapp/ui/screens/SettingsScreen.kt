import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.malvoyantapp.data.model.AppDatabase
import com.example.malvoyantapp.data.repository.SettingsRepository
import com.example.malvoyantapp.ui.components.DoubleClickToggleButton
import com.example.malvoyantapp.ui.components.SettingsButton
import com.example.malvoyantapp.viewModels.SettingsViewModel
import com.example.malvoyantapp.viewModels.SettingsViewModelFactory

@Composable
fun SettingsScreen(onBackClick: () -> Unit,onHapticDetailClick: () -> Unit) {
    // Get application context
    val context = LocalContext.current

    // Initialize the database, repository, and viewModel directly
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context, scope) }

    val repository = remember { SettingsRepository(database.settingsPreferenceDao()) }
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(repository)
    )

    // Collect settings from StateFlow
    val settings by settingsViewModel.settings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E289B)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Settings",
            color = Color(0xFFFFD700),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        DoubleClickToggleButton(
            label = "Guidage Vocal",
            isActive = settings.isVocalActive,
            onToggle = { settingsViewModel.toggleVocalGuidance(!settings.isVocalActive) },
            activeBorderColor = Color(0xFFFFD700)
        )

        DoubleClickToggleButton(
            label = "Guidage Haptique",
            isActive = settings.isHapticActive,
            onToggle = { settingsViewModel.toggleHapticGuidance(!settings.isHapticActive) }
        )

        DoubleClickToggleButton(
            label = "Envoi de SMS automatique",
            isActive = settings.isSmsActive,
            onToggle = { settingsViewModel.toggleSmsAutoSend(!settings.isSmsActive) }
        )

        SettingsButton(
            text = "Details sur le guidage haptique",
            onClick = onHapticDetailClick
        )

        Spacer(modifier = Modifier.height(60.dp))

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