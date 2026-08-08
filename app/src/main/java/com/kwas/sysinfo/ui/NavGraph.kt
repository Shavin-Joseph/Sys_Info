package com.kwas.sysinfo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.kwas.sysinfo.ui.screens.DashboardScreen
import com.kwas.sysinfo.ui.screens.InfoScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: SysInfoViewModel
) {
    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            DashboardScreen(onCategoryClick = { category ->
                navController.navigate(category)
            })
        }
        composable("general") {
            val items by viewModel.generalInfo.collectAsState()
            InfoScreen(
                title = "Device Identity",
                subtitle = "Manufacturer details and OS build parameters.",
                items = items
            )
        }
        composable("cpu") {
            val items by viewModel.cpuInfo.collectAsState()
            InfoScreen(
                title = "Processor",
                subtitle = "CPU architecture and instruction set features.",
                items = items
            )
        }
        composable("memory") {
            val items by viewModel.memoryInfo.collectAsState()
            InfoScreen(
                title = "Memory",
                subtitle = "Real-time RAM state and paging statistics.",
                items = items
            )
        }
        composable("battery") {
            val items by viewModel.batteryInfo.collectAsState()
            InfoScreen(
                title = "Power",
                subtitle = "Energy capacity and current discharge parameters.",
                items = items
            )
        }
        composable("storage") {
            val items by viewModel.storageInfo.collectAsState()
            InfoScreen(
                title = "Storage",
                subtitle = "Disk volume capacity and filesystem types.",
                items = items
            )
        }
        composable("partitions") {
            val items by viewModel.partitionInfo.collectAsState()
            InfoScreen(
                title = "Partition Table",
                subtitle = "System mount points and low-level partitions.",
                items = items
            )
        }
    }
}
