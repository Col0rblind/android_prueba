package com.example.prueba.core.model

/**
 * Preferencias persistentes configuradas por el usuario en la aplicación.
 */
data class UserSettings(
    val userName: String = "",
    val use24HourFormat: Boolean = false,
    val useFahrenheit: Boolean = false,
    val usingDeviceLocation: Boolean = true,
    val savedCity: CityLocation? = null
)
