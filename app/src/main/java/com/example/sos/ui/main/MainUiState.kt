package com.example.sos.ui.main

import com.example.sos.data.contact.EmergencyContact
import com.example.sos.data.settings.EmergencyProfile
import com.example.sos.data.settings.EmergencySettings

data class MainUiState(
    val contacts: List<EmergencyContact> = emptyList(),
    val profile: EmergencyProfile = EmergencyProfile(),
    val settings: EmergencySettings = EmergencySettings(),
    val isFlashlightBlinking: Boolean = false
)
