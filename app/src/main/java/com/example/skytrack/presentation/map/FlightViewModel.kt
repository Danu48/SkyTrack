
package com.example.skytrack.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skytrack.data.repository.FlightRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FlightViewModel(
    private val repository: FlightRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlightUiState())

    val uiState: StateFlow<FlightUiState> =
        _uiState.asStateFlow()

    private var loadingJob: Job? = null

    init {
        loadFlights()
    }

    fun loadFlights() {

        // Prevent overlapping refresh operations.
        if (loadingJob?.isActive == true) return

        loadingJob = viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                isRefreshing = false,
                error = null
            )

            try {

                val results = coroutineScope {

                    val flightsRequest = async {
                        repository.getFlights()
                    }

                    val aircraftRequest = async {
                        repository.getAircraftPositions()
                    }

                    Pair(
                        flightsRequest.await(),
                        aircraftRequest.await()
                    )
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    flights = results.first,
                    aircraftPositions = results.second,
                    error = null
                )

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = exception.message
                        ?: "Unable to load aircraft information"
                )
            }
        }
    }
}
