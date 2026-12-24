package com.vehicledashboard.feature.vehicles.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.vehicledashboard.core.navigation.Navigator
import com.vehicledashboard.feature.vehicledetails.api.navigation.navigateToVehicleDetails
import com.vehicledashboard.feature.vehicles.api.navigation.VehiclesNavKey
import com.vehicledashboard.feature.vehicles.impl.VehiclesScreen

fun EntryProviderScope<NavKey>.vehiclesEntry(navigator: Navigator) {
    entry<VehiclesNavKey> {
        VehiclesScreen(onOpenVehicle = navigator::navigateToVehicleDetails)
    }
}
