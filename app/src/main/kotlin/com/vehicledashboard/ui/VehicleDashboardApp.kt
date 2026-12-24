package com.vehicledashboard.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.vehicledashboard.core.navigation.Navigator
import com.vehicledashboard.feature.vehicledetails.impl.navigation.vehicleDetailsEntry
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
                vehicleDetailsEntry(navigator)
            },
        )
    }
}
