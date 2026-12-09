package com.example.prueba.core.domain.repository

import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.UserSettings
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de repositorio para observar y actualizar las preferencias del usuario.
 */
interface UserPreferencesRepository {
    val settings: StateFlow<UserSettings>

    fun updateUserName(name: String)

    fun set24HourFormat(enabled: Boolean)

    fun setFahrenheit(enabled: Boolean)

    fun setUsingDeviceLocation(useDevice: Boolean)

    fun saveCity(city: CityLocation)
}
