package com.vehicledashboard.core.ui

import androidx.annotation.StringRes
import com.vehicledashboard.core.common.result.DataError

@get:StringRes
val DataError.messageRes: Int
    get() = when (this) {
        DataError.NoInternet -> R.string.core_ui_error_no_internet
        DataError.Timeout -> R.string.core_ui_error_timeout
        DataError.Server -> R.string.core_ui_error_server
        DataError.NotFound -> R.string.core_ui_error_not_found
        DataError.InvalidData -> R.string.core_ui_error_invalid_data
        DataError.Unknown -> R.string.core_ui_error_unknown
    }
