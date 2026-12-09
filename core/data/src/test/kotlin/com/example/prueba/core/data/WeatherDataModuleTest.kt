package com.example.prueba.core.data

import com.example.prueba.core.data.local.CachedWeatherPayload
import com.example.prueba.core.data.local.UserPreferencesDataSource
import com.example.prueba.core.data.remote.WeatherApiConfig
import com.example.prueba.core.data.remote.WeatherFetchResult
import com.example.prueba.core.data.remote.WeatherJsonParser
import com.example.prueba.core.data.remote.WeatherRemoteDataSource
import com.example.prueba.core.data.repository.DefaultWeatherRepository
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.UserSettings
import com.example.prueba.core.model.WeatherCondition
import com.example.prueba.core.model.WeatherInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherDataModuleTest {

    private val sampleForecastJson = """
        {
          "latitude": 4.711,
          "longitude": -74.072,
          "current": {
            "time": "2026-12-09T12:00",
            "temperature_2m": 19.5,
            "relative_humidity_2m": 62,
            "apparent_temperature": 18.8,
            "is_day": 1,
            "weather_code": 2,
            "wind_speed_10m": 12.4
          },
          "daily": {
            "temperature_2m_max": [21.0],
            "temperature_2m_min": [9.5]
          },
          "hourly": {
            "time": ["2026-12-09T12:00", "2026-12-09T13:00", "2026-12-09T14:00"],
            "temperature_2m": [19.5, 20.4, 21.0],
            "weather_code": [2, 3, 61],
            "is_day": [1, 1, 1]
          }
        }
    """.trimIndent()

    private val sampleGeocodingJson = """
        {
          "results": [
            {
              "name": "Medellín",
              "admin1": "Antioquia",
              "country": "Colombia",
              "latitude": 6.2518,
              "longitude": -75.5636
            }
          ]
        }
    """.trimIndent()

    @Test
    fun weatherApiConfig_buildsExpectedUrls() {
        val forecastUrl = WeatherApiConfig.buildForecastUrl(4.711, -74.0721)
        assertTrue(forecastUrl.startsWith(WeatherApiConfig.FORECAST_BASE_URL))
        assertTrue(forecastUrl.contains("latitude=4.7110"))
        assertTrue(forecastUrl.contains("longitude=-74.0721"))

        val geoUrl = WeatherApiConfig.buildGeocodingUrl("Ciudad de México")
        assertTrue(geoUrl.startsWith(WeatherApiConfig.GEOCODING_BASE_URL))
        assertTrue(geoUrl.contains("language=es"))
    }

    @Test
    fun weatherJsonParser_parsesForecastAndHourlySlicesCorrectly() {
        val info = WeatherJsonParser.parseWeatherResponse(
            rawJson = sampleForecastJson,
            cityName = "Bogotá",
            regionOrCountry = "Colombia",
            updatedAtMillis = 12345L,
            isCached = false
        )

        assertEquals("Bogotá", info.cityName)
        assertEquals(19.5, info.temperatureC, 0.01)
        assertEquals(WeatherCondition.PARTLY_CLOUDY, info.condition)
        assertEquals(9.5, info.minTempC, 0.01)
        assertEquals(21.0, info.maxTempC, 0.01)
        assertEquals(2, info.hourlyForecasts.size)
        assertEquals("13:00", info.hourlyForecasts[0].timeLabel)
        assertEquals("14:00", info.hourlyForecasts[1].timeLabel)
        assertEquals(WeatherCondition.RAIN, info.hourlyForecasts[1].condition)
    }

    @Test
    fun weatherJsonParser_parsesCitySearchResults() {
        val cities = WeatherJsonParser.parseCitySearchResponse(sampleGeocodingJson)
        assertEquals(1, cities.size)
        assertEquals("Medellín", cities[0].name)
        assertEquals("Antioquia, Colombia", cities[0].subtitle)
    }

    @Test
    fun defaultWeatherRepository_cachesResponseOnSuccessAndLoadsCachedWeather() = runTest {
        val prefs = FakePreferencesDataSource()
        val parsed = WeatherJsonParser.parseWeatherResponse(
            rawJson = sampleForecastJson,
            cityName = "Bogotá",
            regionOrCountry = "Colombia",
            updatedAtMillis = 999L,
            isCached = false
        )
        val remote = object : WeatherRemoteDataSource {
            override suspend fun fetchWeather(city: CityLocation): Result<WeatherFetchResult> =
                Result.success(WeatherFetchResult(parsed, sampleForecastJson))

            override suspend fun searchCities(query: String): Result<List<CityLocation>> =
                Result.success(emptyList())
        }

        val repo = DefaultWeatherRepository(remote, prefs)
        val result = repo.fetchWeather(CityLocation("Bogotá", "Colombia", 4.711, -74.072))
        assertTrue(result.isSuccess)

        val cached = repo.loadCachedWeather()
        assertNotNull(cached)
        assertEquals("Bogotá", cached?.cityName)
        assertEquals(true, cached?.isCached)
    }

    private class FakePreferencesDataSource : UserPreferencesDataSource {
        private val _settings = MutableStateFlow(UserSettings())
        private var cached: CachedWeatherPayload? = null
        override val settings: StateFlow<UserSettings> = _settings
        override fun setUserName(name: String) = Unit
        override fun set24HourFormat(enabled: Boolean) = Unit
        override fun setFahrenheit(enabled: Boolean) = Unit
        override fun setUsingDeviceLocation(useDevice: Boolean) = Unit
        override fun saveCity(city: CityLocation) = Unit
        override fun getCachedWeatherPayload(): CachedWeatherPayload? = cached
        override fun saveCachedWeatherPayload(
            rawJson: String,
            cityName: String,
            regionOrCountry: String,
            updatedAtMillis: Long
        ) {
            cached = CachedWeatherPayload(rawJson, cityName, regionOrCountry, updatedAtMillis)
        }
    }
}
