package com.example.prueba.feature.dashboard

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.HourlyForecast
import com.example.prueba.core.model.TimeGreetingFormatter
import com.example.prueba.core.model.WeatherCondition
import com.example.prueba.core.model.WeatherInfo
import com.example.prueba.core.model.WeatherUiState
import com.example.prueba.core.ui.components.ClockCard
import com.example.prueba.core.ui.components.EntranceSection
import com.example.prueba.core.ui.components.GreetingHeader
import com.example.prueba.core.ui.components.HourlyForecastStrip
import com.example.prueba.core.ui.components.WeatherMetricTile
import com.example.prueba.core.ui.components.atmosphereGradient
import com.example.prueba.core.ui.components.weatherIconAndTint
import com.example.prueba.core.ui.theme.PruebaTheme
import java.util.Calendar
import kotlin.math.roundToInt

/**
 * Pantalla principal del módulo Dashboard con saludo, reloj y resumen del clima.
 */
@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onRefreshWeather: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onToggleTemperatureUnit: () -> Unit,
    onUpdateUserName: (String) -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onCitySearchQueryChange: (String) -> Unit,
    onDismissWelcomeChip: () -> Unit,
    onOpenForecastDetail: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNameDialog by rememberSaveable { mutableStateOf(false) }
    var showCityDialog by rememberSaveable { mutableStateOf(false) }

    DashboardContent(
        state = state,
        onRefreshWeather = onRefreshWeather,
        onToggleTimeFormat = onToggleTimeFormat,
        onToggleTemperatureUnit = onToggleTemperatureUnit,
        onEditNameClick = { showNameDialog = true },
        onLocationClick = { showCityDialog = true },
        onRequestLocationPermission = onRequestLocationPermission,
        onDismissWelcomeChip = onDismissWelcomeChip,
        onOpenForecastDetail = onOpenForecastDetail,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    )

    if (showNameDialog) {
        EditNameDialog(
            currentName = state.userName,
            onDismiss = { showNameDialog = false },
            onSave = { newName ->
                onUpdateUserName(newName)
                showNameDialog = false
            }
        )
    }

    if (showCityDialog) {
        CityPickerDialog(
            popularCities = state.popularCities,
            searchQuery = state.citySearchQuery,
            searchResults = state.citySearchResults,
            isSearching = state.isSearchingCities,
            searchError = state.citySearchError,
            hasLocationPermission = state.hasLocationPermission,
            onQueryChange = onCitySearchQueryChange,
            onSelectCity = { city ->
                onSelectCity(city)
                showCityDialog = false
            },
            onUseDeviceLocation = {
                if (state.hasLocationPermission) {
                    onUseDeviceLocation()
                } else {
                    onRequestLocationPermission()
                }
                showCityDialog = false
            },
            onDismiss = {
                onCitySearchQueryChange("")
                showCityDialog = false
            }
        )
    }
}

