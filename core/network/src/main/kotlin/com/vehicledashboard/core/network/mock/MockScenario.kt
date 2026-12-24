package com.vehicledashboard.core.network.mock

/**
 * What the mock API answers. Change the scenario in NetworkModule to try a failure in the app.
 */
internal enum class MockScenario {
    Normal,
    EmptyList,
    NoInternet,
    Timeout,
    ServerError,
    InvalidJson,
}
