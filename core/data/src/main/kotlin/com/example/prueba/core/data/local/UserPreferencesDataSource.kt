package com.example.prueba.core.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CachedWeatherPayload(
    val rawJson: String,
    val cityName: String,
    val regionOrCountry: String,
    val updatedAtMillis: Long
)

/**
 * Fuente de datos local para preferencias de usuario y caché de última consulta climática.
 */
interface UserPreferencesDataSource {
    val settings: StateFlow<UserSettings>

    fun setUserName(name: String)

    fun set24HourFormat(enabled: Boolean)

    fun setFahrenheit(enabled: Boolean)

    fun setUsingDeviceLocation(useDevice: Boolean)

    fun saveCity(city: CityLocation)

    fun getCachedWeatherPayload(): CachedWeatherPayload?

    fun saveCachedWeatherPayload(
        rawJson: String,
        cityName: String,
        regionOrCountry: String,
        updatedAtMillis: Long
    )
}

/**
 * Implementación basada en SharedPreferences con flujo reactivo para sincronizar módulos.
 */
class SharedPrefsUserPreferencesDataSource(context: Context) : UserPreferencesDataSource {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSnapshot())
    override val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun readSnapshot(): UserSettings = UserSettings(
        userName = prefs.getString(KEY_USER_NAME, "") ?: "",
        use24HourFormat = prefs.getBoolean(KEY_24H_FORMAT, false),
        useFahrenheit = prefs.getBoolean(KEY_FAHRENHEIT, false),
        usingDeviceLocation = prefs.getBoolean(KEY_USE_DEVICE_LOCATION, true),
        savedCity = getSavedCity()
    )

    private fun getSavedCity(): CityLocation? {
        val name = prefs.getString(KEY_CITY_NAME, null) ?: return null
        val subtitle = prefs.getString(KEY_CITY_SUBTITLE, "") ?: ""
        if (!prefs.contains(KEY_CITY_LAT) || !prefs.contains(KEY_CITY_LON)) return null
        val lat = java.lang.Double.longBitsToDouble(
            prefs.getLong(KEY_CITY_LAT, java.lang.Double.doubleToRawLongBits(0.0))
        )
        val lon = java.lang.Double.longBitsToDouble(
            prefs.getLong(KEY_CITY_LON, java.lang.Double.doubleToRawLongBits(0.0))
        )
        return CityLocation(name = name, subtitle = subtitle, latitude = lat, longitude = lon)
    }

    override fun setUserName(name: String) {
        val cleaned = name.trim()
        prefs.edit { putString(KEY_USER_NAME, cleaned) }
        _settings.value = _settings.value.copy(userName = cleaned)
    }

    override fun set24HourFormat(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_24H_FORMAT, enabled) }
        _settings.value = _settings.value.copy(use24HourFormat = enabled)
    }

    override fun setFahrenheit(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_FAHRENHEIT, enabled) }
        _settings.value = _settings.value.copy(useFahrenheit = enabled)
    }

    override fun setUsingDeviceLocation(useDevice: Boolean) {
        prefs.edit { putBoolean(KEY_USE_DEVICE_LOCATION, useDevice) }
        _settings.value = _settings.value.copy(usingDeviceLocation = useDevice)
    }

    override fun saveCity(city: CityLocation) {
        prefs.edit {
            putString(KEY_CITY_NAME, city.name)
            putString(KEY_CITY_SUBTITLE, city.subtitle)
            putLong(KEY_CITY_LAT, java.lang.Double.doubleToRawLongBits(city.latitude))
            putLong(KEY_CITY_LON, java.lang.Double.doubleToRawLongBits(city.longitude))
        }
        _settings.value = _settings.value.copy(savedCity = city)
    }

    override fun getCachedWeatherPayload(): CachedWeatherPayload? {
        val json = prefs.getString(KEY_CACHED_WEATHER_JSON, null) ?: return null
        val city = prefs.getString(KEY_CACHED_WEATHER_CITY, null) ?: return null
        val subtitle = prefs.getString(KEY_CACHED_WEATHER_SUBTITLE, "") ?: ""
        val updatedAt = prefs.getLong(KEY_CACHED_WEATHER_TIME, 0L)
        return CachedWeatherPayload(
            rawJson = json,
            cityName = city,
            regionOrCountry = subtitle,
            updatedAtMillis = updatedAt
        )
    }

    override fun saveCachedWeatherPayload(
        rawJson: String,
        cityName: String,
        regionOrCountry: String,
        updatedAtMillis: Long
    ) {
        prefs.edit {
            putString(KEY_CACHED_WEATHER_JSON, rawJson)
            putString(KEY_CACHED_WEATHER_CITY, cityName)
            putString(KEY_CACHED_WEATHER_SUBTITLE, regionOrCountry)
            putLong(KEY_CACHED_WEATHER_TIME, updatedAtMillis)
        }
    }

    companion object {
        private const val PREFS_NAME = "hora_clima_prefs"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_24H_FORMAT = "use_24h_format"
        private const val KEY_FAHRENHEIT = "use_fahrenheit"
        private const val KEY_USE_DEVICE_LOCATION = "use_device_location"
        private const val KEY_CITY_NAME = "city_name"
        private const val KEY_CITY_SUBTITLE = "city_subtitle"
        private const val KEY_CITY_LAT = "city_lat"
        private const val KEY_CITY_LON = "city_lon"
        private const val KEY_CACHED_WEATHER_JSON = "cached_weather_json"
        private const val KEY_CACHED_WEATHER_CITY = "cached_weather_city"
        private const val KEY_CACHED_WEATHER_SUBTITLE = "cached_weather_subtitle"
        private const val KEY_CACHED_WEATHER_TIME = "cached_weather_time"
    }
}
