package com.vehicledashboard.feature.vehicles.impl

import com.vehicledashboard.core.common.result.DataError
import com.vehicledashboard.core.common.result.Result
import com.vehicledashboard.core.domain.GetSortedVehiclesUseCase
import com.vehicledashboard.core.model.ConnectivityStatus
import com.vehicledashboard.core.model.Vehicle
import com.vehicledashboard.core.testing.repository.TestVehicleRepository
import com.vehicledashboard.core.testing.util.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class VehiclesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val vehicle = Vehicle("1", "City Rider", "CR", 80, 144, ConnectivityStatus.Online)
    private val repository = TestVehicleRepository()

    @Test
    fun firstLoad_showsLoadingThenVehicles() = runTest {
        repository.vehiclesResult = Result.Success(listOf(vehicle))
        repository.responseDelayMillis = 100
        val viewModel = viewModel()

        assertEquals(VehiclesUiState.Loading, viewModel.uiState.value)
        testScheduler.advanceUntilIdle()
        assertEquals(VehiclesUiState.Success(listOf(vehicle)), viewModel.uiState.value)
    }

    @Test
    fun firstLoadFails_showsError_andRetryLoadsVehicles() = runTest {
        repository.vehiclesResult = Result.Error(DataError.NoInternet)
        val viewModel = viewModel()

        assertEquals(VehiclesUiState.Error(DataError.NoInternet), viewModel.uiState.value)

        repository.vehiclesResult = Result.Success(listOf(vehicle))
        viewModel.onIntent(VehiclesIntent.Refresh)

        assertEquals(VehiclesUiState.Success(listOf(vehicle)), viewModel.uiState.value)
    }

    @Test
    fun refreshFails_keepsVehiclesAndReportsError() = runTest {
        repository.vehiclesResult = Result.Success(listOf(vehicle))
        val viewModel = viewModel()
        repository.vehiclesResult = Result.Error(DataError.Timeout)

        viewModel.onIntent(VehiclesIntent.Refresh)

        assertEquals(
            VehiclesUiState.Success(listOf(vehicle), isOutdated = true),
            viewModel.uiState.value,
        )
        assertEquals(
            VehiclesEffect.ShowRefreshError(DataError.Timeout),
            viewModel.effects.first(),
        )
    }

    @Test
    fun savedVehicles_areShownWhileFirstRefreshRuns() = runTest {
        repository.savedVehicles.value = listOf(vehicle)
        repository.responseDelayMillis = 100

        assertEquals(
            VehiclesUiState.Success(listOf(vehicle), isRefreshing = true),
            viewModel().uiState.value,
        )
    }

    @Test
    fun refreshFailsBeforeSavedVehiclesAreRead_neverShowsErrorScreen() = runTest {
        repository.savedVehicles.value = listOf(vehicle)
        repository.savedDataDelayMillis = 100
        repository.vehiclesResult = Result.Error(DataError.NoInternet)
        val viewModel = viewModel()

        assertEquals(VehiclesUiState.Loading, viewModel.uiState.value)
        testScheduler.advanceUntilIdle()
        assertEquals(
            VehiclesUiState.Success(listOf(vehicle), isOutdated = true),
            viewModel.uiState.value,
        )
        assertEquals(
            VehiclesEffect.ShowRefreshError(DataError.NoInternet),
            viewModel.effects.first(),
        )
    }

    @Test
    fun serverHasNoVehicles_showsEmptyList() = runTest {
        repository.vehiclesResult = Result.Success(emptyList())

        assertEquals(VehiclesUiState.Success(emptyList()), viewModel().uiState.value)
    }

    @Test
    fun refreshTwice_whileLoading_loadsOnce() = runTest {
        repository.vehiclesResult = Result.Success(listOf(vehicle))
        val viewModel = viewModel()
        repository.responseDelayMillis = 100

        viewModel.onIntent(VehiclesIntent.Refresh)
        viewModel.onIntent(VehiclesIntent.Refresh)

        assertEquals(
            VehiclesUiState.Success(listOf(vehicle), isRefreshing = true),
            viewModel.uiState.value,
        )
        testScheduler.advanceUntilIdle()
        assertEquals(VehiclesUiState.Success(listOf(vehicle)), viewModel.uiState.value)
        assertEquals(2, repository.refreshCount)
    }

    private fun viewModel() = VehiclesViewModel(GetSortedVehiclesUseCase(repository), repository)
}
