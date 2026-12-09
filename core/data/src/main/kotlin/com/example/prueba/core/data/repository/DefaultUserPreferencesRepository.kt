package com.example.prueba.core.data.repository

import com.example.prueba.core.data.local.UserPreferencesDataSource
import com.example.prueba.core.domain.repository.UserPreferencesRepository
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.UserSettings
import kotlinx.coroutines.flow.StateFlow

/**
 * Repositorio de preferencias de usuario respaldado por UserPreferencesDataSource.
 */
class DefaultUserPreferencesRepository(
    private val dataSource: UserPreferencesDataSource
) : UserPreferencesRepository {

    override val settings: StateFlow<UserSettings> = dataSource.settings

    override fun updateUserName(name: String) = dataSource.setUserName(name)

    override fun set24HourFormat(enabled: Boolean) = dataSource.set24HourFormat(enabled)

    override fun setFahrenheit(enabled: Boolean) = dataSource.setFahrenheit(enabled)

    override fun setUsingDeviceLocation(useDevice: Boolean) =
        dataSource.setUsingDeviceLocation(useDevice)

    override fun saveCity(city: CityLocation) = dataSource.saveCity(city)
}
