
package com.example.skytrack.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skytrack.data.local.entity.FavoriteFlightEntity
import com.example.skytrack.data.repository.FavoriteFlightRepository
import com.example.skytrack.data.repository.FlightRepository
import com.example.skytrack.domain.model.Flight
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

class FlightViewModel(
    private val repository: FlightRepository,
    private val favoriteRepository: FavoriteFlightRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlightUiState())
    val uiState: StateFlow<FlightUiState> = _uiState.asStateFlow()

    // Selected flight
    private val _selectedFlight = MutableStateFlow<Flight?>(null)
    val selectedFlight: StateFlow<Flight?> =
        _selectedFlight.asStateFlow()

    // AirLabs loading state
    private val _isLoadingDetails = MutableStateFlow(false)
    val isLoadingDetails: StateFlow<Boolean> =
        _isLoadingDetails.asStateFlow()

    // Favorite flights from Room
    private val _favoriteFlights =
        MutableStateFlow<List<FavoriteFlightEntity>>(emptyList())

    val favoriteFlights: StateFlow<List<FavoriteFlightEntity>> =
        _favoriteFlights.asStateFlow()

    // Favorite operation error
    private val _favoriteError = MutableStateFlow<String?>(null)
    val favoriteError: StateFlow<String?> =
        _favoriteError.asStateFlow()

    private var loadingJob: Job? = null
    private var selectionJob: Job? = null

    private var favoritesJob: Job? = null

    private var currentUserId: Int? = null

    init {
        loadFlights()
    }

    // ------------------------------------------------
    // FLIGHTS
    // ------------------------------------------------

    fun loadFlights() {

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



    fun selectFlight(flightId: String) {

        selectionJob?.cancel()

        selectionJob = viewModelScope.launch {

            val existingFlight = _uiState.value.flights.find {
                it.id.equals(flightId, ignoreCase = true)
            } ?: return@launch

            _selectedFlight.value = existingFlight
            _isLoadingDetails.value = true

            try {

                val enrichedFlight = repository.getFlightById(flightId)

                if (enrichedFlight != null) {

                    // Update the selected flight.
                    _selectedFlight.value = enrichedFlight

                    // Also update the flight inside the main list.
                    _uiState.value = _uiState.value.copy(
                        flights = _uiState.value.flights.map { flight ->
                            if (flight.id == flightId) {
                                enrichedFlight
                            } else {
                                flight
                            }
                        }
                    )
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {

                // Keep the original OpenSky information.
            } finally {
                _isLoadingDetails.value = false
            }
        }
    }



    fun clearSelectedFlight() {
        selectionJob?.cancel()
        _selectedFlight.value = null
        _isLoadingDetails.value = false
    }

    // ------------------------------------------------
    // FAVORITES
    // ------------------------------------------------

    fun setCurrentUser(userId: Int?) {

        if (currentUserId == userId) return

        currentUserId = userId

        favoritesJob?.cancel()

        _favoriteFlights.value = emptyList()

        _favoriteError.value = null

        if (userId == null) return

        favoritesJob = viewModelScope.launch {

            favoriteRepository
                .getAllFavorites(userId)
                .collectLatest { favorites ->

                    // Prevent an old user's results from being displayed.
                    if (currentUserId == userId) {
                        _favoriteFlights.value = favorites
                    }
                }
        }
    }

    fun isFavorite(flightId: String): Boolean {

        return _favoriteFlights.value.any {
            it.id == flightId
        }
    }

    fun toggleFavorite(flight: Flight) {

        val userId = currentUserId

        if (userId == null) {
            _favoriteError.value = "Please log in to save favorite flights."
            return
        }

        viewModelScope.launch {

            try {

                _favoriteError.value = null

                if (favoriteRepository.isFavorite(userId, flight.id)) {

                    favoriteRepository.removeFavorite(userId, flight.id)

                } else {

                    val favorite = FavoriteFlightEntity(
                        userId = userId,
                        id = flight.id,
                        flightNumber = flight.flightNumber,
                        airline = flight.airline,
                        aircraft = flight.aircraft,
                        departure = flight.departure,
                        arrival = flight.arrival,
                        departureCountry = flight.departureCountry,
                        arrivalCountry = flight.arrivalCountry,
                        altitude = flight.altitude,
                        speed = flight.speed,
                        latitude = flight.latitude,
                        longitude = flight.longitude,
                        departureTerminal = flight.departureTerminal,
                        departureGate = flight.departureGate,
                        arrivalTerminal = flight.arrivalTerminal,
                        arrivalGate = flight.arrivalGate,
                        aircraftRegistration = flight.aircraftRegistration,
                        flightStatus = flight.flightStatus,
                        departureTime = flight.departureTime,
                        arrivalTime = flight.arrivalTime
                    )

                    favoriteRepository.addFavorite(favorite)
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {

                _favoriteError.value =
                    exception.message ?: "Unable to update favorites"
            }
        }
    }


    fun removeFavorite(flightId: String) {

        val userId = currentUserId ?: return

        viewModelScope.launch {

            try {
                _favoriteError.value = null

                favoriteRepository.removeFavorite(
                    userId,
                    flightId
                )

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {

                _favoriteError.value =
                    exception.message ?: "Unable to remove favorite"
            }
        }
    }
}

