package com.vehicledashboard.core.common.result

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.fail

class ResultTest {

    @Test
    fun map_success_transformsData() {
        val result: Result<Int> = Result.Success(2)

        assertEquals(Result.Success("2 km"), result.map { "$it km" })
    }

    @Test
    fun map_error_keepsErrorWithoutTransforming() {
        val result: Result<Int> = Result.Error(DataError.Timeout)

        val mapped = result.map { fail("Must not transform an error") }

        assertEquals(Result.Error(DataError.Timeout), mapped)
    }
}
