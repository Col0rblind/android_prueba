package com.example.prueba.core.domain.usecase

import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.WeatherInfo

/**
 * Caso de uso encargado de consultar el pronóstico actualizado para una ciudad específica.
 */
class GetWeatherForCityUseCase(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(city: CityLocation): Result<WeatherInfo> =
        weatherRepository.fetchWeather(city)
}
