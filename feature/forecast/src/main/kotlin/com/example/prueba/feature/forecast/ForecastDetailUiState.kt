package com.example.prueba.feature.forecast

import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.WeatherAdvice
import com.example.prueba.core.model.WeatherUiState

/**
 * Estado de la pantalla de detalle de pronóstico y recomendaciones.
 */
data class ForecastDetailUiState(
    val activeCity: CityLocation,
    val use24HourFormat: Boolean,
    val useFahrenheit: Boolean,
    val weatherState: WeatherUiState,
    val recommendations: List<WeatherAdvice> = emptyList()
)
