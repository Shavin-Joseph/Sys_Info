package com.kwas.sysinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kwas.sysinfo.model.InfoItem
import com.kwas.sysinfo.ui.components.ClassicCard
import com.kwas.sysinfo.ui.components.ClassicHeader
import com.kwas.sysinfo.ui.components.UltraInfoRow

@Composable
fun InfoScreen(
    title: String,
    subtitle: String,
    items: List<InfoItem>,
    tips: List<String> = emptyList()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ClassicHeader(
            title = title,
            subtitle = subtitle
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                ClassicCard {
                    items.forEachIndexed { index, item ->
                        UltraInfoRow(item = item)
                        if (index < items.size - 1) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            
            item {
                com.kwas.sysinfo.ui.components.ExpertInsightCard(tips = tips)
            }
        }
    }
}