@Composable
fun DashboardContent(
    state: DashboardUiState,
    onRefreshWeather: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onToggleTemperatureUnit: () -> Unit,
    onEditNameClick: () -> Unit,
    onLocationClick: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onDismissWelcomeChip: () -> Unit,
    onOpenForecastDetail: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val backgroundBrush = remember(state.greeting.period, isDark) {
        atmosphereGradient(state.greeting.period, isDark)
    }
    val isPreview = LocalInspectionMode.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EntranceSection(isPreview = isPreview, delayMillis = 0, fromTop = true) {
                GreetingHeader(
                    greeting = state.greeting,
                    showWelcomeChip = state.showWelcomeChip,
                    isDark = isDark,
                    onEditNameClick = onEditNameClick,
                    onOpenSettingsClick = onOpenSettings,
                    onDismissWelcomeChip = onDismissWelcomeChip
                )
            }

            EntranceSection(isPreview = isPreview, delayMillis = 80, fromTop = false) {
                ClockCard(
                    timeParts = state.timeParts,
                    use24HourFormat = state.use24HourFormat,
                    onToggleTimeFormat = onToggleTimeFormat
                )
            }

            EntranceSection(isPreview = isPreview, delayMillis = 150, fromTop = false) {
                WeatherCard(
                    state = state,
                    isDark = isDark,
                    onRefreshWeather = onRefreshWeather,
                    onToggleTemperatureUnit = onToggleTemperatureUnit,
                    onLocationClick = onLocationClick,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onOpenForecastDetail = onOpenForecastDetail
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun WeatherCard(
    state: DashboardUiState,
    isDark: Boolean,
    onRefreshWeather: () -> Unit,
    onToggleTemperatureUnit: () -> Unit,
    onLocationClick: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenForecastDetail: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        tonalElevation = 3.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onLocationClick,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Cambiar ciudad",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.activeCity.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (state.activeCity.subtitle.isNotEmpty()) {
                                Text(
                                    text = state.activeCity.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onToggleTemperatureUnit,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = if (state.useFahrenheit) "°F" else "°C",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    val isRefreshing = (state.weatherState as? WeatherUiState.Success)?.isRefreshing == true
                    IconButton(
                        onClick = onRefreshWeather,
                        enabled = !isRefreshing && state.weatherState !is WeatherUiState.Loading
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Actualizar clima",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!state.hasLocationPermission && state.usingDeviceLocation) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Activa tu ubicación para ver el clima local",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = onRequestLocationPermission) {
                            Text("Permitir")
                        }
                    }
                }
            }

            when (val weatherState = state.weatherState) {
                WeatherUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Consultando el clima...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is WeatherUiState.Success -> {
                    WeatherDetailsBody(
                        weather = weatherState.weather,
                        isDark = isDark,
                        useFahrenheit = state.useFahrenheit,
                        use24HourFormat = state.use24HourFormat,
                        statusNote = if (weatherState.weather.isCached) {
                            "Mostrando datos guardados"
                        } else {
                            "Actualizado a las ${
                                TimeGreetingFormatter.formatUpdatedTime(
                                    weatherState.weather.updatedAtMillis,
                                    state.use24HourFormat
                                )
                            }"
                        },
                        onOpenForecastDetail = onOpenForecastDetail
                    )
                }

                is WeatherUiState.Error -> {
                    val cachedWeather = weatherState.cachedWeather
                    if (cachedWeather != null) {
                        WeatherDetailsBody(
                            weather = cachedWeather,
                            isDark = isDark,
                            useFahrenheit = state.useFahrenheit,
                            use24HourFormat = state.use24HourFormat,
                            statusNote = "Sin conexión · Datos guardados",
                            onOpenForecastDetail = onOpenForecastDetail
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = weatherState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilledTonalButton(onClick = onRefreshWeather) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherDetailsBody(
    weather: WeatherInfo,
    isDark: Boolean,
    useFahrenheit: Boolean,
    use24HourFormat: Boolean,
    statusNote: String,
    onOpenForecastDetail: () -> Unit
) {
    val (conditionIcon, conditionColor) = weatherIconAndTint(weather.condition, isDark)

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = TimeGreetingFormatter.formatTemperature(weather.temperatureC, useFahrenheit),
                    style = TextStyle(
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = weather.condition.labelEs,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Máx ${
                        TimeGreetingFormatter.formatTemperature(weather.maxTempC, useFahrenheit)
                    } · Mín ${
                        TimeGreetingFormatter.formatTemperature(weather.minTempC, useFahrenheit)
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(conditionColor.copy(alpha = if (isDark) 0.22f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = conditionIcon,
                    contentDescription = weather.condition.labelEs,
                    tint = conditionColor,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WeatherMetricTile(
                icon = Icons.Rounded.DeviceThermostat,
                label = "Sensación",
                value = TimeGreetingFormatter.formatTemperature(weather.feelsLikeC, useFahrenheit),
                modifier = Modifier.weight(1f)
            )
            WeatherMetricTile(
                icon = Icons.Rounded.WaterDrop,
                label = "Humedad",
                value = "${weather.humidityPercent}%",
                modifier = Modifier.weight(1f)
            )
            WeatherMetricTile(
                icon = Icons.Rounded.Air,
                label = "Viento",
                value = "${weather.windSpeedKmh.roundToInt()} km/h",
                modifier = Modifier.weight(1f)
            )
        }

        if (weather.hourlyForecasts.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Próximas horas",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HourlyForecastStrip(
                    forecasts = weather.hourlyForecasts,
                    isDark = isDark,
                    useFahrenheit = useFahrenheit,
                    use24HourFormat = use24HourFormat
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = statusNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onOpenForecastDetail) {
                Text("Ver detalle")
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EditNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var nameInput by rememberSaveable(currentName) { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Cómo te llamas?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Usaremos tu nombre para saludarte cada vez que abras la app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    placeholder = { Text("Tu nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nameInput) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun CityPickerDialog(
    popularCities: List<CityLocation>,
    searchQuery: String,
    searchResults: List<CityLocation>,
    isSearching: Boolean,
    searchError: String?,
    hasLocationPermission: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onDismiss: () -> Unit
) {
    val displayedCities = if (searchQuery.trim().length >= 2) {
        searchResults
    } else {
        popularCities
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elegir ciudad") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    placeholder = { Text("Buscar ciudad...") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onUseDeviceLocation)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Column {
                            Text(
                                text = "Usar ubicación actual",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (hasLocationPermission) {
                                    "Detectar automáticamente"
                                } else {
                                    "Solicitar permiso de ubicación"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                when {
                    isSearching -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    searchError != null && searchQuery.trim().length >= 2 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = searchError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        ) {
                            items(displayedCities) { city ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectCity(city) }
                                        .padding(vertical = 10.dp, horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (city.subtitle.isNotEmpty()) {
                                        Text(
                                            text = city.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Preview(name = "Tarde Despejada (Claro)", showSystemUi = true)
@Composable
private fun DashboardAfternoonPreview() {
    val sampleState = previewSampleState(
        hour = 16,
        userName = "Daniel",
        condition = WeatherCondition.PARTLY_CLOUDY,
        isDay = true
    )
    PruebaTheme(darkTheme = false) {
        DashboardContent(
            state = sampleState,
            onRefreshWeather = {},
            onToggleTimeFormat = {},
            onToggleTemperatureUnit = {},
            onEditNameClick = {},
            onLocationClick = {},
            onRequestLocationPermission = {},
            onDismissWelcomeChip = {},
            onOpenForecastDetail = {},
            onOpenSettings = {}
        )
    }
}

@Preview(
    name = "Noche con Lluvia (Oscuro)",
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DashboardNightPreview() {
    val sampleState = previewSampleState(
        hour = 21,
        userName = "Sofía",
        condition = WeatherCondition.RAIN,
        isDay = false
    )
    PruebaTheme(darkTheme = true) {
        DashboardContent(
            state = sampleState,
            onRefreshWeather = {},
            onToggleTimeFormat = {},
            onToggleTemperatureUnit = {},
            onEditNameClick = {},
            onLocationClick = {},
            onRequestLocationPermission = {},
            onDismissWelcomeChip = {},
            onOpenForecastDetail = {},
            onOpenSettings = {}
        )
    }
}

private fun previewSampleState(
    hour: Int,
    userName: String,
    condition: WeatherCondition,
    isDay: Boolean
): DashboardUiState {
    val cal = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 7, hour, 29, 40)
    }
    val defaultCity = CityLocation("Ciudad de México", "México", 19.4326, -99.1332)
    val timeParts = TimeGreetingFormatter.formatTimeParts(cal.timeInMillis, use24HourFormat = false)
    val greeting = TimeGreetingFormatter.buildGreeting(hour, userName)
    val weather = WeatherInfo(
        cityName = defaultCity.name,
        regionOrCountry = defaultCity.subtitle,
        latitude = defaultCity.latitude,
        longitude = defaultCity.longitude,
        temperatureC = 22.4,
        feelsLikeC = 21.8,
        humidityPercent = 48,
        windSpeedKmh = 14.0,
        minTempC = 12.0,
        maxTempC = 24.5,
        isDay = isDay,
        condition = condition,
        hourlyForecasts = listOf(
            HourlyForecast("17:00", 21.0, WeatherCondition.PARTLY_CLOUDY),
            HourlyForecast("18:00", 19.0, WeatherCondition.CLOUDY),
            HourlyForecast("19:00", 17.0, WeatherCondition.CLEAR_NIGHT),
            HourlyForecast("20:00", 16.0, WeatherCondition.CLEAR_NIGHT),
            HourlyForecast("21:00", 15.0, WeatherCondition.CLEAR_NIGHT)
        ),
        updatedAtMillis = cal.timeInMillis
    )
    return DashboardUiState(
        timeParts = timeParts,
        greeting = greeting,
        userName = userName,
        use24HourFormat = false,
        useFahrenheit = false,
        weatherState = WeatherUiState.Success(weather = weather),
        activeCity = defaultCity,
        popularCities = listOf(defaultCity),
        usingDeviceLocation = false,
        hasLocationPermission = true,
        showWelcomeChip = true
    )
}
