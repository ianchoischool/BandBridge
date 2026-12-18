package com.ianchoi.bandbridge.bluetooth

import kotlinx.coroutines.flow.StateFlow

interface BleScanner {
    val isScanning: StateFlow<Boolean>
    suspend fun startScan()
    suspend fun stopScan()
}

