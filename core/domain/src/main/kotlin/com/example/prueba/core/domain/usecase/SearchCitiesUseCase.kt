package com.example.prueba.core.domain.usecase

import com.example.prueba.core.domain.repository.WeatherRepository
import com.example.prueba.core.model.CityLocation

/**
 * Caso de uso para buscar ciudades aplicando validación mínima de longitud de consulta.
 */
class SearchCitiesUseCase(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(query: String): Result<List<CityLocation>> {
        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) {
            return Result.success(emptyList())
        }
        return weatherRepository.searchCities(trimmed)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}
