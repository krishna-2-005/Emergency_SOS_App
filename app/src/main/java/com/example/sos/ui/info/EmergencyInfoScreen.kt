package com.example.sos.ui.info

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sos.data.settings.EmergencyProfile
import com.example.sos.data.settings.EmergencySettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyInfoScreen(
    profile: EmergencyProfile,
    settings: EmergencySettings,
    onBack: () -> Unit,
    onSaveProfile: (EmergencyProfile) -> Unit,
    onUpdateSettings: (EmergencySettings) -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile.fullName) }
    var bloodGroup by remember(profile) { mutableStateOf(profile.bloodGroup) }
    var allergies by remember(profile) { mutableStateOf(profile.allergies) }
    var notes by remember(profile) { mutableStateOf(profile.additionalNotes) }
    var message by remember(settings) { mutableStateOf(settings.message) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Emergency Info") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = "Profile")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(text = "Name") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = bloodGroup,
                onValueChange = { bloodGroup = it.uppercase() },
                label = { Text(text = "Blood group") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = allergies,
                onValueChange = { allergies = it },
                label = { Text(text = "Allergies") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(text = "Additional notes") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Emergency message")
            OutlinedTextField(
                value = message,
                onValueChange = {
                    message = it
                    onUpdateSettings(settings.copy(message = it))
                },
                label = { Text(text = "Message content") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            ToggleRow(
                title = "Shake to trigger",
                checked = settings.shakeEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(shakeEnabled = it)) }
            )
            ToggleRow(
                title = "Auto call primary contact",
                checked = settings.autoCall,
                onCheckedChange = { onUpdateSettings(settings.copy(autoCall = it)) }
            )
            ToggleRow(
                title = "Blink flashlight",
                checked = settings.flashlightEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(flashlightEnabled = it)) }
            )
            ToggleRow(
                title = "Include location in SMS",
                checked = settings.shareLocation,
                onCheckedChange = { onUpdateSettings(settings.copy(shareLocation = it)) }
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = {
                onSaveProfile(
                    EmergencyProfile(
                        fullName = name,
                        bloodGroup = bloodGroup,
                        allergies = allergies,
                        additionalNotes = notes
                    )
                )
            }) {
                Text(text = "Save profile")
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmergencyInfoScreenPreview() {
    EmergencyInfoScreen(
        profile = EmergencyProfile("Alex", "O+", "Peanuts", "Carry EpiPen"),
        settings = EmergencySettings(),
        onBack = {},
        onSaveProfile = {},
        onUpdateSettings = {}
    )
}
