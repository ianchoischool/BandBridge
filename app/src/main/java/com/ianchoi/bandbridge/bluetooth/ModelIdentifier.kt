package com.ianchoi.bandbridge.bluetooth

object ModelIdentifier {
    fun identify(name: String?): String? {
        val normalized = name?.lowercase()?.trim().orEmpty()
        return when {
            normalized.contains("mi band 11") || normalized.contains("smart band 11") -> "Mi Band 11"
            normalized.contains("mi band 10") || normalized.contains("smart band 10") -> "Mi Band 10"
            normalized.contains("mi band") || normalized.contains("smart band") -> "Xiaomi Mi Band (unverified model)"
            else -> null
        }
    }
}

