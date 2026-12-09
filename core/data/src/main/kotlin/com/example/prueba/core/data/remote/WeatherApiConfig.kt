package com.example.prueba.core.data.remote

import java.net.URLEncoder
import java.util.Locale

/**
 * Configuración centralizada de endpoints, parámetros y tiempos de espera para los servidores Open-Meteo.
 */
object WeatherApiConfig {
    const val FORECAST_BASE_URL = "https://api.open-meteo.com/v1/forecast"
    const val GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/v1/search"
    const val CONNECT_TIMEOUT_MS = 10_000
    const val READ_TIMEOUT_MS = 10_000
    const val FORECAST_DAYS = 2
    const val GEOCODING_MAX_RESULTS = 8
    const val LANGUAGE_CODE = "es"

    fun buildForecastUrl(latitude: Double, longitude: Double): String = String.format(
        Locale.US,
        "%s?latitude=%.4f&longitude=%.4f" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,weather_code,is_day" +
            "&daily=temperature_2m_max,temperature_2m_min" +
            "&timezone=auto&forecast_days=%d",
        FORECAST_BASE_URL,
        latitude,
        longitude,
        FORECAST_DAYS
    )

    fun buildGeocodingUrl(query: String): String {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        return "$GEOCODING_BASE_URL?name=$encoded&count=$GEOCODING_MAX_RESULTS&language=$LANGUAGE_CODE&format=json"
    }
}
