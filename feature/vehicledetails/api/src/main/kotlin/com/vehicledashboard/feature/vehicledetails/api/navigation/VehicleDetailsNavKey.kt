package com.vehicledashboard.feature.vehicledetails.api.navigation

import androidx.navigation3.runtime.NavKey
import com.vehicledashboard.core.navigation.Navigator
import kotlinx.serialization.Serializable

@Serializable
data class VehicleDetailsNavKey(val vehicleId: String) : NavKey

fun Navigator.navigateToVehicleDetails(vehicleId: String) {
    navigate(VehicleDetailsNavKey(vehicleId))
}
