package com.ianchoi.bandbridge.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ianchoi.bandbridge.ui.app.AppThemeMode
import com.ianchoi.bandbridge.ui.app.AppViewModel
import com.ianchoi.bandbridge.ui.components.SectionCard

@Composable
fun SettingsScreen(appViewModel: AppViewModel) {
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
    val themeOptions = listOf(
        AppThemeMode.SYSTEM to "Follow system",
        AppThemeMode.LIGHT to "Light",
        AppThemeMode.DARK to "Dark",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionCard(title = "Theme") {
                themeOptions.forEach { (mode, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = uiState.themeMode == mode,
                            onClick = { appViewModel.onThemeModeChanged(mode) },
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }

        item {
            SectionCard(title = "Preferences") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Automatic reconnection",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Switch(
                        checked = uiState.autoReconnect,
                        onCheckedChange = appViewModel::onAutoReconnectChanged,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Debug logging",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Switch(
                        checked = uiState.debugLogging,
                        onCheckedChange = appViewModel::onDebugLoggingChanged,
                    )
                }
            }
        }

        item {
            SectionCard(title = "About") {
                Text(
                    text = "BandBridge v0.1.0",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Stage 1 complete: theme, navigation, and architecture foundation.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

