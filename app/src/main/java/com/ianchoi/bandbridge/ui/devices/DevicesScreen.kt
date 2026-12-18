package com.ianchoi.bandbridge.ui.devices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ianchoi.bandbridge.bluetooth.BluetoothPermissionHelper
import com.ianchoi.bandbridge.domain.model.ConnectionStatus
import com.ianchoi.bandbridge.ui.app.AppViewModel
import com.ianchoi.bandbridge.ui.components.SectionCard

@Composable
fun DevicesScreen(appViewModel: AppViewModel) {
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val requiredPermissions = remember { BluetoothPermissionHelper.requiredPermissions() }
    var permissionsDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val allGranted = results.values.all { it }
        permissionsDenied = !allGranted
        if (allGranted) {
            appViewModel.onStartScanClick()
        }
    }

    LaunchedEffect(Unit) {
        if (BluetoothPermissionHelper.hasRequiredPermissions(context) && !uiState.isScanning) {
            appViewModel.onStartScanClick()
        }
    }

    fun requestPermissionsAndScan() {
        if (BluetoothPermissionHelper.hasRequiredPermissions(context)) {
            appViewModel.onStartScanClick()
        } else {
            permissionLauncher.launch(requiredPermissions)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val errorMessage = uiState.errorMessage

        item {
            SectionCard(title = "Nearby Devices") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (uiState.isScanning) {
                        FilledTonalButton(
                            onClick = appViewModel::onStopScanClick,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Stop scan")
                        }
                    } else {
                        Button(
                            onClick = { requestPermissionsAndScan() },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Start scan")
                        }
                    }

                    OutlinedButton(
                        onClick = appViewModel::onDisconnectClick,
                        enabled = uiState.connectionStatus != ConnectionStatus.DISCONNECTED,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Disconnect")
                    }
                }

                Text(
                    text = if (uiState.isScanning) {
                        "Scanning nearby BLE devices…"
                    } else {
                        "Scan stopped."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Status: ${uiState.connectionStatus.name.lowercase().replaceFirstChar(Char::uppercase)}",
                    style = MaterialTheme.typography.bodyMedium,
                )

                if (permissionsDenied) {
                    Text(
                        text = "Bluetooth permissions are required to discover and connect to Mi Band devices. Please grant permissions and retry.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    OutlinedButton(onClick = appViewModel::clearError) {
                        Text("Dismiss error")
                    }
                }
            }
        }

        if (uiState.scannedDevices.isEmpty()) {
            item {
                SectionCard(title = "Discovered Devices") {
                    Text(
                        text = "No devices discovered yet.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = "Start scanning and keep your Mi Band nearby.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        } else {
            items(
                items = uiState.scannedDevices,
                key = { it.macAddress },
            ) { device ->
                SectionCard(
                    title = device.name ?: "Unnamed BLE Device",
                ) {
                    Text(
                        text = "MAC: ${device.macAddress}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "RSSI: ${device.rssi} dBm",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "Model hint: ${device.modelHint ?: "Unknown"}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = {
                            if (BluetoothPermissionHelper.hasRequiredPermissions(context)) {
                                appViewModel.onConnectToDeviceClick(device)
                            } else {
                                permissionLauncher.launch(requiredPermissions)
                            }
                        },
                        enabled = uiState.connectionStatus != ConnectionStatus.CONNECTING,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Connect")
                    }
                }
            }
        }
    }
}

