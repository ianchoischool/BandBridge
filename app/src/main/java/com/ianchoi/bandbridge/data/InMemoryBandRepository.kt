package com.ianchoi.bandbridge.data

import com.ianchoi.bandbridge.domain.model.ConnectionStatus
import com.ianchoi.bandbridge.domain.model.ConnectedDevice
import com.ianchoi.bandbridge.domain.model.DiscoveredDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryBandRepository : BandRepository {
    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    override val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _connectedDevice = MutableStateFlow<ConnectedDevice?>(null)
    override val connectedDevice: StateFlow<ConnectedDevice?> = _connectedDevice.asStateFlow()

    private val _lastSyncTimeText = MutableStateFlow<String?>(null)
    override val lastSyncTimeText: StateFlow<String?> = _lastSyncTimeText.asStateFlow()

    private val _scannedDevices = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    override val scannedDevices: StateFlow<List<DiscoveredDevice>> = _scannedDevices.asStateFlow()

    private val _selectedDevice = MutableStateFlow<DiscoveredDevice?>(null)
    override val selectedDevice: StateFlow<DiscoveredDevice?> = _selectedDevice.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    override suspend fun startScan() {
        _isScanning.value = false
    }

    override suspend fun stopScan() {
        _isScanning.value = false
    }

    override suspend fun connect(device: DiscoveredDevice) {
        _selectedDevice.value = device
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
    }

    override suspend fun connectSelected() {
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
    }

    override suspend fun disconnect() {
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
        _connectedDevice.value = null
    }

    override fun clearError() {
        _errorMessage.value = null
    }

    override fun close() = Unit
}

