package com.example.sos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sos.ui.theme.SosTheme
import com.example.sos.feature.notification.SosNotificationManager
import com.example.sos.ui.SosApp
import com.example.sos.ui.main.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SosNotificationManager.ensureChannels(this)
        setContent {
            SosTheme {
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModel.provideFactory(application)
                )
                SosApp(viewModel)
            }
        }
    }
}

