package com.example.prueba.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prueba.core.domain.repository.LocationRepository
import com.example.prueba.core.domain.repository.UserPreferencesRepository
import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.domain.usecase.GetWeatherForCityUseCase
import com.example.prueba.core.domain.usecase.ResolveActiveCityUseCase
import com.example.prueba.core.domain.usecase.SearchCitiesUseCase
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.TimeGreetingFormatter
import com.example.prueba.core.model.WeatherUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel del panel principal siguiendo el patrón MVVM y desacoplado mediante repositorios.
 */
class DashboardViewModel(
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val locationRepository: LocationRepository,
    private val getWeatherForCity: GetWeatherForCityUseCase,
    private val searchCities: SearchCitiesUseCase,
    private val resolveActiveCity: ResolveActiveCityUseCase,
    private val currentTimeProvider: () -> Long = { System.currentTimeMillis() },
    private val startBackgroundJobs: Boolean = true
) : ViewModel() {

    private var searchJob: Job? = null
    private var weatherJob: Job? = null

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeUserSettings()
        if (startBackgroundJobs) {
            startClockTicker()
            loadInitialWeather()
            viewModelScope.launch {
                delay(6_000L)
                _uiState.update { it.copy(showWelcomeChip = false) }
            }
        }
    }

    private fun createInitialState(): DashboardUiState {
        val now = currentTimeProvider()
        val settings = preferencesRepository.settings.value
        val timeParts = TimeGreetingFormatter.formatTimeParts(now, settings.use24HourFormat)
        val greeting = TimeGreetingFormatter.buildGreeting(timeParts.hourOfDay, settings.userName)
        val savedCity = settings.savedCity ?: weatherRepository.defaultCity
        val cachedWeather = weatherRepository.loadCachedWeather()

        return DashboardUiState(
            timeParts = timeParts,
            greeting = greeting,
            userName = settings.userName,
            use24HourFormat = settings.use24HourFormat,
            useFahrenheit = settings.useFahrenheit,
            weatherState = if (cachedWeather != null) {
                WeatherUiState.Success(weather = cachedWeather, isRefreshing = true)
            } else {
                WeatherUiState.Loading
            },
            activeCity = savedCity,
            popularCities = weatherRepository.popularCities,
            usingDeviceLocation = settings.usingDeviceLocation,
            hasLocationPermission = locationRepository.hasLocationPermission()
        )
    }

    private fun observeUserSettings() {
        viewModelScope.launch {
            preferencesRepository.settings.collect { settings ->
                val now = currentTimeProvider()
                _uiState.update { current ->
                    val timeParts = TimeGreetingFormatter.formatTimeParts(now, settings.use24HourFormat)
                    val greeting = TimeGreetingFormatter.buildGreeting(
                        timeParts.hourOfDay,
                        settings.userName
                    )
                    current.copy(
                        timeParts = timeParts,
                        greeting = greeting,
                        userName = settings.userName,
                        use24HourFormat = settings.use24HourFormat,
                        useFahrenheit = settings.useFahrenheit,
                        usingDeviceLocation = settings.usingDeviceLocation,
                        activeCity = settings.savedCity ?: current.activeCity
                    )
                }
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                val now = currentTimeProvider()
                _uiState.update { current ->
                    val timeParts = TimeGreetingFormatter.formatTimeParts(now, current.use24HourFormat)
                    val greeting = TimeGreetingFormatter.buildGreeting(
                        timeParts.hourOfDay,
                        current.userName
                    )
                    current.copy(timeParts = timeParts, greeting = greeting)
                }
                val nextSecondDelay = 1_000L - (now % 1_000L)
                delay(nextSecondDelay.coerceIn(100L, 1_000L))
            }
        }
    }

    private fun loadInitialWeather() {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            val cityToFetch = resolveActiveCity()
            fetchWeatherForCity(cityToFetch)
        }
    }

    fun refreshWeather() {
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            markWeatherRefreshing()
            val targetCity = resolveActiveCity()
            fetchWeatherForCity(targetCity)
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasLocationPermission = granted) }
        if (granted && _uiState.value.usingDeviceLocation) {
            refreshWeather()
        }
    }

    fun useDeviceLocation() {
        preferencesRepository.setUsingDeviceLocation(true)
        _uiState.update { it.copy(usingDeviceLocation = true) }
        refreshWeather()
    }

    fun selectCity(city: CityLocation) {
        preferencesRepository.setUsingDeviceLocation(false)
        preferencesRepository.saveCity(city)
        _uiState.update {
            it.copy(
                activeCity = city,
                usingDeviceLocation = false,
                citySearchQuery = "",
                citySearchResults = emptyList(),
                citySearchError = null
            )
        }
        weatherJob?.cancel()
        weatherJob = viewModelScope.launch {
            markWeatherRefreshing()
            fetchWeatherForCity(city)
        }
    }

    private fun markWeatherRefreshing() {
        _uiState.update { current ->
            val updatedWeatherState = when (val ws = current.weatherState) {
                is WeatherUiState.Success -> ws.copy(isRefreshing = true)
                is WeatherUiState.Error -> {
                    val cachedWeather = ws.cachedWeather
                    if (cachedWeather != null) {
                        WeatherUiState.Success(cachedWeather, isRefreshing = true)
                    } else {
                        WeatherUiState.Loading
                    }
                }
                WeatherUiState.Loading -> WeatherUiState.Loading
            }
            current.copy(weatherState = updatedWeatherState)
        }
    }

    private suspend fun fetchWeatherForCity(city: CityLocation) {
        _uiState.update { it.copy(activeCity = city) }
        getWeatherForCity(city)
            .onSuccess { weatherInfo ->
                _uiState.update {
                    it.copy(
                        weatherState = WeatherUiState.Success(
                            weather = weatherInfo,
                            isRefreshing = false
                        )
                    )
                }
            }
            .onFailure { error ->
                val cached = when (val currentWeather = _uiState.value.weatherState) {
                    is WeatherUiState.Success -> currentWeather.weather
                    is WeatherUiState.Error -> currentWeather.cachedWeather
                    WeatherUiState.Loading -> weatherRepository.loadCachedWeather()
                }
                val friendlyMessage = error.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "No se pudo obtener el clima. Verifica tu conexión a internet."
                _uiState.update {
                    it.copy(
                        weatherState = WeatherUiState.Error(
                            message = friendlyMessage,
                            cachedWeather = cached
                        )
                    )
                }
            }
    }

    fun updateUserName(name: String) {
        preferencesRepository.updateUserName(name)
    }

    fun toggleTimeFormat() {
        val next = !_uiState.value.use24HourFormat
        preferencesRepository.set24HourFormat(next)
    }

    fun toggleTemperatureUnit() {
        val next = !_uiState.value.useFahrenheit
        preferencesRepository.setFahrenheit(next)
    }

    fun dismissWelcomeChip() {
        _uiState.update { it.copy(showWelcomeChip = false) }
    }

    fun updateCitySearchQuery(query: String) {
        _uiState.update { it.copy(citySearchQuery = query, citySearchError = null) }
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < SearchCitiesUseCase.MIN_QUERY_LENGTH) {
            _uiState.update {
                it.copy(citySearchResults = emptyList(), isSearchingCities = false)
            }
            return
        }
        searchJob = viewModelScope.launch {
            delay(350L)
            _uiState.update { it.copy(isSearchingCities = true) }
            searchCities(trimmed)
                .onSuccess { results ->
                    _uiState.update {
                        it.copy(
                            citySearchResults = results,
                            isSearchingCities = false,
                            citySearchError = if (results.isEmpty()) "No se encontraron ciudades" else null
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isSearchingCities = false,
                            citySearchError = "Sin conexión para buscar ciudades"
                        )
                    }
                }
        }
    }
}

/**
 * Factory para instanciar DashboardViewModel con sus dependencias inyectadas (patrón Factory).
 */
class DashboardViewModelFactory(
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val locationRepository: LocationRepository,
    private val getWeatherForCity: GetWeatherForCityUseCase,
    private val searchCities: SearchCitiesUseCase,
    private val resolveActiveCity: ResolveActiveCityUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(
                weatherRepository = weatherRepository,
                preferencesRepository = preferencesRepository,
                locationRepository = locationRepository,
                getWeatherForCity = getWeatherForCity,
                searchCities = searchCities,
                resolveActiveCity = resolveActiveCity
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
