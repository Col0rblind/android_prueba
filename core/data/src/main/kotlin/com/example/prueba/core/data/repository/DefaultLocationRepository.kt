package com.example.prueba.core.data.repository

import com.example.prueba.core.data.location.LocationDataSource
import com.example.prueba.core.domain.repository.LocationRepository
import com.example.prueba.core.model.CityLocation

/**
 * Repositorio de ubicación que delega en la fuente nativa del dispositivo.
 */
class DefaultLocationRepository(
    private val dataSource: LocationDataSource
) : LocationRepository {

    override fun hasLocationPermission(): Boolean = dataSource.hasLocationPermission()

    override suspend fun getCurrentCityOrNull(): CityLocation? = dataSource.getCurrentCityOrNull()
}
