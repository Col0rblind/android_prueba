package com.example.prueba.feature.dashboard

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
import com.example.prueba.core.model.WeatherUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val defaultCity = CityLocation("Ciudad de México", "México", 19.43, -99.13)
    private val madrid = CityLocation("Madrid", "España", 40.41, -3.70)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun selectCity_updatesPreferencesAndFetchesCityWeather() = runTest {
        val weatherRepo = FakeWeatherRepository(defaultCity)
        val prefsRepo = FakePrefsRepository(UserSettings())
        val locationRepo = FakeLocationRepository()
        val viewModel = createViewModel(weatherRepo, prefsRepo, locationRepo)

        viewModel.selectCity(madrid)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(madrid, state.activeCity)
        assertEquals(false, state.usingDeviceLocation)
        assertTrue(state.weatherState is WeatherUiState.Success)
        assertEquals("Madrid", (state.weatherState as WeatherUiState.Success).weather.cityName)
    }

    @Test
    fun toggleFormatAndTemperature_updatesUiStateThroughPreferences() = runTest {
        val weatherRepo = FakeWeatherRepository(defaultCity)
        val prefsRepo = FakePrefsRepository(UserSettings())
        val locationRepo = FakeLocationRepository()
        val viewModel = createViewModel(weatherRepo, prefsRepo, locationRepo)

        viewModel.toggleTimeFormat()
        viewModel.toggleTemperatureUnit()
        advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.use24HourFormat)
        assertEquals(true, viewModel.uiState.value.useFahrenheit)
    }

    @Test
    fun updateCitySearchQuery_debouncesAndPopulatesResults() = runTest {
        val weatherRepo = FakeWeatherRepository(defaultCity, searchResults = listOf(madrid))
        val prefsRepo = FakePrefsRepository(UserSettings())
        val locationRepo = FakeLocationRepository()
        val viewModel = createViewModel(weatherRepo, prefsRepo, locationRepo)

        viewModel.updateCitySearchQuery("Mad")
        advanceTimeBy(400L)
        advanceUntilIdle()

        assertEquals(listOf(madrid), viewModel.uiState.value.citySearchResults)
        assertEquals(null, viewModel.uiState.value.citySearchError)
    }

    private fun createViewModel(
        weatherRepo: WeatherRepository,
        prefsRepo: UserPreferencesRepository,
        locationRepo: LocationRepository
    ): DashboardViewModel = DashboardViewModel(
        weatherRepository = weatherRepo,
        preferencesRepository = prefsRepo,
        locationRepository = locationRepo,
        getWeatherForCity = GetWeatherForCityUseCase(weatherRepo),
        searchCities = SearchCitiesUseCase(weatherRepo),
        resolveActiveCity = ResolveActiveCityUseCase(locationRepo, prefsRepo, weatherRepo),
        currentTimeProvider = { 1_765_000_000_000L },
        startBackgroundJobs = false
    )

    private class FakeWeatherRepository(
        override val defaultCity: CityLocation,
        private val searchResults: List<CityLocation> = emptyList()
    ) : WeatherRepository {
        override val popularCities: List<CityLocation> = listOf(defaultCity)

        override suspend fun fetchWeather(city: CityLocation): Result<WeatherInfo> = Result.success(
            WeatherInfo(
                cityName = city.name,
                regionOrCountry = city.subtitle,
                latitude = city.latitude,
                longitude = city.longitude,
                temperatureC = 20.0,
                feelsLikeC = 19.0,
                humidityPercent = 50,
                windSpeedKmh = 10.0,
                minTempC = 12.0,
                maxTempC = 24.0,
                isDay = true,
                condition = WeatherCondition.CLEAR_DAY,
                hourlyForecasts = emptyList(),
                updatedAtMillis = 1000L
            )
        )

        override suspend fun searchCities(query: String): Result<List<CityLocation>> =
            Result.success(searchResults)

        override fun loadCachedWeather(): WeatherInfo? = null
    }

    private class FakePrefsRepository(initial: UserSettings) : UserPreferencesRepository {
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

    private class FakeLocationRepository : LocationRepository {
        override fun hasLocationPermission(): Boolean = false
        override suspend fun getCurrentCityOrNull(): CityLocation? = null
    }
}
