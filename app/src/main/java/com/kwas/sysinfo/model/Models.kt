package com.kwas.sysinfo.model

data class InfoItem(
    val label: String,
    val value: String,
    val icon: Int? = null
)

data class InfoCategory(
    val title: String,
    val items: List<InfoItem>
)

data class BatteryInfo(
    val level: Int,
    val status: String,
    val health: String,
    val technology: String,
    val temperature: String,
    val voltage: String,
    val capacity: String
)

data class CpuInfo(
    val processor: String,
    val cores: Int,
    val architecture: String,
    val hardware: String,
    val features: String
)

data class StorageInfo(
    val total: String,
    val available: String,
    val used: String,
    val percentUsed: Float
)
