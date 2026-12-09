package com.example.prueba.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prueba.core.model.HourlyForecast
import com.example.prueba.core.model.TimeGreetingFormatter

/**
 * Carrusel horizontal reutilizable con el pronóstico de las próximas horas.
 */
@Composable
fun HourlyForecastStrip(
    forecasts: List<HourlyForecast>,
    isDark: Boolean,
    useFahrenheit: Boolean,
    use24HourFormat: Boolean,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(end = 4.dp)
    ) {
        items(forecasts) { item ->
            HourlyForecastPill(
                item = item,
                isDark = isDark,
                useFahrenheit = useFahrenheit,
                use24HourFormat = use24HourFormat
            )
        }
    }
}

@Composable
fun HourlyForecastPill(
    item: HourlyForecast,
    isDark: Boolean,
    useFahrenheit: Boolean,
    use24HourFormat: Boolean,
    modifier: Modifier = Modifier
) {
    val (icon, tint) = weatherIconAndTint(item.condition, isDark)
    val displayTime = remember(item.timeLabel, use24HourFormat) {
        TimeGreetingFormatter.formatHourlyLabel(item.timeLabel, use24HourFormat)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = displayTime,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Icon(
                imageVector = icon,
                contentDescription = item.condition.labelEs,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = TimeGreetingFormatter.formatTemperature(item.temperatureC, useFahrenheit),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
