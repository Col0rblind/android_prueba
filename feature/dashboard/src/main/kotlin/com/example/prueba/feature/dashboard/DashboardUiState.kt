package com.example.prueba.feature.dashboard

import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.GreetingContent
import com.example.prueba.core.model.TimeDisplayParts
import com.example.prueba.core.model.WeatherUiState

/**
 * Estado inmutable de la interfaz de usuario para el módulo del panel principal (Dashboard).
 */
data class DashboardUiState(
    val timeParts: TimeDisplayParts,
    val greeting: GreetingContent,
    val userName: String,
    val use24HourFormat: Boolean,
    val useFahrenheit: Boolean,
    val weatherState: WeatherUiState,
    val activeCity: CityLocation,
    val popularCities: List<CityLocation> = emptyList(),
    val usingDeviceLocation: Boolean,
    val hasLocationPermission: Boolean,
    val citySearchQuery: String = "",
    val citySearchResults: List<CityLocation> = emptyList(),
    val isSearchingCities: Boolean = false,
    val citySearchError: String? = null,
    val showWelcomeChip: Boolean = true
)
