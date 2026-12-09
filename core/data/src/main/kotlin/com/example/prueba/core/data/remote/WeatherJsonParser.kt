package com.example.prueba.core.data.remote

import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.HourlyForecast
import com.example.prueba.core.model.WeatherCondition
import com.example.prueba.core.model.WeatherInfo
import org.json.JSONObject

/**
 * Transformador (Mapper) de respuestas JSON de Open-Meteo hacia los modelos de dominio.
 */
object WeatherJsonParser {

    fun parseWeatherResponse(
        rawJson: String,
        cityName: String,
        regionOrCountry: String,
        updatedAtMillis: Long,
        isCached: Boolean
    ): WeatherInfo {
        val root = JSONObject(rawJson)
        val latitude = root.optDouble("latitude", 0.0)
        val longitude = root.optDouble("longitude", 0.0)

        val current = root.getJSONObject("current")
        val temperatureC = current.getDouble("temperature_2m")
        val feelsLikeC = current.optDouble("apparent_temperature", temperatureC)
        val humidityPercent = current.optInt("relative_humidity_2m", 0)
        val windSpeedKmh = current.optDouble("wind_speed_10m", 0.0)
        val isDay = current.optInt("is_day", 1) == 1
        val wmoCode = current.optInt("weather_code", -1)
        val currentTimeIso = current.optString("time", "")

        val daily = root.optJSONObject("daily")
        val minTempC = daily?.optJSONArray("temperature_2m_min")?.optDouble(0, temperatureC)
            ?: temperatureC
        val maxTempC = daily?.optJSONArray("temperature_2m_max")?.optDouble(0, temperatureC)
            ?: temperatureC

        val hourlyForecasts = parseHourlyForecasts(
            hourlyObj = root.optJSONObject("hourly"),
            currentTimeIso = currentTimeIso
        )

        return WeatherInfo(
            cityName = cityName,
            regionOrCountry = regionOrCountry,
            latitude = latitude,
            longitude = longitude,
            temperatureC = temperatureC,
            feelsLikeC = feelsLikeC,
            humidityPercent = humidityPercent,
            windSpeedKmh = windSpeedKmh,
            minTempC = minTempC,
            maxTempC = maxTempC,
            isDay = isDay,
            condition = WeatherCondition.fromWmoCode(wmoCode, isDay),
            hourlyForecasts = hourlyForecasts,
            updatedAtMillis = updatedAtMillis,
            isCached = isCached
        )
    }

    private fun parseHourlyForecasts(
        hourlyObj: JSONObject?,
        currentTimeIso: String
    ): List<HourlyForecast> {
        if (hourlyObj == null) return emptyList()
        val times = hourlyObj.optJSONArray("time") ?: return emptyList()
        val temps = hourlyObj.optJSONArray("temperature_2m") ?: return emptyList()
        val codes = hourlyObj.optJSONArray("weather_code") ?: return emptyList()
        val isDayArr = hourlyObj.optJSONArray("is_day")

        val currentHourPrefix = currentTimeIso.take(13)
        var startIndex = 0
        if (currentHourPrefix.length == 13) {
            for (i in 0 until times.length()) {
                val itemTime = times.optString(i, "")
                if (itemTime.startsWith(currentHourPrefix)) {
                    startIndex = i + 1
                    break
                }
            }
        }

        val result = mutableListOf<HourlyForecast>()
        val maxItems = 8
        val count = minOf(times.length(), temps.length(), codes.length())
        var idx = startIndex
        while (idx < count && result.size < maxItems) {
            val iso = times.optString(idx, "")
            val hourLabel = if (iso.length >= 16) iso.substring(11, 16) else iso
            val temp = temps.optDouble(idx, 0.0)
            val code = codes.optInt(idx, -1)
            val isDay = isDayArr?.optInt(idx, 1) != 0
            result.add(
                HourlyForecast(
                    timeLabel = hourLabel,
                    temperatureC = temp,
                    condition = WeatherCondition.fromWmoCode(code, isDay)
                )
            )
            idx++
        }
        return result
    }

    fun parseCitySearchResponse(rawJson: String): List<CityLocation> {
        val root = JSONObject(rawJson)
        val results = root.optJSONArray("results") ?: return emptyList()
        val cities = mutableListOf<CityLocation>()
        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val name = item.optString("name", "").trim()
            if (name.isEmpty()) continue
            val admin1 = item.optString("admin1", "").trim()
            val country = item.optString("country", "").trim()
            val subtitle = listOf(admin1, country)
                .filter { it.isNotEmpty() && it != name }
                .distinct()
                .joinToString(", ")
            val lat = item.optDouble("latitude", Double.NaN)
            val lon = item.optDouble("longitude", Double.NaN)
            if (lat.isNaN() || lon.isNaN()) continue
            cities.add(
                CityLocation(
                    name = name,
                    subtitle = subtitle,
                    latitude = lat,
                    longitude = lon
                )
            )
        }
        return cities
    }
}
