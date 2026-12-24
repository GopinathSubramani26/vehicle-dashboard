package com.vehicledashboard.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.vehicledashboard.core.navigation.Navigator
import com.vehicledashboard.feature.vehicledetails.api.navigation.VehicleDetailsNavKey
import com.vehicledashboard.feature.vehicles.api.navigation.VehiclesNavKey
import com.vehicledashboard.feature.vehicles.impl.navigation.vehiclesEntry

@Composable
fun VehicleDashboardApp() {
    val backStack = rememberNavBackStack(VehiclesNavKey)
    val navigator = remember(backStack) { Navigator(backStack) }

    Surface(Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = navigator::goBack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                vehiclesEntry(navigator)
                entry<VehicleDetailsNavKey> { key ->
                    PlaceholderScreen(text = "Close ${key.vehicleId}", onClick = navigator::goBack)
                }
            },
        )
    }
}

// Stands in for the details screen until its feature module provides it.
@Composable
private fun PlaceholderScreen(text: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Button(onClick = onClick) {
            Text(text)
        }
    }
}
