package com.example.prueba.core.model

import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherAdvisorTest {

    @Test
    fun buildAdvice_rainWindAndHumidity_includesRelevantRecommendations() {
        val weather = WeatherInfo(
            cityName = "Bogotá",
            regionOrCountry = "Colombia",
            latitude = 4.71,
            longitude = -74.07,
            temperatureC = 11.0,
            feelsLikeC = 9.0,
            humidityPercent = 88,
            windSpeedKmh = 35.0,
            minTempC = 8.0,
            maxTempC = 16.0,
            isDay = true,
            condition = WeatherCondition.RAIN,
            hourlyForecasts = emptyList(),
            updatedAtMillis = 0L
        )

        val adviceTitles = WeatherAdvisor.buildAdvice(weather).map { it.title }
        assertTrue(adviceTitles.any { it.contains("lluvia", ignoreCase = true) })
        assertTrue(adviceTitles.any { it.contains("frío", ignoreCase = true) })
        assertTrue(adviceTitles.any { it.contains("Viento", ignoreCase = true) })
        assertTrue(adviceTitles.any { it.contains("Humedad", ignoreCase = true) })
    }

    @Test
    fun buildAdvice_hotSunnyDay_recommendsSunProtection() {
        val weather = WeatherInfo(
            cityName = "Monterrey",
            regionOrCountry = "México",
            latitude = 25.68,
            longitude = -100.31,
            temperatureC = 32.0,
            feelsLikeC = 34.0,
            humidityPercent = 30,
            windSpeedKmh = 10.0,
            minTempC = 22.0,
            maxTempC = 35.0,
            isDay = true,
            condition = WeatherCondition.CLEAR_DAY,
            hourlyForecasts = emptyList(),
            updatedAtMillis = 0L
        )

        val adviceTitles = WeatherAdvisor.buildAdvice(weather).map { it.title }
        assertTrue(adviceTitles.any { it.contains("sol", ignoreCase = true) })
        assertTrue(adviceTitles.any { it.contains("Calor", ignoreCase = true) })
    }
}
