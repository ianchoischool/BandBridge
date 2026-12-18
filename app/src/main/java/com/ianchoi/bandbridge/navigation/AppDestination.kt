package com.ianchoi.bandbridge.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Home : AppDestination("home", "Home", Icons.Outlined.Home)
    data object Devices : AppDestination("devices", "Devices", Icons.Outlined.Devices)
    data object DeviceInfo : AppDestination("device_info", "Device Info", Icons.Outlined.Info)
    data object Settings : AppDestination("settings", "Settings", Icons.Outlined.Settings)
}

val bottomNavigationDestinations = listOf(
    AppDestination.Home,
    AppDestination.Devices,
    AppDestination.DeviceInfo,
    AppDestination.Settings,
)

