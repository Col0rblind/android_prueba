package com.example.prueba.feature.settings

import com.example.prueba.core.model.CityLocation

/**
 * Estado inmutable de la pantalla de configuración del usuario y acceso a datos.
 */
data class SettingsUiState(
    val userName: String = "",
    val use24HourFormat: Boolean = false,
    val useFahrenheit: Boolean = false,
    val usingDeviceLocation: Boolean = true,
    val activeCity: CityLocation? = null,
    val forecastEndpoint: String = "https://api.open-meteo.com/v1/forecast",
    val geocodingEndpoint: String = "https://geocoding-api.open-meteo.com/v1/search"
)
