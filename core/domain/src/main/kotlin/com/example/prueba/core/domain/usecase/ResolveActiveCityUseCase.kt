package com.example.prueba.core.domain.usecase

import com.example.prueba.core.domain.repository.LocationRepository
import com.example.prueba.core.domain.repository.UserPreferencesRepository
import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.model.CityLocation

/**
 * Resuelve la ciudad activa priorizando el GPS del dispositivo si está habilitado y autorizado.
 */
class ResolveActiveCityUseCase(
    private val locationRepository: LocationRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(): CityLocation {
        val currentSettings = preferencesRepository.settings.value
        val fallbackCity = currentSettings.savedCity ?: weatherRepository.defaultCity
        if (currentSettings.usingDeviceLocation && locationRepository.hasLocationPermission()) {
            val detected = locationRepository.getCurrentCityOrNull()
            if (detected != null) {
                preferencesRepository.saveCity(detected)
                return detected
            }
        }
        return fallbackCity
    }
}
