package com.ianchoi.bandbridge.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ianchoi.bandbridge.domain.model.ConnectionStatus
import com.ianchoi.bandbridge.ui.app.AppViewModel
import com.ianchoi.bandbridge.ui.components.SectionCard

@Composable
fun HomeScreen(appViewModel: AppViewModel) {
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
    val selectedDevice = uiState.selectedDevice

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionCard(title = "Connection") {
                Text(
                    text = "Status: ${uiState.connectionStatus.name.lowercase().replaceFirstChar(Char::uppercase)}",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Device: ${uiState.connectedDevice?.name ?: "Not connected"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "MAC: ${uiState.connectedDevice?.macAddress ?: "Unknown"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Model: ${uiState.connectedDevice?.model ?: "Unknown"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Battery: ${uiState.connectedDevice?.batteryLevelPercent?.let { "$it%" } ?: "Unknown"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Last sync: ${uiState.lastSyncTimeText ?: "Not yet synced"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = appViewModel::onConnectClick,
                        enabled = uiState.connectionStatus == ConnectionStatus.DISCONNECTED &&
                            uiState.selectedDevice != null,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Connect selected device")
                    }
                    OutlinedButton(
                        onClick = appViewModel::onDisconnectClick,
                        enabled = uiState.connectionStatus != ConnectionStatus.DISCONNECTED,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Disconnect")
                    }
                }
                Text(
                    text = if (selectedDevice != null) {
                        "Selected: ${selectedDevice.name ?: "Unnamed"} (${selectedDevice.macAddress})"
                    } else {
                        "Select a device from Devices tab to connect."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SectionCard(title = "Quick Access") {
                Text(
                    text = "Use Device Info for firmware and hardware fields after BLE and authentication support are added.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

