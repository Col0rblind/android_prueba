package com.example.prueba.core.domain

import com.example.prueba.core.domain.repository.LocationRepository
import com.example.prueba.core.domain.repository.UserPreferencesRepository
import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.domain.usecase.GetWeatherForCityUseCase
import com.example.prueba.core.domain.usecase.ResolveActiveCityUseCase
import com.example.prueba.core.domain.usecase.SearchCitiesUseCase
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.UserSettings
import com.example.prueba.core.model.WeatherCondition
import com.example.prueba.core.model.WeatherInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainUseCasesTest {

    private val defaultCity = CityLocation("Ciudad de México", "México", 19.43, -99.13)
    private val bogota = CityLocation("Bogotá", "Colombia", 4.71, -74.07)

    @Test
    fun searchCitiesUseCase_shortQueryReturnsEmptyWithoutCallingRepo() = runTest {
        var repoCalled = false
        val weatherRepo = FakeWeatherRepository(
            defaultCity = defaultCity,
            onSearch = {
                repoCalled = true
                Result.success(listOf(bogota))
            }
        )
        val useCase = SearchCitiesUseCase(weatherRepo)

        val result = useCase("a ")
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isEmpty())
        assertEquals(false, repoCalled)
    }

    @Test
    fun searchCitiesUseCase_validQueryTrimsAndDelegatesToRepo() = runTest {
        var receivedQuery = ""
        val weatherRepo = FakeWeatherRepository(
            defaultCity = defaultCity,
            onSearch = { q ->
                receivedQuery = q
                Result.success(listOf(bogota))
            }
        )
        val useCase = SearchCitiesUseCase(weatherRepo)

        val result = useCase("  Bogotá  ")
        assertEquals("Bogotá", receivedQuery)
        assertEquals(listOf(bogota), result.getOrThrow())
    }

    @Test
    fun resolveActiveCityUseCase_prefersDetectedCityWhenPermissionGranted() = runTest {
        val prefsRepo = FakeUserPreferencesRepository(
            UserSettings(usingDeviceLocation = true, savedCity = defaultCity)
        )
        val locationRepo = FakeLocationRepository(hasPermission = true, detectedCity = bogota)
        val weatherRepo = FakeWeatherRepository(defaultCity = defaultCity)

        val resolved = ResolveActiveCityUseCase(locationRepo, prefsRepo, weatherRepo)()
        assertEquals(bogota, resolved)
        assertEquals(bogota, prefsRepo.settings.value.savedCity)
    }

    @Test
    fun resolveActiveCityUseCase_fallsBackToSavedOrDefaultWhenNoPermission() = runTest {
        val prefsRepo = FakeUserPreferencesRepository(
            UserSettings(usingDeviceLocation = true, savedCity = null)
        )
        val locationRepo = FakeLocationRepository(hasPermission = false, detectedCity = bogota)
        val weatherRepo = FakeWeatherRepository(defaultCity = defaultCity)

        val resolved = ResolveActiveCityUseCase(locationRepo, prefsRepo, weatherRepo)()
        assertEquals(defaultCity, resolved)
    }

    @Test
    fun getWeatherForCityUseCase_returnsWeatherFromRepository() = runTest {
        val expected = WeatherInfo(
            cityName = bogota.name,
            regionOrCountry = bogota.subtitle,
            latitude = bogota.latitude,
            longitude = bogota.longitude,
            temperatureC = 18.0,
            feelsLikeC = 17.5,
            humidityPercent = 65,
            windSpeedKmh = 11.0,
            minTempC = 10.0,
            maxTempC = 20.0,
            isDay = true,
            condition = WeatherCondition.PARTLY_CLOUDY,
            hourlyForecasts = emptyList(),
            updatedAtMillis = 1000L
        )
        val weatherRepo = FakeWeatherRepository(
            defaultCity = defaultCity,
            onFetch = { Result.success(expected) }
        )
        val result = GetWeatherForCityUseCase(weatherRepo)(bogota)
        assertEquals(expected, result.getOrThrow())
    }

    private class FakeWeatherRepository(
        override val defaultCity: CityLocation,
        private val onFetch: suspend (CityLocation) -> Result<WeatherInfo> = {
            Result.failure(IllegalStateException("unused"))
        },
        private val onSearch: suspend (String) -> Result<List<CityLocation>> = {
            Result.success(emptyList())
        }
    ) : WeatherRepository {
        override val popularCities: List<CityLocation> = listOf(defaultCity)
        override suspend fun fetchWeather(city: CityLocation): Result<WeatherInfo> = onFetch(city)
        override suspend fun searchCities(query: String): Result<List<CityLocation>> = onSearch(query)
        override fun loadCachedWeather(): WeatherInfo? = null
    }

    private class FakeUserPreferencesRepository(initial: UserSettings) : UserPreferencesRepository {
        private val _settings = MutableStateFlow(initial)
        override val settings: StateFlow<UserSettings> = _settings
        override fun updateUserName(name: String) {
            _settings.value = _settings.value.copy(userName = name.trim())
        }
        override fun set24HourFormat(enabled: Boolean) {
            _settings.value = _settings.value.copy(use24HourFormat = enabled)
        }
        override fun setFahrenheit(enabled: Boolean) {
            _settings.value = _settings.value.copy(useFahrenheit = enabled)
        }
        override fun setUsingDeviceLocation(useDevice: Boolean) {
            _settings.value = _settings.value.copy(usingDeviceLocation = useDevice)
        }
        override fun saveCity(city: CityLocation) {
            _settings.value = _settings.value.copy(savedCity = city)
        }
    }

    private class FakeLocationRepository(
        private val hasPermission: Boolean,
        private val detectedCity: CityLocation?
    ) : LocationRepository {
        override fun hasLocationPermission(): Boolean = hasPermission
        override suspend fun getCurrentCityOrNull(): CityLocation? = detectedCity
    }
}
