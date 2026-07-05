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
import com.kinconnectai.ui.familyvoice.FamilyVoiceScreen
import com.kinconnectai.ui.medication.MedicationScreen
import com.kinconnectai.ui.more.MoreScreen
import com.kinconnectai.ui.privacy.PrivacyConsentScreen
import com.kinconnectai.ui.theme.KinConnectAITheme
import com.kinconnectai.ui.wellness.MoodCheckInScreen
import com.kinconnectai.ui.wellness.WellnessScreen

/**
 * Primary bottom-navigation tabs. Limited to 5 items so the tap targets
 * remain large enough for elderly users. Secondary features (Family Voice,
 * Mood, Privacy) live under the "More" tab.
 */
private enum class AppTab(val label: String, val emoji: String) {
    Chat("Companion", "💬"),
    Medication("Medication", "💊"),
    Wellness("Wellness", "🧠"),
    Emergency("Emergency", "🆘"),
    More("More", "☰")
}

/**
 * Sub-destinations reachable from the "More" tab. These are shown as
 * large, clearly-labeled cards inside [MoreScreen] and navigate to their
 * own full-screen composable when tapped.
 */
private enum class MoreDestination {
    Hub, FamilyVoice, Mood, Privacy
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
                var moreDestination by rememberSaveable {
                    mutableStateOf(MoreDestination.Hub)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            AppTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = {
                                        if (tab == AppTab.More) {
                                            // Reset to Hub when tapping More tab
                                            moreDestination = MoreDestination.Hub
                                        }
                                        selectedTab = tab
                                    },
                                    icon = { Text(tab.emoji) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    when (selectedTab) {
                        AppTab.Chat -> CompanionScreen(modifier = Modifier.padding(innerPadding))
                        AppTab.Medication -> MedicationScreen(modifier = Modifier.padding(innerPadding))
                        AppTab.Wellness -> WellnessScreen(modifier = Modifier.padding(innerPadding))
                        AppTab.Emergency -> EmergencyScreen(modifier = Modifier.padding(innerPadding))
                        AppTab.More -> {
                            when (moreDestination) {
                                MoreDestination.Hub -> MoreScreen(
                                    onFamilyVoiceClick = { moreDestination = MoreDestination.FamilyVoice },
                                    onMoodClick = { moreDestination = MoreDestination.Mood },
                                    onPrivacyClick = { moreDestination = MoreDestination.Privacy },
                                    modifier = Modifier.padding(innerPadding)
                                )
                                MoreDestination.FamilyVoice -> FamilyVoiceScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                                MoreDestination.Mood -> MoodCheckInScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                                MoreDestination.Privacy -> PrivacyConsentScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
