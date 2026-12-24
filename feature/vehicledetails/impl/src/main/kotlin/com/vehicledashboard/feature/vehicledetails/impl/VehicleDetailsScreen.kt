package com.vehicledashboard.feature.vehicledetails.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vehicledashboard.core.designsystem.theme.VehicleDashboardTheme
import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import com.vehicledashboard.core.ui.ConnectivityLabel
import com.vehicledashboard.core.ui.LoadingState
import com.vehicledashboard.core.ui.MessageState
import com.vehicledashboard.core.ui.ObserveEffects
import com.vehicledashboard.core.ui.Reading
import com.vehicledashboard.core.ui.SavedDataNote
import com.vehicledashboard.core.ui.batteryText
import com.vehicledashboard.core.ui.kilometersText
import com.vehicledashboard.core.ui.messageRes
import com.vehicledashboard.core.ui.noDataText
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import com.vehicledashboard.core.designsystem.R as DesignR

@Composable
internal fun VehicleDetailsScreen(
    viewModel: VehicleDetailsViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is VehicleDetailsEffect.ShowRefreshError -> launch {
                snackbarHostState.showSnackbar(resources.getString(effect.error.messageRes))
            }
        }
    }

    VehicleDetailsScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleDetailsScreen(
    uiState: VehicleDetailsUiState,
    onIntent: (VehicleDetailsIntent) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val onRefresh = { onIntent(VehicleDetailsIntent.Refresh) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.feature_vehicledetails_impl_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(DesignR.drawable.core_designsystem_ic_arrow_back),
                            contentDescription =
                                stringResource(R.string.feature_vehicledetails_impl_back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = uiState is VehicleDetailsUiState.Success && !uiState.isRefreshing,
                    ) {
                        Icon(
                            painter = painterResource(DesignR.drawable.core_designsystem_ic_refresh),
                            contentDescription =
                                stringResource(R.string.feature_vehicledetails_impl_refresh),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (uiState) {
            VehicleDetailsUiState.Loading -> LoadingState(modifier)
            is VehicleDetailsUiState.Error -> MessageState(
                message = stringResource(uiState.error.messageRes),
                onRetry = onRefresh,
                modifier = modifier,
            )
            is VehicleDetailsUiState.Success -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = modifier,
            ) {
                DetailsContent(details = uiState.details, isOutdated = uiState.isOutdated)
            }
        }
    }
}

@Composable
private fun DetailsContent(details: VehicleDetails, isOutdated: Boolean) {
    val vehicle = details.vehicle
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(text = vehicle.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = vehicle.model,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ConnectivityLabel(vehicle.connectivity)
        }
        if (isOutdated) SavedDataNote()
        if (vehicle.connectivity == ConnectivityStatus.Offline) {
            Text(
                text = stringResource(R.string.feature_vehicledetails_impl_offline),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Card(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Reading(
                        label = stringResource(R.string.feature_vehicledetails_impl_battery),
                        value = batteryText(vehicle.batteryPercent),
                        modifier = Modifier.weight(1f),
                    )
                    Reading(
                        label = stringResource(R.string.feature_vehicledetails_impl_range),
                        value = kilometersText(vehicle.rangeKm),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Reading(
                        label = stringResource(R.string.feature_vehicledetails_impl_speed),
                        value = speedText(details.speedKmh),
                        modifier = Modifier.weight(1f),
                    )
                    Reading(
                        label = stringResource(R.string.feature_vehicledetails_impl_odometer),
                        value = odometerText(details.odometerKm),
                        modifier = Modifier.weight(1f),
                    )
                }
                Reading(
                    label = stringResource(R.string.feature_vehicledetails_impl_last_updated),
                    value = lastUpdatedText(details.lastUpdated),
                )
            }
        }
    }
}

@Composable
private fun speedText(speedKmh: Int?): String = speedKmh
    ?.let { stringResource(R.string.feature_vehicledetails_impl_speed_value, it) }
    ?: noDataText()

@Composable
private fun odometerText(odometerKm: Double?): String = odometerKm
    ?.let { stringResource(R.string.feature_vehicledetails_impl_odometer_value, it) }
    ?: noDataText()

@Composable
private fun lastUpdatedText(lastUpdated: Instant?): String = lastUpdated
    ?.let {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
            .withZone(ZoneId.systemDefault())
            .format(it)
    }
    ?: noDataText()

@Preview
@Composable
private fun VehicleDetailsScreenPreview() {
    VehicleDashboardTheme {
        VehicleDetailsScreen(
            uiState = VehicleDetailsUiState.Success(
                VehicleDetails(
                    vehicle = Vehicle(
                        id = "1",
                        name = "Trail Runner",
                        model = "TR X",
                        batteryPercent = 15,
                        rangeKm = 27,
                        connectivity = ConnectivityStatus.Offline,
                    ),
                    speedKmh = 0,
                    odometerKm = 8034.9,
                    lastUpdated = Instant.parse("2026-01-01T10:00:00Z"),
                ),
            ),
            onIntent = {},
            onBack = {},
            snackbarHostState = SnackbarHostState(),
        )
    }
}
