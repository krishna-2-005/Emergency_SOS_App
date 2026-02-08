package com.example.sos.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun MainScreen(
    state: MainUiState,
    onSosClick: () -> Unit,
    onSendSms: () -> Unit,
    onCallPrimary: () -> Unit,
    onShareLocation: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onStopAlerts: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToInfo: () -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Emergency SOS",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onSosClick,
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            )
        ) {
            Text(text = "SOS", style = MaterialTheme.typography.headlineLarge)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth(),
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionButton(
                icon = Icons.Default.Message,
                label = "SMS",
                onClick = onSendSms
            )
            QuickActionButton(
                icon = Icons.Default.Call,
                label = "Call",
                onClick = onCallPrimary
            )
            QuickActionButton(
                icon = Icons.Default.LocationOn,
                label = "Share",
                onClick = onShareLocation
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionButton(
                icon = Icons.Default.Lightbulb,
                label = if (state.isFlashlightBlinking) "Flash Off" else "Flash",
                onClick = onToggleFlashlight
            )
            QuickActionButton(
                icon = Icons.Default.Settings,
                label = "Stop",
                onClick = onStopAlerts
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        EmergencySummaryCard(state = state, onNavigateToContacts = onNavigateToContacts)
        Spacer(modifier = Modifier.height(16.dp))
        EmergencyInfoCard(state = state, onNavigateToInfo = onNavigateToInfo)
    }
}

@Composable
private fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = label)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label)
        }
    }
}

@Composable
private fun EmergencySummaryCard(state: MainUiState, onNavigateToContacts: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Emergency Contacts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onNavigateToContacts) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Manage")
                }
            }
            Text(text = "Configured contacts: ${state.contacts.size}")
            val primary = state.contacts.firstOrNull { it.primaryCall }
            if (primary != null) {
                Text(text = "Primary call contact: ${primary.name}")
            }
        }
    }
}

@Composable
private fun EmergencyInfoCard(state: MainUiState, onNavigateToInfo: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Emergency Info",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onNavigateToInfo) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = "Emergency info")
                }
            }
            if (state.profile.fullName.isNotBlank()) {
                Text(text = "Name: ${state.profile.fullName}")
            }
            if (state.profile.bloodGroup.isNotBlank()) {
                Text(text = "Blood group: ${state.profile.bloodGroup}")
            }
            if (state.profile.allergies.isNotBlank()) {
                Text(text = "Allergies: ${state.profile.allergies}")
            }
            if (state.profile.additionalNotes.isNotBlank()) {
                Text(text = "Notes: ${state.profile.additionalNotes}")
            }
        }
    }
}

@Preview
@Composable
private fun MainScreenPreview() {
    MainScreen(
        state = MainUiState(),
        onSosClick = {},
        onSendSms = {},
        onCallPrimary = {},
        onShareLocation = {},
        onToggleFlashlight = {},
        onStopAlerts = {},
        onNavigateToContacts = {},
        onNavigateToInfo = {}
    )
}
