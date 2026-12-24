package com.vehicledashboard.feature.vehicles.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.vehicledashboard.core.designsystem.theme.VehicleDashboardTheme
import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.ui.ConnectivityLabel
import com.vehicledashboard.core.ui.LoadingState
import com.vehicledashboard.core.ui.MessageState
import com.vehicledashboard.core.ui.batteryText
import com.vehicledashboard.core.ui.kilometersText
import com.vehicledashboard.core.ui.messageRes
import kotlinx.coroutines.launch

@Composable
internal fun VehiclesScreen(
    onOpenVehicle: (String) -> Unit,
    viewModel: VehiclesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnOpenVehicle by rememberUpdatedState(onOpenVehicle)

    LaunchedEffect(viewModel, lifecycleOwner, resources) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effects.collect { effect ->
                when (effect) {
                    is VehiclesEffect.NavigateToDetails -> currentOnOpenVehicle(effect.vehicleId)
                    // Launched, so that a visible message does not hold up the next effect.
                    is VehiclesEffect.ShowRefreshError -> launch {
                        snackbarHostState.showSnackbar(resources.getString(effect.error.messageRes))
                    }
                }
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
            TopAppBar(title = { Text(stringResource(R.string.feature_vehicles_impl_title)) })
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
                    )
                } else {
                    VehicleList(
                        vehicles = uiState.vehicles,
                        onVehicleClick = { onIntent(VehiclesIntent.OpenVehicle(it)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleList(vehicles: List<Vehicle>, onVehicleClick: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(vehicles, key = { it.id }) { vehicle ->
            VehicleCard(vehicle = vehicle, onClick = { onVehicleClick(vehicle.id) })
        }
    }
}

@Composable
private fun VehicleCard(vehicle: Vehicle, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Reading(
                    label = stringResource(R.string.feature_vehicles_impl_battery),
                    value = batteryText(vehicle.batteryPercent),
                )
                Reading(
                    label = stringResource(R.string.feature_vehicles_impl_range),
                    value = kilometersText(vehicle.rangeKm),
                )
            }
        }
    }
}

@Composable
private fun Reading(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.titleMedium)
    }
}

@Preview
@Composable
private fun VehiclesScreenPreview() {
    VehicleDashboardTheme {
        VehiclesScreen(
            uiState = VehiclesUiState.Success(
                vehicles = listOf(
                    Vehicle("1", "City Rider", "CR 2026", 82, 147, ConnectivityStatus.Online),
                    Vehicle("2", "Night Hawk", "NH 1", null, null, ConnectivityStatus.Unknown),
                ),
            ),
            onIntent = {},
            snackbarHostState = SnackbarHostState(),
        )
    }
}
