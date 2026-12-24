package com.vehicledashboard.core.network.retrofit

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.io.InterruptedIOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs [block] and turns its exceptions into a [DataError]. Cancellation is never swallowed.
 */
internal suspend fun <T> apiCall(block: suspend () -> T): Result<T> = try {
    Result.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.Error(e.toDataError())
}

private fun Exception.toDataError(): DataError = when (this) {
    is HttpException -> when (code()) {
        404 -> DataError.NotFound
        408, 504 -> DataError.Timeout
        in 500..599 -> DataError.Server
        else -> DataError.Unknown
    }
    is SerializationException -> DataError.InvalidData
    // OkHttp reports every kind of timeout as an InterruptedIOException.
    is InterruptedIOException -> DataError.Timeout
    is IOException -> DataError.NoInternet
    else -> DataError.Unknown
}
