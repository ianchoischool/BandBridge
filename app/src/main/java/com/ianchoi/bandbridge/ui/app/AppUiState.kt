package com.ianchoi.bandbridge.ui.app

import com.ianchoi.bandbridge.domain.model.ConnectionStatus
import com.ianchoi.bandbridge.domain.model.ConnectedDevice
import com.ianchoi.bandbridge.domain.model.DiscoveredDevice

data class AppUiState(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val connectedDevice: ConnectedDevice? = null,
    val selectedDevice: DiscoveredDevice? = null,
    val scannedDevices: List<DiscoveredDevice> = emptyList(),
    val isScanning: Boolean = false,
    val errorMessage: String? = null,
    val lastSyncTimeText: String? = null,
    val autoReconnect: Boolean = true,
    val debugLogging: Boolean = false,
)

