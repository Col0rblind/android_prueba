package com.example.prueba.feature.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prueba.core.domain.repository.UserPreferencesRepository
import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.domain.usecase.GetWeatherForCityUseCase
import com.example.prueba.core.model.WeatherAdvisor
import com.example.prueba.core.model.WeatherUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel del módulo de detalle del pronóstico horario y recomendaciones climáticas.
 */
class ForecastDetailViewModel(
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val getWeatherForCity: GetWeatherForCityUseCase,
    private val loadOnStart: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<ForecastDetailUiState> = _uiState.asStateFlow()

    init {
        observeSettings()
        if (loadOnStart) {
            refreshForecast()
        }
    }

    private fun createInitialState(): ForecastDetailUiState {
        val settings = preferencesRepository.settings.value
        val activeCity = settings.savedCity ?: weatherRepository.defaultCity
        val cached = weatherRepository.loadCachedWeather()
        return ForecastDetailUiState(
            activeCity = activeCity,
            use24HourFormat = settings.use24HourFormat,
            useFahrenheit = settings.useFahrenheit,
            weatherState = if (cached != null) {
                WeatherUiState.Success(weather = cached, isRefreshing = true)
            } else {
                WeatherUiState.Loading
            },
            recommendations = cached?.let { WeatherAdvisor.buildAdvice(it) } ?: emptyList()
        )
    }

    private fun observeSettings() {
        viewModelScope.launch {
            preferencesRepository.settings.collect { settings ->
                _uiState.update { current ->
                    current.copy(
                        activeCity = settings.savedCity ?: current.activeCity,
                        use24HourFormat = settings.use24HourFormat,
                        useFahrenheit = settings.useFahrenheit
                    )
                }
            }
        }
    }

    fun refreshForecast() {
        viewModelScope.launch {
            val targetCity = preferencesRepository.settings.value.savedCity ?: weatherRepository.defaultCity
            _uiState.update { current ->
                val loadingOrRefreshing = when (val ws = current.weatherState) {
                    is WeatherUiState.Success -> ws.copy(isRefreshing = true)
                    else -> WeatherUiState.Loading
                }
                current.copy(activeCity = targetCity, weatherState = loadingOrRefreshing)
            }
            getWeatherForCity(targetCity)
                .onSuccess { weather ->
                    _uiState.update {
                        it.copy(
                            weatherState = WeatherUiState.Success(weather = weather, isRefreshing = false),
                            recommendations = WeatherAdvisor.buildAdvice(weather)
                        )
                    }
                }
                .onFailure { error ->
                    val cached = weatherRepository.loadCachedWeather()
                    _uiState.update {
                        it.copy(
                            weatherState = WeatherUiState.Error(
                                message = error.localizedMessage ?: "No se pudo cargar el pronóstico.",
                                cachedWeather = cached
                            ),
                            recommendations = cached?.let { w -> WeatherAdvisor.buildAdvice(w) } ?: emptyList()
                        )
                    }
                }
        }
    }
}

class ForecastDetailViewModelFactory(
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val getWeatherForCity: GetWeatherForCityUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ForecastDetailViewModel::class.java)) {
            return ForecastDetailViewModel(
                weatherRepository = weatherRepository,
                preferencesRepository = preferencesRepository,
                getWeatherForCity = getWeatherForCity
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
