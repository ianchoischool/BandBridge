package com.ianchoi.bandbridge.domain.model

data class ConnectedDevice(
    val name: String,
    val macAddress: String,
    val model: String? = null,
    val batteryLevelPercent: Int? = null,
)

