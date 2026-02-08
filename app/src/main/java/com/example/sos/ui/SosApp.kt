package com.example.sos.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sos.R
import com.example.sos.ui.contacts.ContactsScreen
import com.example.sos.ui.info.EmergencyInfoScreen
import com.example.sos.ui.main.MainScreen
import com.example.sos.ui.main.MainViewModel
import com.example.sos.ui.navigation.AppDestination

@Composable
fun SosApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val context = LocalContext.current
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result.entries.all { it.value }
        if (granted) {
            pendingAction?.invoke()
        } else {
            Toast.makeText(context, R.string.permissions_required, Toast.LENGTH_SHORT).show()
        }
        pendingAction = null
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun runWithPermissions(permissions: Array<String>, action: () -> Unit) {
        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) {
            action()
            pendingAction = null
        } else {
            pendingAction = action
            permissionLauncher.launch(permissions)
        }
    }

    val sosPermissions = remember {
        arrayOf(
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.CAMERA
        )
    }
    val smsPermissions = remember { arrayOf(Manifest.permission.SEND_SMS) }
    val callPermissions = remember { arrayOf(Manifest.permission.CALL_PHONE) }
    val locationPermissions = remember {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }
    val cameraPermissions = remember { arrayOf(Manifest.permission.CAMERA) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = androidx.compose.material3.MaterialTheme.colorScheme.background
    ) {
        NavHost(navController = navController, startDestination = AppDestination.Home.route) {
            composable(AppDestination.Home.route) {
                MainScreen(
                    state = uiState,
                    onSosClick = {
                        runWithPermissions(sosPermissions) { viewModel.triggerSos() }
                    },
                    onSendSms = {
                        runWithPermissions(smsPermissions) { viewModel.sendEmergencySms() }
                    },
                    onCallPrimary = {
                        runWithPermissions(callPermissions) { viewModel.callPrimaryContact() }
                    },
                    onShareLocation = {
                        runWithPermissions(locationPermissions) { viewModel.shareLocation(context) }
                    },
                    onToggleFlashlight = {
                        if (uiState.isFlashlightBlinking) {
                            viewModel.toggleFlashlight(context)
                        } else {
                            runWithPermissions(cameraPermissions) { viewModel.toggleFlashlight(context) }
                        }
                    },
                    onStopAlerts = { viewModel.stopAlerts(context) },
                    onNavigateToContacts = { navController.navigate(AppDestination.Contacts.route) },
                    onNavigateToInfo = { navController.navigate(AppDestination.Info.route) }
                )
            }
            composable(AppDestination.Contacts.route) {
                ContactsScreen(
                    contacts = uiState.contacts,
                    onBack = { navController.popBackStack() },
                    onSaveContact = { contact -> viewModel.saveContact(contact) },
                    onDeleteContact = { contact -> viewModel.deleteContact(contact) },
                    onMarkPrimary = { contact -> viewModel.markPrimary(contact) }
                )
            }
            composable(AppDestination.Info.route) {
                EmergencyInfoScreen(
                    profile = uiState.profile,
                    settings = uiState.settings,
                    onBack = { navController.popBackStack() },
                    onSaveProfile = { profile -> viewModel.updateProfile(profile) },
                    onUpdateSettings = { settings -> viewModel.updateSettings(settings) }
                )
            }
        }
    }
}
