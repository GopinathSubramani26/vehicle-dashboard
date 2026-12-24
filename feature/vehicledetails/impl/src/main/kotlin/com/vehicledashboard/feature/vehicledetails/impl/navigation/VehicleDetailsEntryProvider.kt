package com.vehicledashboard.feature.vehicledetails.impl.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.vehicledashboard.core.navigation.Navigator
import com.vehicledashboard.feature.vehicledetails.api.navigation.VehicleDetailsNavKey
import com.vehicledashboard.feature.vehicledetails.impl.VehicleDetailsScreen
import com.vehicledashboard.feature.vehicledetails.impl.VehicleDetailsViewModel

fun EntryProviderScope<NavKey>.vehicleDetailsEntry(navigator: Navigator) {
    entry<VehicleDetailsNavKey> { key ->
        VehicleDetailsScreen(
            viewModel = hiltViewModel<VehicleDetailsViewModel, VehicleDetailsViewModel.Factory>(
                key = key.vehicleId,
            ) { factory ->
                factory.create(key.vehicleId)
            },
            onBack = navigator::goBack,
        )
    }
}
