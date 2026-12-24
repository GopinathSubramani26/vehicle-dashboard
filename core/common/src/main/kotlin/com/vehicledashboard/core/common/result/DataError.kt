package com.vehicledashboard.core.common.result

/**
 * Reasons why loading data can fail.
 */
enum class DataError {
    NoInternet,
    Timeout,
    Server,
    NotFound,
    InvalidData,
    Unknown,
}
