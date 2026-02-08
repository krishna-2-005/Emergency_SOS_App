package com.example.sos.ui.contacts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sos.data.contact.EmergencyContact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    contacts: List<EmergencyContact>,
    onBack: () -> Unit,
    onSaveContact: (EmergencyContact) -> Unit,
    onDeleteContact: (EmergencyContact) -> Unit,
    onMarkPrimary: (EmergencyContact) -> Unit
) {
    var editingContact by remember { mutableStateOf<EmergencyContact?>(null) }
    var isDialogOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Emergency Contacts") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingContact = null
                isDialogOpen = true
            }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add contact")
            }
        }
    ) { padding ->
        if (contacts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "No contacts added yet.")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Use the + button to add a trusted contact.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
            ) {
                items(contacts, key = { it.id }) { contact ->
                    ContactRow(
                        contact = contact,
                        onClick = {
                            editingContact = contact
                            isDialogOpen = true
                        },
                        onDelete = { onDeleteContact(contact) },
                        onMarkPrimary = { onMarkPrimary(contact) }
                    )
                }
            }
        }
    }

    if (isDialogOpen) {
        ContactEditorDialog(
            initial = editingContact,
            onDismiss = { isDialogOpen = false },
            onSave = { contact ->
                onSaveContact(contact)
                isDialogOpen = false
            }
        )
    }
}

@Composable
private fun ContactRow(
    contact: EmergencyContact,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onMarkPrimary: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = contact.name, fontWeight = FontWeight.Bold)
                Text(text = contact.phoneNumber)
                val smsLabel = if (contact.sendSms) "SMS enabled" else "SMS disabled"
                Text(text = smsLabel)
            }
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onDelete) {
                    Text(text = "Delete")
                }
                TextButton(onClick = onMarkPrimary) {
                    Text(text = if (contact.primaryCall) "Primary" else "Make primary")
                }
            }
        }
    }
}

@Composable
private fun ContactEditorDialog(
    initial: EmergencyContact?,
    onDismiss: () -> Unit,
    onSave: (EmergencyContact) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var phone by remember(initial) { mutableStateOf(initial?.phoneNumber ?: "") }
    var smsEnabled by remember(initial) { mutableStateOf(initial?.sendSms ?: true) }
    var primary by remember(initial) { mutableStateOf(initial?.primaryCall ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank() && phone.isNotBlank()) {
                    onSave(
                        EmergencyContact(
                            id = initial?.id ?: 0,
                            name = name.trim(),
                            phoneNumber = phone.trim(),
                            sendSms = smsEnabled,
                            primaryCall = primary
                        )
                    )
                }
            }) {
                Text(text = "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        },
        title = { Text(text = if (initial == null) "Add Contact" else "Edit Contact") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(text = "Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(text = "Phone") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = smsEnabled, onCheckedChange = { smsEnabled = it })
                    Text(text = "Send SMS to this contact")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = primary, onCheckedChange = { primary = it })
                    Text(text = "Call this contact first")
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun ContactsScreenPreview() {
    ContactsScreen(
        contacts = listOf(
            EmergencyContact(1, "Alice", "1234567890", true, true),
            EmergencyContact(2, "Bob", "9876543210", true, false)
        ),
        onBack = {},
        onSaveContact = {},
        onDeleteContact = {},
        onMarkPrimary = {}
    )
}
