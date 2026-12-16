
package com.example.skytrack.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.skytrack.data.repository.FavoriteFlightRepository
import com.example.skytrack.data.repository.FlightRepository

class FlightViewModelFactory(
    private val repository: FlightRepository,
    private val favoriteRepository: FavoriteFlightRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(FlightViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FlightViewModel(
                repository,
                favoriteRepository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
