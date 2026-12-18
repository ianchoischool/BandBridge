package com.ianchoi.bandbridge.data

import com.ianchoi.bandbridge.domain.model.ConnectionStatus
import com.ianchoi.bandbridge.domain.model.ConnectedDevice
import com.ianchoi.bandbridge.domain.model.DiscoveredDevice
import kotlinx.coroutines.flow.StateFlow

interface BandRepository {
    val connectionStatus: StateFlow<ConnectionStatus>
    val connectedDevice: StateFlow<ConnectedDevice?>
    val lastSyncTimeText: StateFlow<String?>
    val scannedDevices: StateFlow<List<DiscoveredDevice>>
    val selectedDevice: StateFlow<DiscoveredDevice?>
    val isScanning: StateFlow<Boolean>
    val errorMessage: StateFlow<String?>

    suspend fun startScan()
    suspend fun stopScan()
    suspend fun connect(device: DiscoveredDevice)
    suspend fun connectSelected()
    suspend fun disconnect()
    fun clearError()
    fun close()
}

