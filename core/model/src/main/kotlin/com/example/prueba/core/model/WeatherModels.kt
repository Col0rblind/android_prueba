package com.example.prueba.core.model

/**
 * Condiciones climáticas normalizadas a partir de los códigos WMO de Open-Meteo.
 */
enum class WeatherCondition(val labelEs: String) {
    CLEAR_DAY("Despejado"),
    CLEAR_NIGHT("Noche despejada"),
    PARTLY_CLOUDY("Parcialmente nublado"),
    CLOUDY("Nublado"),
    FOG("Niebla"),
    DRIZZLE("Llovizna"),
    RAIN("Lluvia"),
    SNOW("Nieve"),
    THUNDERSTORM("Tormenta"),
    UNKNOWN("Variable");

    companion object {
        /**
         * Mapea un código meteorológico WMO a una condición legible y coherente con día/noche.
         */
        fun fromWmoCode(code: Int, isDay: Boolean): WeatherCondition = when (code) {
            0 -> if (isDay) CLEAR_DAY else CLEAR_NIGHT
            1, 2 -> PARTLY_CLOUDY
            3 -> CLOUDY
            45, 48 -> FOG
            51, 53, 55, 56, 57 -> DRIZZLE
            61, 63, 65, 66, 67, 80, 81, 82 -> RAIN
            71, 73, 75, 77, 85, 86 -> SNOW
            95, 96, 99 -> THUNDERSTORM
            else -> UNKNOWN
        }
    }
}

/**
 * Ubicación geográfica de una ciudad seleccionada o detectada mediante GPS.
 */
data class CityLocation(
    val name: String,
    val subtitle: String,
    val latitude: Double,
    val longitude: Double
)

/**
 * Punto individual del pronóstico horario.
 */
data class HourlyForecast(
    val timeLabel: String,
    val temperatureC: Double,
    val condition: WeatherCondition
)

/**
 * Información meteorológica completa para una ciudad en un instante dado.
 */
data class WeatherInfo(
    val cityName: String,
    val regionOrCountry: String,
    val latitude: Double,
    val longitude: Double,
    val temperatureC: Double,
    val feelsLikeC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val minTempC: Double,
    val maxTempC: Double,
    val isDay: Boolean,
    val condition: WeatherCondition,
    val hourlyForecasts: List<HourlyForecast>,
    val updatedAtMillis: Long,
    val isCached: Boolean = false
)

/**
 * Estado reactivo de carga para la consulta del clima (patrón State).
 */
sealed interface WeatherUiState {
    data object Loading : WeatherUiState

    data class Success(
        val weather: WeatherInfo,
        val isRefreshing: Boolean = false
    ) : WeatherUiState

    data class Error(
        val message: String,
        val cachedWeather: WeatherInfo? = null
    ) : WeatherUiState
}
