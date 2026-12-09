package com.example.prueba.core.model

/**
 * Representa la franja horaria del día utilizada para adaptar el saludo y la atmósfera visual.
 */
enum class GreetingPeriod {
    MORNING,
    AFTERNOON,
    NIGHT
}

/**
 * Contenido del saludo personalizado que se muestra en la pantalla principal.
 */
data class GreetingContent(
    val period: GreetingPeriod,
    val title: String,
    val subtitle: String
)
