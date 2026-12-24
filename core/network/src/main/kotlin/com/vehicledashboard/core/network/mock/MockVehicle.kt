package com.vehicledashboard.core.network.mock

internal data class MockVehicle(
    val id: String,
    val name: String,
    val model: String,
    val status: String?,
    val batteryPercent: Int?,
    val odometerKm: Double?,
    val minutesSinceUpdate: Long?,
)

internal val mockVehicles = listOf(
    MockVehicle("v-101", "City Rider", "CR 2026", "online", 82, 4210.5, 0),
    MockVehicle("v-102", "Metro Glide", "MG Pro", "online", 47, 12890.2, 0),
    MockVehicle("v-103", "Trail Runner", "TR X", "offline", 15, 8034.9, 185),
    MockVehicle("v-104", "Urban Spark", "US Lite", "online", 100, 96.0, 0),
    // A new vehicle that has not sent any readings yet.
    MockVehicle("v-105", "Night Hawk", "NH 1", null, null, null, null),
)
