package com.example.prueba.feature.forecast

import com.example.prueba.core.domain.repository.UserPreferencesRepository
import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.domain.usecase.GetWeatherForCityUseCase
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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForecastDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val defaultCity = CityLocation("Bogotá", "Colombia", 4.71, -74.07)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun refreshForecast_successPopulatesWeatherAndRecommendations() = runTest {
        val weatherRepo = object : WeatherRepository {
            override val defaultCity: CityLocation = this@ForecastDetailViewModelTest.defaultCity
            override val popularCities: List<CityLocation> = listOf(defaultCity)
            override suspend fun fetchWeather(city: CityLocation): Result<WeatherInfo> = Result.success(
                WeatherInfo(
                    cityName = city.name,
                    regionOrCountry = city.subtitle,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    temperatureC = 11.0,
                    feelsLikeC = 9.0,
                    humidityPercent = 85,
                    windSpeedKmh = 15.0,
                    minTempC = 8.0,
                    maxTempC = 15.0,
                    isDay = true,
                    condition = WeatherCondition.RAIN,
                    hourlyForecasts = emptyList(),
                    updatedAtMillis = 1000L
                )
            )
            override suspend fun searchCities(query: String): Result<List<CityLocation>> =
                Result.success(emptyList())
            override fun loadCachedWeather(): WeatherInfo? = null
        }

        val prefsRepo = object : UserPreferencesRepository {
            private val _settings = MutableStateFlow(UserSettings(savedCity = defaultCity))
            override val settings: StateFlow<UserSettings> = _settings
            override fun updateUserName(name: String) = Unit
            override fun set24HourFormat(enabled: Boolean) = Unit
            override fun setFahrenheit(enabled: Boolean) = Unit
            override fun setUsingDeviceLocation(useDevice: Boolean) = Unit
            override fun saveCity(city: CityLocation) = Unit
        }

        val viewModel = ForecastDetailViewModel(
            weatherRepository = weatherRepo,
            preferencesRepository = prefsRepo,
            getWeatherForCity = GetWeatherForCityUseCase(weatherRepo),
            loadOnStart = false
        )

        viewModel.refreshForecast()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.weatherState is WeatherUiState.Success)
        assertTrue(state.recommendations.isNotEmpty())
    }
}
