package com.example.prueba.core.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.prueba.core.model.CityLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Fuente de datos de geolocalización del dispositivo.
 */
interface LocationDataSource {
    fun hasLocationPermission(): Boolean

    suspend fun getCurrentCityOrNull(): CityLocation?
}

/**
 * Implementación nativa mediante LocationManager y Geocoder de Android.
 */
class AndroidLocationDataSource(private val context: Context) : LocationDataSource {

    override fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentCityOrNull(): CityLocation? {
        if (!hasLocationPermission()) return null

        val location = withContext(Dispatchers.Main) {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext null

            val lastKnown = getBestLastKnownLocation(manager)
            if (lastKnown != null) return@withContext lastKnown

            val provider = when {
                manager.isProviderEnabled(LocationManager.FUSED_PROVIDER) &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> LocationManager.FUSED_PROVIDER
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                else -> null
            } ?: return@withContext null

            withTimeoutOrNull(6_000L) {
                requestSingleLocation(manager, provider)
            }
        } ?: return null

        return reverseGeocode(location.latitude, location.longitude)
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(manager: LocationManager): Location? {
        val providers = manager.getProviders(true)
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                bestLocation = loc
            }
        }
        return bestLocation
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        manager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
                manager.getCurrentLocation(
                    provider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            cont.invokeOnCancellation {
                runCatching { manager.removeUpdates(listener) }
            }
            runCatching {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    private suspend fun reverseGeocode(latitude: Double, longitude: Double): CityLocation {
        val fallback = CityLocation(
            name = "Tu ubicación",
            subtitle = String.format(Locale.US, "%.2f, %.2f", latitude, longitude),
            latitude = latitude,
            longitude = longitude
        )

        if (!Geocoder.isPresent()) return fallback

        val geocoder = Geocoder(context, Locale.forLanguageTag("es-ES"))
        val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3_000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }.getOrNull()
            }
        }

        if (address == null) return fallback
        val cityName = address.locality
            ?: address.subAdminArea
            ?: address.adminArea
            ?: "Tu ubicación"
        val subtitle = listOfNotNull(address.adminArea, address.countryName)
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != cityName }
            .distinct()
            .joinToString(", ")

        return CityLocation(
            name = cityName,
            subtitle = subtitle,
            latitude = latitude,
            longitude = longitude
        )
    }
}
