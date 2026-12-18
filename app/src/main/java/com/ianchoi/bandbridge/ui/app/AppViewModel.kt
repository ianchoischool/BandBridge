package com.ianchoi.bandbridge.ui.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ianchoi.bandbridge.data.AppContainer
import com.ianchoi.bandbridge.data.BandRepository
import com.ianchoi.bandbridge.domain.model.ConnectionStatus
import com.ianchoi.bandbridge.domain.model.ConnectedDevice
import com.ianchoi.bandbridge.domain.model.DiscoveredDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    private val repository: BandRepository = AppContainer.bandRepository,
) : ViewModel() {
    private data class RepositorySlice(
        val connectionStatus: ConnectionStatus,
        val connectedDevice: ConnectedDevice?,
        val selectedDevice: DiscoveredDevice?,
        val scannedDevices: List<DiscoveredDevice>,
        val isScanning: Boolean,
    )

    private val settingsState = MutableStateFlow(
        AppUiState(
            autoReconnect = true,
            debugLogging = false,
            themeMode = AppThemeMode.SYSTEM,
        ),
    )

    private val repositorySlice = combine(
        repository.connectionStatus,
        repository.connectedDevice,
        repository.selectedDevice,
        repository.scannedDevices,
        repository.isScanning,
    ) { connectionStatus, connectedDevice, selectedDevice, scannedDevices, isScanning ->
        RepositorySlice(
            connectionStatus = connectionStatus,
            connectedDevice = connectedDevice,
            selectedDevice = selectedDevice,
            scannedDevices = scannedDevices,
            isScanning = isScanning,
        )
    }

    val uiState: StateFlow<AppUiState> = combine(
        settingsState,
        repositorySlice,
        repository.errorMessage,
        repository.lastSyncTimeText,
    ) { settings, slice, errorMessage, lastSyncTime ->
        settings.copy(
            connectionStatus = slice.connectionStatus,
            connectedDevice = slice.connectedDevice,
            selectedDevice = slice.selectedDevice,
            scannedDevices = slice.scannedDevices,
            isScanning = slice.isScanning,
            errorMessage = errorMessage,
            lastSyncTimeText = lastSyncTime,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(),
    )

    fun onConnectClick() {
        viewModelScope.launch {
            repository.connectSelected()
        }
    }

    fun onConnectToDeviceClick(device: DiscoveredDevice) {
        viewModelScope.launch {
            repository.connect(device)
        }
    }

    fun onDisconnectClick() {
        viewModelScope.launch {
            repository.disconnect()
        }
    }

    fun onStartScanClick() {
        viewModelScope.launch {
            repository.startScan()
        }
    }

    fun onStopScanClick() {
        viewModelScope.launch {
            repository.stopScan()
        }
    }

    fun clearError() {
        repository.clearError()
    }

    fun onThemeModeChanged(mode: AppThemeMode) {
        settingsState.update { it.copy(themeMode = mode) }
    }

    fun onAutoReconnectChanged(enabled: Boolean) {
        settingsState.update { it.copy(autoReconnect = enabled) }
    }

    fun onDebugLoggingChanged(enabled: Boolean) {
        settingsState.update { it.copy(debugLogging = enabled) }
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}

