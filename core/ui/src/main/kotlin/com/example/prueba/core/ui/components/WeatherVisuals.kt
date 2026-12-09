package com.example.prueba.core.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.prueba.core.model.GreetingPeriod
import com.example.prueba.core.model.WeatherCondition

/**
 * Asocia cada condición climática con un ícono vectorial y color adaptativo según el tema.
 */
fun weatherIconAndTint(
    condition: WeatherCondition,
    isDark: Boolean
): Pair<ImageVector, Color> = when (condition) {
    WeatherCondition.CLEAR_DAY -> Icons.Rounded.WbSunny to
        if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
    WeatherCondition.CLEAR_NIGHT -> Icons.Rounded.NightsStay to
        if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA)
    WeatherCondition.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy to
        if (isDark) Color(0xFF38BDF8) else Color(0xFF0369A1)
    WeatherCondition.CLOUDY -> Icons.Rounded.Cloud to
        if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    WeatherCondition.FOG -> Icons.Rounded.Cloud to
        if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
    WeatherCondition.DRIZZLE -> Icons.Rounded.Grain to
        if (isDark) Color(0xFF38BDF8) else Color(0xFF0369A1)
    WeatherCondition.RAIN -> Icons.Rounded.WaterDrop to
        if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
    WeatherCondition.SNOW -> Icons.Rounded.AcUnit to
        if (isDark) Color(0xFF22D3EE) else Color(0xFF0E7490)
    WeatherCondition.THUNDERSTORM -> Icons.Rounded.Thunderstorm to
        if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA)
    WeatherCondition.UNKNOWN -> Icons.Rounded.WbCloudy to
        if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
}

/**
 * Gradiente atmosférico de fondo adaptado al momento del día y al modo claro/oscuro.
 */
fun atmosphereGradient(period: GreetingPeriod, isDark: Boolean): Brush {
    val colors = when (period) {
        GreetingPeriod.MORNING -> if (isDark) {
            listOf(Color(0xFF1E2235), Color(0xFF12151F))
        } else {
            listOf(Color(0xFFFFF3DB), Color(0xFFEBF4FF), Color(0xFFF7FAFF))
        }
        GreetingPeriod.AFTERNOON -> if (isDark) {
            listOf(Color(0xFF13243A), Color(0xFF0F141D))
        } else {
            listOf(Color(0xFFDCEEFF), Color(0xFFF0F6FF), Color(0xFFFAFAFC))
        }
        GreetingPeriod.NIGHT -> if (isDark) {
            listOf(Color(0xFF141830), Color(0xFF0B0E17))
        } else {
            listOf(Color(0xFFE6EAFA), Color(0xFFF3F5FC), Color(0xFFFAFAFD))
        }
    }
    return Brush.verticalGradient(colors = colors)
}
