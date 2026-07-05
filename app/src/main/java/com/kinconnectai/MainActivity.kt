package com.kinconnectai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.kinconnectai.data.repository.MedicationReminderReceiver
import com.kinconnectai.ui.companion.CompanionScreen
import com.kinconnectai.ui.emergency.EmergencyScreen
import com.kinconnectai.ui.medication.MedicationScreen
import com.kinconnectai.ui.theme.KinConnectAITheme
import com.kinconnectai.ui.wellness.WellnessScreen
import com.kinconnectai.ui.familyvoice.FamilyVoiceScreen

private enum class AppTab(val label: String, val emoji: String) {
    Chat("Companion", "💬"),
    Family("Family", "🗣️"),
    Medication("Medication", "💊"),
    Wellness("Wellness", "🧠"),
    Emergency("Emergency", "🆘")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val openMedicationTab = intent.getBooleanExtra(
            MedicationReminderReceiver.EXTRA_OPEN_MEDICATION_TAB,
            false
        )

        setContent {
            KinConnectAITheme {
                var selectedTab by rememberSaveable {
                    mutableStateOf(if (openMedicationTab) AppTab.Medication else AppTab.Chat)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            AppTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    icon = { Text(tab.emoji) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    when (selectedTab) {
                        AppTab.Chat -> CompanionScreen(modifier = Modifier.padding(innerPadding))
                        AppTab.Family -> FamilyVoiceScreen(modifier = Modifier.padding(innerPadding))
                        AppTab.Medication -> MedicationScreen(modifier = Modifier.padding(innerPadding))
                        AppTab.Wellness -> WellnessScreen(modifier = Modifier.padding(innerPadding))
                        AppTab.Emergency -> EmergencyScreen(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}
