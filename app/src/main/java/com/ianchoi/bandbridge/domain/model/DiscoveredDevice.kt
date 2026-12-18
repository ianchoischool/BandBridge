package com.ianchoi.bandbridge.domain.model

data class DiscoveredDevice(
    val name: String?,
    val macAddress: String,
    val rssi: Int,
    val modelHint: String? = null,
)

