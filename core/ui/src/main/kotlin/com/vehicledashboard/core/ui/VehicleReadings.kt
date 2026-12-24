package com.vehicledashboard.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
    val color = when (status) {
        ConnectivityStatus.Online -> MaterialTheme.colorScheme.tertiary
        ConnectivityStatus.Offline -> MaterialTheme.colorScheme.error
        ConnectivityStatus.Unknown -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val textRes = when (status) {
        ConnectivityStatus.Online -> R.string.core_ui_status_online
        ConnectivityStatus.Offline -> R.string.core_ui_status_offline
        ConnectivityStatus.Unknown -> R.string.core_ui_status_unknown
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .background(color, CircleShape),
        )
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.labelLarge,
            color = color,
        )
    }
}
