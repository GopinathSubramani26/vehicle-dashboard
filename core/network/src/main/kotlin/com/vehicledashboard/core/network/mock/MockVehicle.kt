package com.vehicledashboard.core.network.mock

/**
 * [fullRangeKm] is the range at 100% battery. [lastSeen] is only set for offline vehicles, because
 * online ones report all the time.
 */
internal data class MockVehicle(
    val id: String,
    val name: String,
    val model: String,
    val fullRangeKm: Int,
    val status: String?,
    val batteryPercent: Int?,
    val odometerKm: Double?,
    val lastSeen: String? = null,
)

internal val mockVehicles = listOf(
    MockVehicle("v-101", "City Rider", "Simple One", 265, "online", 82, 4210.5),
    MockVehicle("v-102", "Metro Glide", "Simple OneS", 190, "online", 47, 12890.2),
    MockVehicle(
        id = "v-103",
        name = "Trail Runner",
        model = "Simple One",
        fullRangeKm = 265,
        status = "offline",
        batteryPercent = 15,
        odometerKm = 8034.9,
        lastSeen = "2026-12-24T09:20:00Z",
    ),
    MockVehicle("v-104", "Urban Spark", "Simple Ultra", 400, "online", 100, 96.0),
    // A new vehicle that has not sent any readings yet.
    MockVehicle("v-105", "Night Hawk", "Simple Wave", 0, null, null, null),
)
