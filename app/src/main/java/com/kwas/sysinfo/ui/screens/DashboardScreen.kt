package com.kwas.sysinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kwas.sysinfo.ui.components.ClassicCategoryCard
import com.kwas.sysinfo.ui.components.ClassicHeader

@Composable
fun DashboardScreen(onCategoryClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        ClassicHeader(
            title = "System Information",
            subtitle = "Precise hardware diagnostics and hidden system parameters."
        )

        Spacer(modifier = Modifier.height(16.dp))

        ClassicCategoryCard(
            title = "Device Overview",
            icon = { Icon(Icons.Outlined.Devices, contentDescription = null) },
            onClick = { onCategoryClick("general") }
        )
        ClassicCategoryCard(
            title = "Central Processor",
            icon = { Icon(Icons.Outlined.Memory, contentDescription = null) },
            onClick = { onCategoryClick("cpu") }
        )
        ClassicCategoryCard(
            title = "Memory & RAM",
            icon = { Icon(Icons.Outlined.DynamicFeed, contentDescription = null) },
            onClick = { onCategoryClick("memory") }
        )
        ClassicCategoryCard(
            title = "Power & Battery",
            icon = { Icon(Icons.Outlined.BatteryStd, contentDescription = null) },
            onClick = { onCategoryClick("battery") }
        )
        ClassicCategoryCard(
            title = "Storage Volumes",
            icon = { Icon(Icons.Outlined.Storage, contentDescription = null) },
            onClick = { onCategoryClick("storage") }
        )
        ClassicCategoryCard(
            title = "Partition Table",
            icon = { Icon(Icons.Outlined.SettingsInputComponent, contentDescription = null) },
            onClick = { onCategoryClick("partitions") }
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    com.kwas.sysinfo.ui.theme.SysInfoTheme {
        DashboardScreen(onCategoryClick = {})
    }
}
