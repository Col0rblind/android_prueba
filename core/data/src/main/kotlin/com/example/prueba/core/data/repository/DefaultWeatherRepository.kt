package com.example.prueba.core.data.repository

import com.example.prueba.core.data.local.UserPreferencesDataSource
import com.example.prueba.core.data.remote.WeatherJsonParser
import com.example.prueba.core.data.remote.WeatherRemoteDataSource
import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.WeatherInfo

/**
 * Repositorio principal del clima que coordina la fuente remota Open-Meteo con la caché local.
 */
class DefaultWeatherRepository(
    private val remoteDataSource: WeatherRemoteDataSource,
    private val preferencesDataSource: UserPreferencesDataSource
) : WeatherRepository {

    override val defaultCity: CityLocation = CityLocation(
        name = "Ciudad de México",
        subtitle = "México",
        latitude = 19.4326,
        longitude = -99.1332
    )

    override val popularCities: List<CityLocation> = listOf(
        defaultCity,
        CityLocation("Madrid", "España", 40.4168, -3.7038),
        CityLocation("Bogotá", "Colombia", 4.7110, -74.0721),
        CityLocation("Buenos Aires", "Argentina", -34.6037, -58.3816),
        CityLocation("Lima", "Perú", -12.0464, -77.0428),
        CityLocation("Santiago", "Chile", -33.4489, -70.6693),
        CityLocation("Monterrey", "Nuevo León, México", 25.6866, -100.3161),
        CityLocation("Guadalajara", "Jalisco, México", 20.6597, -103.3496),
        CityLocation("Barcelona", "España", 41.3874, 2.1686)
    )

    override suspend fun fetchWeather(city: CityLocation): Result<WeatherInfo> =
        remoteDataSource.fetchWeather(city).map { fetchResult ->
            preferencesDataSource.saveCachedWeatherPayload(
                rawJson = fetchResult.rawJson,
                cityName = fetchResult.weatherInfo.cityName,
                regionOrCountry = fetchResult.weatherInfo.regionOrCountry,
                updatedAtMillis = fetchResult.weatherInfo.updatedAtMillis
            )
            fetchResult.weatherInfo
        }

    override suspend fun searchCities(query: String): Result<List<CityLocation>> =
        remoteDataSource.searchCities(query)

    override fun loadCachedWeather(): WeatherInfo? {
        val payload = preferencesDataSource.getCachedWeatherPayload() ?: return null
        return runCatching {
            WeatherJsonParser.parseWeatherResponse(
                rawJson = payload.rawJson,
                cityName = payload.cityName,
                regionOrCountry = payload.regionOrCountry,
                updatedAtMillis = payload.updatedAtMillis,
                isCached = true
            )
        }.getOrNull()
    }
}
