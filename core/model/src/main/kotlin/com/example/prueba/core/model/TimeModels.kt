package com.example.prueba.core.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Componentes desglosados de la hora y fecha actual para su renderizado en el reloj digital.
 */
data class TimeDisplayParts(
    val mainTime: String,
    val seconds: String,
    val amPm: String,
    val formattedDate: String,
    val hourOfDay: Int
)

/**
 * Formateador centralizado de hora, fecha, saludos y unidades de temperatura.
 */
object TimeGreetingFormatter {
    private val spanishLocale = Locale.forLanguageTag("es-ES")

    fun greetingPeriodForHour(hourOfDay: Int): GreetingPeriod = when (hourOfDay) {
        in 5..11 -> GreetingPeriod.MORNING
        in 12..18 -> GreetingPeriod.AFTERNOON
        else -> GreetingPeriod.NIGHT
    }

    fun buildGreeting(hourOfDay: Int, userName: String): GreetingContent {
        val period = greetingPeriodForHour(hourOfDay)
        val cleanName = userName.trim()
        val baseGreeting = when (period) {
            GreetingPeriod.MORNING -> "¡Buenos días"
            GreetingPeriod.AFTERNOON -> "¡Buenas tardes"
            GreetingPeriod.NIGHT -> "¡Buenas noches"
        }
        val title = if (cleanName.isNotEmpty()) {
            "$baseGreeting, $cleanName!"
        } else {
            "$baseGreeting!"
        }
        val subtitle = when (period) {
            GreetingPeriod.MORNING -> "Qué gusto saludarte. Que tengas un gran inicio de día."
            GreetingPeriod.AFTERNOON -> "¡Bienvenido! Aquí tienes la hora y el clima actual."
            GreetingPeriod.NIGHT -> "Bienvenido de vuelta. Descansa y revisa cómo sigue el clima."
        }
        return GreetingContent(period = period, title = title, subtitle = subtitle)
    }

    fun formatTimeParts(timeMillis: Long, use24HourFormat: Boolean): TimeDisplayParts {
        val date = Date(timeMillis)
        val calendar = Calendar.getInstance().apply { time = date }
        val hourOfDay = calendar.get(Calendar.HOUR_OF_DAY)
        val mainPattern = if (use24HourFormat) "HH:mm" else "h:mm"
        val mainTime = SimpleDateFormat(mainPattern, spanishLocale).format(date)
        val seconds = SimpleDateFormat("ss", spanishLocale).format(date)
        val amPm = if (use24HourFormat) {
            ""
        } else {
            if (hourOfDay < 12) "AM" else "PM"
        }
        val rawDate = SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", spanishLocale).format(date)
        val formattedDate = rawDate.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(spanishLocale) else ch.toString()
        }
        return TimeDisplayParts(
            mainTime = mainTime,
            seconds = seconds,
            amPm = amPm,
            formattedDate = formattedDate,
            hourOfDay = hourOfDay
        )
    }

    fun formatUpdatedTime(timeMillis: Long, use24HourFormat: Boolean): String {
        val pattern = if (use24HourFormat) "HH:mm" else "h:mm a"
        return SimpleDateFormat(pattern, spanishLocale).format(Date(timeMillis))
    }

    fun formatTemperature(tempC: Double, useFahrenheit: Boolean): String {
        val value = if (useFahrenheit) {
            (tempC * 9.0 / 5.0) + 32.0
        } else {
            tempC
        }
        return "${value.roundToInt()}°"
    }

    /**
     * Convierte una etiqueta horaria de 24 horas (ej. "17:00") al formato seleccionado.
     */
    fun formatHourlyLabel(hour24: String, use24HourFormat: Boolean): String {
        if (use24HourFormat) return hour24
        val parts = hour24.split(":")
        val hour = parts.firstOrNull()?.toIntOrNull() ?: return hour24
        val suffix = if (hour < 12) "a.m." else "p.m."
        val hour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "$hour12 $suffix"
    }
}
