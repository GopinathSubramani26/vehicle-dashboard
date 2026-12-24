package com.vehicledashboard.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vehicledashboard.core.model.ConnectivityStatus

@Composable
fun batteryText(percent: Int?): String =
    percent?.let { stringResource(R.string.core_ui_percent, it) } ?: noDataText()

@Composable
fun kilometersText(kilometers: Int?): String =
    kilometers?.let { stringResource(R.string.core_ui_kilometers, it) } ?: noDataText()

@Composable
fun noDataText(): String = stringResource(R.string.core_ui_no_data)

@Composable
fun Reading(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun ConnectivityLabel(status: ConnectivityStatus, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (containerColor, contentColor) = when (status) {
        ConnectivityStatus.Online -> colors.primaryContainer to colors.onPrimaryContainer
        ConnectivityStatus.Offline -> colors.errorContainer to colors.onErrorContainer
        ConnectivityStatus.Unknown -> colors.secondaryContainer to colors.onSecondaryContainer
    }
    val textRes = when (status) {
        ConnectivityStatus.Online -> R.string.core_ui_status_online
        ConnectivityStatus.Offline -> R.string.core_ui_status_offline
        ConnectivityStatus.Unknown -> R.string.core_ui_status_unknown
    }
    Row(
        modifier = modifier
            .background(containerColor, CircleShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(6.dp)
                .background(contentColor, CircleShape),
        )
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}
