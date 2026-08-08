package com.kwas.sysinfo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.kwas.sysinfo.ui.screens.*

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
                subtitle = "Comprehensive manufacturer details and OS parameters.",
                items = items
            )
        }
        composable("cpu") {
            val items by viewModel.cpuInfo.collectAsState()
            InfoScreen(
                title = "Processor",
                subtitle = "CPU architecture, load averages, and instruction sets.",
                items = items
            )
        }
        composable("memory") {
            val items by viewModel.memoryInfo.collectAsState()
            InfoScreen(
                title = "Memory",
                subtitle = "Real-time RAM state, VM statistics, and paging.",
                items = items
            )
        }
        composable("network") {
            val items by viewModel.networkInfo.collectAsState()
            InfoScreen(
                title = "Network",
                subtitle = "Wi-Fi parameters, mobile data, and IP interfaces.",
                items = items
            )
        }
        composable("battery") {
            val items by viewModel.batteryInfo.collectAsState()
            InfoScreen(
                title = "Power",
                subtitle = "Energy capacity, discharge rates, and health status.",
                items = items
            )
        }
        composable("storage") {
            val items by viewModel.storageInfo.collectAsState()
            InfoScreen(
                title = "Storage",
                subtitle = "Disk volume capacity and filesystem transparency.",
                items = items
            )
        }
        composable("partitions") {
            val items by viewModel.partitionInfo.collectAsState()
            InfoScreen(
                title = "Partition Table",
                subtitle = "Low-level system mount points and block devices.",
                items = items
            )
        }
        composable("about") {
            AboutScreen()
        }
        composable("privacy") {
            PrivacyPolicyScreen()
        }
    }
}
