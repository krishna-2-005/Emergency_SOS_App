package com.example.sos.ui.navigation

sealed class AppDestination(val route: String) {
    data object Home : AppDestination("home")
    data object Contacts : AppDestination("contacts")
    data object Info : AppDestination("info")
}
