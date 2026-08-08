package com.kwas.sysinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
            title = "KWAS SysLens",
            subtitle = "Precise hardware diagnostics and ultra-hidden system parameters."
        )

        Spacer(modifier = Modifier.height(16.dp))

        ClassicCategoryCard(
            title = "Device Identity",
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
            title = "Network Diagnostics",
            icon = { Icon(Icons.Outlined.Wifi, contentDescription = null) },
            onClick = { onCategoryClick("network") }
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
        ClassicCategoryCard(
            title = "Expert Tools",
            icon = { Icon(Icons.Outlined.Build, contentDescription = null) },
            onClick = { onCategoryClick("expert") }
        )

        Spacer(modifier = Modifier.height(32.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { onCategoryClick("about") },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "About Us",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Box(
                modifier = Modifier
                    .size(1.dp, 16.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            TextButton(
                onClick = { onCategoryClick("privacy") },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "Privacy Policy",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    com.kwas.sysinfo.ui.theme.SysInfoTheme {
        DashboardScreen(onCategoryClick = {})
    }
}
