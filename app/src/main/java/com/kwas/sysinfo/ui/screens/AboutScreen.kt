package com.kwas.sysinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kwas.sysinfo.R
import com.kwas.sysinfo.ui.components.ClassicCard
import com.kwas.sysinfo.ui.components.ClassicHeader

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.kwas.sysinfo.ui.SysInfoViewModel
import com.kwas.sysinfo.ui.UpdateState

@Composable
fun AboutScreen(viewModel: SysInfoViewModel) {
    val uriHandler = LocalUriHandler.current
    val updateState by viewModel.updateState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        ClassicHeader(
            title = "About SysLens",
            subtitle = "Professional Diagnostics by KWAS Technologies"
        )

        Spacer(modifier = Modifier.height(16.dp))

        ClassicCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Developer",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.company_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = "Version",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.app_version),
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                    
                    when (val state = updateState) {
                        is UpdateState.Idle -> {
                            TextButton(onClick = { viewModel.checkForUpdates() }) {
                                Text("Check Updates")
                            }
                        }
                        is UpdateState.Checking -> {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        }
                        is UpdateState.Available -> {
                            Button(
                                onClick = { uriHandler.openUri(state.url) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = MaterialTheme.shapes.extraSmall
                            ) {
                                Text("Update to ${state.version}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        is UpdateState.Latest -> {
                            Text("Up to date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        is UpdateState.Error -> {
                            TextButton(onClick = { viewModel.checkForUpdates() }) {
                                Text("Retry Check", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ClassicCard {
            Text(
                text = "Contact & Support",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { uriHandler.openUri("https://www.kwas.tech") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            ) {
                Text("Visit Website")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { uriHandler.openUri("mailto:info@kwas.tech") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            ) {
                Text("Email Support")
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "© 2026 KWAS Technologies. All rights reserved.",
            modifier = Modifier.padding(horizontal = 24.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
