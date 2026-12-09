package com.example.prueba.di

import android.content.Context
import com.example.prueba.core.data.local.SharedPrefsUserPreferencesDataSource
import com.example.prueba.core.data.location.AndroidLocationDataSource
import com.example.prueba.core.data.remote.OpenMeteoRemoteDataSource
import com.example.prueba.core.data.repository.DefaultLocationRepository
import com.example.prueba.core.data.repository.DefaultUserPreferencesRepository
import com.example.prueba.core.data.repository.DefaultWeatherRepository
import com.example.prueba.core.domain.repository.LocationRepository
import com.example.prueba.core.domain.repository.UserPreferencesRepository
import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.domain.usecase.GetWeatherForCityUseCase
import com.example.prueba.core.domain.usecase.ResolveActiveCityUseCase
import com.example.prueba.core.domain.usecase.SearchCitiesUseCase
import com.example.prueba.feature.dashboard.DashboardViewModelFactory
import com.example.prueba.feature.forecast.ForecastDetailViewModelFactory
import com.example.prueba.feature.settings.SettingsViewModelFactory

/**
 * Contenedor manual de inyección de dependencias para ensamblar capas y módulos de la app.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val preferencesDataSource by lazy {
        SharedPrefsUserPreferencesDataSource(appContext)
    }

    private val weatherRemoteDataSource by lazy {
        OpenMeteoRemoteDataSource()
    }

    private val locationDataSource by lazy {
        AndroidLocationDataSource(appContext)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        DefaultUserPreferencesRepository(preferencesDataSource)
    }

    val weatherRepository: WeatherRepository by lazy {
        DefaultWeatherRepository(
            remoteDataSource = weatherRemoteDataSource,
            preferencesDataSource = preferencesDataSource
        )
    }

    val locationRepository: LocationRepository by lazy {
        DefaultLocationRepository(locationDataSource)
    }

    val getWeatherForCityUseCase by lazy {
        GetWeatherForCityUseCase(weatherRepository)
    }

    val searchCitiesUseCase by lazy {
        SearchCitiesUseCase(weatherRepository)
    }

    val resolveActiveCityUseCase by lazy {
        ResolveActiveCityUseCase(
            locationRepository = locationRepository,
            preferencesRepository = userPreferencesRepository,
            weatherRepository = weatherRepository
        )
    }

    fun dashboardViewModelFactory(): DashboardViewModelFactory = DashboardViewModelFactory(
        weatherRepository = weatherRepository,
        preferencesRepository = userPreferencesRepository,
        locationRepository = locationRepository,
        getWeatherForCity = getWeatherForCityUseCase,
        searchCities = searchCitiesUseCase,
        resolveActiveCity = resolveActiveCityUseCase
    )

    fun forecastDetailViewModelFactory(): ForecastDetailViewModelFactory =
        ForecastDetailViewModelFactory(
            weatherRepository = weatherRepository,
            preferencesRepository = userPreferencesRepository,
            getWeatherForCity = getWeatherForCityUseCase
        )

    fun settingsViewModelFactory(): SettingsViewModelFactory =
        SettingsViewModelFactory(preferencesRepository = userPreferencesRepository)
}
