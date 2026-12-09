package com.example.prueba.core.data.remote

import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class WeatherFetchResult(
    val weatherInfo: WeatherInfo,
    val rawJson: String
)

/**
 * Fuente de datos remota para consultar el servicio meteorológico y geocodificación.
 */
interface WeatherRemoteDataSource {
    suspend fun fetchWeather(city: CityLocation): Result<WeatherFetchResult>

    suspend fun searchCities(query: String): Result<List<CityLocation>>
}

/**
 * Implementación HTTP basada en Open-Meteo REST API usando HttpURLConnection.
 */
class OpenMeteoRemoteDataSource : WeatherRemoteDataSource {

    override suspend fun fetchWeather(city: CityLocation): Result<WeatherFetchResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = WeatherApiConfig.buildForecastUrl(city.latitude, city.longitude)
                val body = httpGet(url)
                val weatherInfo = WeatherJsonParser.parseWeatherResponse(
                    rawJson = body,
                    cityName = city.name,
                    regionOrCountry = city.subtitle,
                    updatedAtMillis = System.currentTimeMillis(),
                    isCached = false
                )
                WeatherFetchResult(weatherInfo = weatherInfo, rawJson = body)
            }
        }

    override suspend fun searchCities(query: String): Result<List<CityLocation>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = query.trim()
                if (trimmed.length < 2) return@runCatching emptyList()
                val url = WeatherApiConfig.buildGeocodingUrl(trimmed)
                val body = httpGet(url)
                WeatherJsonParser.parseCitySearchResponse(body)
            }
        }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = WeatherApiConfig.CONNECT_TIMEOUT_MS
            readTimeout = WeatherApiConfig.READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                throw IOException("Error del servidor ($code)")
            }
            text
        } finally {
            connection.disconnect()
        }
    }
}
