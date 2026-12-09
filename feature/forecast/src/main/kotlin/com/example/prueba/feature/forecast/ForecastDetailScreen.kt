package com.example.prueba.feature.forecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prueba.core.model.HourlyForecast
import com.example.prueba.core.model.TimeGreetingFormatter
import com.example.prueba.core.model.WeatherAdvice
import com.example.prueba.core.model.WeatherInfo
import com.example.prueba.core.model.WeatherUiState
import com.example.prueba.core.ui.components.WeatherMetricTile
import com.example.prueba.core.ui.components.weatherIconAndTint
import kotlin.math.roundToInt

/**
 * Pantalla de detalle extendido del pronóstico por horas y recomendaciones del clima.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastDetailScreen(
    state: ForecastDetailUiState,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Pronóstico detallado",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = state.activeCity.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val ws = state.weatherState) {
            WeatherUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is WeatherUiState.Success -> {
                ForecastDetailBody(
                    weather = ws.weather,
                    recommendations = state.recommendations,
                    isDark = isDark,
                    useFahrenheit = state.useFahrenheit,
                    use24HourFormat = state.use24HourFormat,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is WeatherUiState.Error -> {
                val cached = ws.cachedWeather
                if (cached != null) {
                    ForecastDetailBody(
                        weather = cached,
                        recommendations = state.recommendations,
                        isDark = isDark,
                        useFahrenheit = state.useFahrenheit,
                        use24HourFormat = state.use24HourFormat,
                        modifier = Modifier.padding(innerPadding)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = ws.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilledTonalButton(onClick = onRefresh) {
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
private fun ForecastDetailBody(
    weather: WeatherInfo,
    recommendations: List<WeatherAdvice>,
    isDark: Boolean,
    useFahrenheit: Boolean,
    use24HourFormat: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${weather.cityName} · ${weather.condition.labelEs}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Actual: ${
                            TimeGreetingFormatter.formatTemperature(weather.temperatureC, useFahrenheit)
                        } · Máx ${
                            TimeGreetingFormatter.formatTemperature(weather.maxTempC, useFahrenheit)
                        } · Mín ${
                            TimeGreetingFormatter.formatTemperature(weather.minTempC, useFahrenheit)
                        }",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                }
            }
        }

        if (recommendations.isNotEmpty()) {
            item {
                Text(
                    text = "Recomendaciones",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(recommendations) { advice ->
                AdviceCard(advice = advice)
            }
        }

        item {
            Text(
                text = "Evolución por hora",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(weather.hourlyForecasts) { item ->
            HourlyDetailRow(
                item = item,
                isDark = isDark,
                useFahrenheit = useFahrenheit,
                use24HourFormat = use24HourFormat
            )
        }
    }
}

@Composable
private fun AdviceCard(advice: WeatherAdvice) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.TipsAndUpdates,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = advice.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = advice.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HourlyDetailRow(
    item: HourlyForecast,
    isDark: Boolean,
    useFahrenheit: Boolean,
    use24HourFormat: Boolean
) {
    val (icon, tint) = weatherIconAndTint(item.condition, isDark)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.condition.labelEs,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = TimeGreetingFormatter.formatHourlyLabel(item.timeLabel, use24HourFormat),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = item.condition.labelEs,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = TimeGreetingFormatter.formatTemperature(item.temperatureC, useFahrenheit),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
