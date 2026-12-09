package com.example.prueba.core.domain.repository

import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.WeatherInfo

/**
 * Contrato de repositorio para la obtención de clima, búsqueda de ciudades y lectura de caché.
 */
interface WeatherRepository {
    val defaultCity: CityLocation
    val popularCities: List<CityLocation>

    suspend fun fetchWeather(city: CityLocation): Result<WeatherInfo>

    suspend fun searchCities(query: String): Result<List<CityLocation>>

    fun loadCachedWeather(): WeatherInfo?
}
