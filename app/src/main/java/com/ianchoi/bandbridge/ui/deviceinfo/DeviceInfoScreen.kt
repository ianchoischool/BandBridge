package com.ianchoi.bandbridge.ui.deviceinfo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ianchoi.bandbridge.ui.app.AppViewModel
import com.ianchoi.bandbridge.ui.components.SectionCard

@Composable
fun DeviceInfoScreen(appViewModel: AppViewModel) {
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionCard(title = "Device Information") {
                Text(
                    text = "Name: ${uiState.connectedDevice?.name ?: "Not connected"}",
                    style = MaterialTheme.typography.bodyLarge,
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
                    text = "Battery: ${uiState.connectedDevice?.batteryLevelPercent?.let { "$it%" } ?: "Not available yet"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Firmware/hardware fields are added in Stage 3 after characteristic mapping.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

