package com.ianchoi.bandbridge.data

import android.content.Context
import com.ianchoi.bandbridge.bluetooth.AndroidBleClient
import com.ianchoi.bandbridge.domain.model.ConnectionStatus
import com.ianchoi.bandbridge.domain.model.ConnectedDevice
import com.ianchoi.bandbridge.domain.model.DiscoveredDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BleBandRepository(
    context: Context,
) : BandRepository {
    private val bleClient = AndroidBleClient(context)

    private val _lastSyncTimeText = MutableStateFlow<String?>(null)
    override val lastSyncTimeText: StateFlow<String?> = _lastSyncTimeText.asStateFlow()

    private val _selectedDevice = MutableStateFlow<DiscoveredDevice?>(null)
    override val selectedDevice: StateFlow<DiscoveredDevice?> = _selectedDevice.asStateFlow()

    override val connectionStatus: StateFlow<ConnectionStatus> = bleClient.connectionStatus
    override val connectedDevice: StateFlow<ConnectedDevice?> = bleClient.connectedDevice
    override val scannedDevices: StateFlow<List<DiscoveredDevice>> = bleClient.discoveredDevices
    override val isScanning: StateFlow<Boolean> = bleClient.isScanning
    override val errorMessage: StateFlow<String?> = bleClient.errorMessage

    override suspend fun startScan() {
        bleClient.startScan()
    }

    override suspend fun stopScan() {
        bleClient.stopScan()
    }

    override suspend fun connect(device: DiscoveredDevice) {
        _selectedDevice.value = device
        bleClient.connect(device)
    }

    override suspend fun connectSelected() {
        val selected = _selectedDevice.value
        if (selected == null) {
            bleClient.clearError()
            return
        }
        bleClient.connect(selected)
    }

    override suspend fun disconnect() {
        bleClient.disconnect()
    }

    override fun clearError() {
        bleClient.clearError()
    }

    override fun close() {
        bleClient.close()
    }
}

