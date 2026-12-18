package com.ianchoi.bandbridge.device

import com.ianchoi.bandbridge.domain.model.ConnectedDevice
import com.ianchoi.bandbridge.domain.result.OperationResult

interface DeviceInfoReader {
    suspend fun readDeviceInfo(): OperationResult<ConnectedDevice>
}

