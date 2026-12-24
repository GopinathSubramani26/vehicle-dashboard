package com.vehicledashboard.feature.vehicles.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vehicledashboard.core.designsystem.theme.VehicleDashboardTheme
import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.ui.BatteryBar
import com.vehicledashboard.core.ui.ConnectivityLabel
import com.vehicledashboard.core.ui.LoadingState
import com.vehicledashboard.core.ui.MessageState
import com.vehicledashboard.core.ui.ObserveEffects
import com.vehicledashboard.core.ui.SavedDataNote
import com.vehicledashboard.core.ui.batteryText
import com.vehicledashboard.core.ui.kilometersText
import com.vehicledashboard.core.ui.messageRes
import kotlinx.coroutines.launch
import com.vehicledashboard.core.designsystem.R as DesignR

@Composable
internal fun VehiclesScreen(
    onOpenVehicle: (String) -> Unit,
    viewModel: VehiclesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is VehiclesEffect.NavigateToDetails -> onOpenVehicle(effect.vehicleId)
            is VehiclesEffect.ShowRefreshError -> launch {
                snackbarHostState.showSnackbar(resources.getString(effect.error.messageRes))
            }
        }
    }

    VehiclesScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehiclesScreen(
    uiState: VehiclesUiState,
    onIntent: (VehiclesIntent) -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val onRefresh = { onIntent(VehiclesIntent.Refresh) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.feature_vehicles_impl_title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (uiState) {
            VehiclesUiState.Loading -> LoadingState(modifier)
            is VehiclesUiState.Error -> MessageState(
                message = stringResource(uiState.error.messageRes),
                onRetry = onRefresh,
                modifier = modifier,
            )
            is VehiclesUiState.Success -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = modifier,
            ) {
                if (uiState.vehicles.isEmpty()) {
                    MessageState(
                        message = stringResource(R.string.feature_vehicles_impl_empty),
                        onRetry = onRefresh,
                        iconRes = DesignR.drawable.core_designsystem_ic_scooter,
                    )
                } else {
                    VehicleList(
                        vehicles = uiState.vehicles,
                        isOutdated = uiState.isOutdated,
                        onVehicleClick = { onIntent(VehiclesIntent.OpenVehicle(it)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleList(
    vehicles: List<Vehicle>,
    isOutdated: Boolean,
    onVehicleClick: (String) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            OnlineSummary(vehicles)
        }
        if (isOutdated) {
            item(span = { GridItemSpan(maxLineSpan) }) { SavedDataNote() }
        }
        items(vehicles, key = { it.id }) { vehicle ->
            VehicleCard(vehicle = vehicle, onClick = { onVehicleClick(vehicle.id) })
        }
    }
}

@Composable
private fun OnlineSummary(vehicles: List<Vehicle>) {
    Text(
        text = stringResource(
            R.string.feature_vehicles_impl_online_summary,
            vehicles.count { it.connectivity == ConnectivityStatus.Online },
            vehicles.size,
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun VehicleCard(vehicle: Vehicle, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(DesignR.drawable.core_designsystem_ic_scooter),
                    contentDescription = null,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.shapes.medium,
                        )
                        .padding(10.dp)
                        .size(28.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Column(Modifier.weight(1f)) {
                    Text(text = vehicle.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = vehicle.model,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ConnectivityLabel(vehicle.connectivity)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Reading(
                    label = stringResource(R.string.feature_vehicles_impl_battery),
                    value = batteryText(vehicle.batteryPercent),
                    modifier = Modifier.weight(1f),
                )
                Reading(
                    label = stringResource(R.string.feature_vehicles_impl_range),
                    value = kilometersText(vehicle.rangeKm),
                    horizontalAlignment = Alignment.End,
                )
            }
            BatteryBar(vehicle.batteryPercent)
        }
    }
}

@Composable
private fun Reading(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
) {
    Column(modifier, horizontalAlignment = horizontalAlignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleLarge)
    }
}

@Preview
@Composable
private fun VehiclesScreenPreview() {
    VehicleDashboardTheme {
        VehiclesScreen(
            uiState = VehiclesUiState.Success(
                vehicles = listOf(
                    Vehicle("1", "City Rider", "Simple One", 82, 217, ConnectivityStatus.Online),
                    Vehicle("2", "Trail Runner", "Simple One", 15, 39, ConnectivityStatus.Offline),
                    Vehicle("3", "Night Hawk", "Simple Wave", null, null, ConnectivityStatus.Unknown),
                ),
            ),
            onIntent = {},
            snackbarHostState = SnackbarHostState(),
        )
    }
}
