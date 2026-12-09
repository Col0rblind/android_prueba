package com.example.prueba.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TimeGreetingFormatterTest {

    @Test
    fun greetingPeriod_returnsExpectedPeriodForHour() {
        assertEquals(GreetingPeriod.MORNING, TimeGreetingFormatter.greetingPeriodForHour(5))
        assertEquals(GreetingPeriod.MORNING, TimeGreetingFormatter.greetingPeriodForHour(11))
        assertEquals(GreetingPeriod.AFTERNOON, TimeGreetingFormatter.greetingPeriodForHour(12))
        assertEquals(GreetingPeriod.AFTERNOON, TimeGreetingFormatter.greetingPeriodForHour(18))
        assertEquals(GreetingPeriod.NIGHT, TimeGreetingFormatter.greetingPeriodForHour(19))
        assertEquals(GreetingPeriod.NIGHT, TimeGreetingFormatter.greetingPeriodForHour(2))
    }

    @Test
    fun buildGreeting_includesUserNameWhenProvided() {
        val withName = TimeGreetingFormatter.buildGreeting(hourOfDay = 9, userName = "  Lucía ")
        assertEquals("¡Buenos días, Lucía!", withName.title)

        val withoutName = TimeGreetingFormatter.buildGreeting(hourOfDay = 21, userName = "")
        assertEquals("¡Buenas noches!", withoutName.title)
    }

    @Test
    fun formatTemperature_convertsCelsiusAndFahrenheit() {
        assertEquals("20°", TimeGreetingFormatter.formatTemperature(20.2, useFahrenheit = false))
        assertEquals("68°", TimeGreetingFormatter.formatTemperature(20.0, useFahrenheit = true))
        assertEquals("32°", TimeGreetingFormatter.formatTemperature(0.0, useFahrenheit = true))
    }

    @Test
    fun formatTimeParts_supports12hAnd24hFormats() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 7, 16, 5, 9)
        }
        val parts24 = TimeGreetingFormatter.formatTimeParts(cal.timeInMillis, use24HourFormat = true)
        assertEquals("16:05", parts24.mainTime)
        assertEquals("09", parts24.seconds)
        assertEquals("", parts24.amPm)
        assertTrue(parts24.formattedDate.contains("2026"))

        val parts12 = TimeGreetingFormatter.formatTimeParts(cal.timeInMillis, use24HourFormat = false)
        assertEquals("4:05", parts12.mainTime)
        assertEquals("PM", parts12.amPm)
    }

    @Test
    fun formatHourlyLabel_convertsTo12HourAndKeeps24Hour() {
        assertEquals("17:00", TimeGreetingFormatter.formatHourlyLabel("17:00", use24HourFormat = true))
        assertEquals("5 p.m.", TimeGreetingFormatter.formatHourlyLabel("17:00", use24HourFormat = false))
        assertEquals("12 a.m.", TimeGreetingFormatter.formatHourlyLabel("00:00", use24HourFormat = false))
    }

    @Test
    fun wmoCode_mapsToExpectedSpanishConditions() {
        assertEquals(WeatherCondition.CLEAR_DAY, WeatherCondition.fromWmoCode(0, isDay = true))
        assertEquals(WeatherCondition.CLEAR_NIGHT, WeatherCondition.fromWmoCode(0, isDay = false))
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromWmoCode(63, isDay = true))
        assertEquals(WeatherCondition.THUNDERSTORM, WeatherCondition.fromWmoCode(95, isDay = true))
        assertEquals(WeatherCondition.SNOW, WeatherCondition.fromWmoCode(71, isDay = true))
    }
}
