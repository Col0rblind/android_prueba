package com.example.prueba.core.domain.repository

import com.example.prueba.core.model.CityLocation

/**
 * Contrato de repositorio para consultar permisos y ubicación geográfica del dispositivo.
 */
interface LocationRepository {
    fun hasLocationPermission(): Boolean

    suspend fun getCurrentCityOrNull(): CityLocation?
}
