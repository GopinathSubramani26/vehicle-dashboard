package com.vehicledashboard.feature.vehicledetails.impl

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.model.VehicleDetails
import com.vehicledashboard.core.testing.repository.TestVehicleRepository
import com.vehicledashboard.core.testing.util.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import kotlin.test.assertEquals

class VehicleDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val details = VehicleDetails(
        vehicle = Vehicle("1", "City Rider", "CR", 80, 144, ConnectivityStatus.Online),
        speedKmh = 30,
        odometerKm = 4210.5,
        lastUpdated = Instant.parse("2026-01-01T10:00:00Z"),
    )
    private val repository = TestVehicleRepository()

    @Test
    fun firstLoadFails_showsError_andRetryLoadsDetails() = runTest {
        repository.detailsResult = Result.Error(DataError.Server)
        val viewModel = VehicleDetailsViewModel(repository, "1")

        assertEquals(VehicleDetailsUiState.Error(DataError.Server), viewModel.uiState.value)

        repository.detailsResult = Result.Success(details)
        viewModel.onIntent(VehicleDetailsIntent.Refresh)

        assertEquals(VehicleDetailsUiState.Success(details), viewModel.uiState.value)
    }

    @Test
    fun refresh_replacesDetails_andIgnoresSecondTap() = runTest {
        repository.detailsResult = Result.Success(details)
        val viewModel = VehicleDetailsViewModel(repository, "1")
        val newDetails = details.copy(speedKmh = 45)
        repository.detailsResult = Result.Success(newDetails)
        repository.responseDelayMillis = 100

        viewModel.onIntent(VehicleDetailsIntent.Refresh)
        viewModel.onIntent(VehicleDetailsIntent.Refresh)

        assertEquals(
            VehicleDetailsUiState.Success(details, isRefreshing = true),
            viewModel.uiState.value,
        )
        testScheduler.advanceUntilIdle()
        assertEquals(VehicleDetailsUiState.Success(newDetails), viewModel.uiState.value)
        assertEquals(listOf("1", "1"), repository.requestedVehicleIds)
    }

    @Test
    fun savedDetails_areShownWhenServerCannotBeReached() = runTest {
        repository.savedDetails.value = details
        repository.detailsResult = Result.Error(DataError.NoInternet)

        assertEquals(
            VehicleDetailsUiState.Success(details, isOutdated = true),
            VehicleDetailsViewModel(repository, "1").uiState.value,
        )
    }

    @Test
    fun refreshFailsBeforeSavedDetailsAreRead_neverShowsErrorScreen() = runTest {
        repository.savedDetails.value = details
        repository.savedDataDelayMillis = 100
        repository.detailsResult = Result.Error(DataError.NoInternet)
        val viewModel = VehicleDetailsViewModel(repository, "1")

        assertEquals(VehicleDetailsUiState.Loading, viewModel.uiState.value)
        testScheduler.advanceUntilIdle()
        assertEquals(
            VehicleDetailsUiState.Success(details, isOutdated = true),
            viewModel.uiState.value,
        )
    }

    @Test
    fun refreshFails_keepsDetailsAndReportsError() = runTest {
        repository.detailsResult = Result.Success(details)
        val viewModel = VehicleDetailsViewModel(repository, "1")
        repository.detailsResult = Result.Error(DataError.NoInternet)

        viewModel.onIntent(VehicleDetailsIntent.Refresh)

        assertEquals(
            VehicleDetailsUiState.Success(details, isOutdated = true),
            viewModel.uiState.value,
        )
        assertEquals(
            VehicleDetailsEffect.ShowRefreshError(DataError.NoInternet),
            viewModel.effects.first(),
        )
    }
}
