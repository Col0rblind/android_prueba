package com.example.prueba.core.model

/**
 * Recomendación contextual generada a partir de las condiciones climáticas actuales.
 */
data class WeatherAdvice(
    val title: String,
    val description: String
)

/**
 * Motor de reglas de dominio para emitir sugerencias prácticas al usuario según el clima.
 */
object WeatherAdvisor {
    fun buildAdvice(weather: WeatherInfo): List<WeatherAdvice> {
        val list = mutableListOf<WeatherAdvice>()

        when (weather.condition) {
            WeatherCondition.RAIN,
            WeatherCondition.DRIZZLE,
            WeatherCondition.THUNDERSTORM -> list.add(
                WeatherAdvice(
                    title = "Lleva protección contra la lluvia",
                    description = "Se registran precipitaciones o tormenta; conviene cargar paraguas o impermeable."
                )
            )
            WeatherCondition.CLEAR_DAY -> if (weather.temperatureC >= 24.0) {
                list.add(
                    WeatherAdvice(
                        title = "Protégete del sol",
                        description = "Cielo despejado y temperatura cálida. Usa bloqueador solar e hidrátate."
                    )
                )
            }
            WeatherCondition.FOG -> list.add(
                WeatherAdvice(
                    title = "Precaución por visibilidad reducida",
                    description = "Hay presencia de niebla en la zona; conduce con luces bajas y distancia segura."
                )
            )
            WeatherCondition.SNOW -> list.add(
                WeatherAdvice(
                    title = "Abrígate para bajas temperaturas",
                    description = "Condiciones de nieve; utiliza ropa térmica y calzado antideslizante."
                )
            )
            else -> Unit
        }

        when {
            weather.temperatureC <= 12.0 -> list.add(
                WeatherAdvice(
                    title = "Ambiente frío",
                    description = "La temperatura actual es baja; se recomienda llevar chaqueta o suéter."
                )
            )
            weather.temperatureC >= 29.0 -> list.add(
                WeatherAdvice(
                    title = "Calor intenso",
                    description = "Mantente hidratado y evita exposición prolongada al sol en horas pico."
                )
            )
            else -> list.add(
                WeatherAdvice(
                    title = "Temperatura agradable",
                    description = "Condiciones térmicas moderadas ideales para actividades al aire libre."
                )
            )
        }

        if (weather.windSpeedKmh >= 30.0) {
            list.add(
                WeatherAdvice(
                    title = "Viento fuerte",
                    description = "Ráfagas de ${weather.windSpeedKmh.toInt()} km/h; asegúrate de sujetar objetos ligeros."
                )
            )
        }

        if (weather.humidityPercent >= 80) {
            list.add(
                WeatherAdvice(
                    title = "Humedad elevada",
                    description = "Humedad relativa del ${weather.humidityPercent}%; la sensación térmica puede variar."
                )
            )
        }

        return list
    }
}
