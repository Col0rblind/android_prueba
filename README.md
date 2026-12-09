# Hora y Clima — Proyecto Android Modular (`GA8-220501096-AA2-EV02`)

Aplicación móvil nativa para Android desarrollada en **Kotlin** con **Jetpack Compose** y **Material 3**, estructurada bajo **Clean Architecture + MVVM** en módulos Gradle independientes y reutilizables.

## Módulos del proyecto

| Módulo | Tipo | Capa | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `:core:model` | Kotlin JVM | Dominio (Modelos) | Entidades de dominio (`WeatherInfo`, `CityLocation`, `UserSettings`, `GreetingContent`), formateadores y reglas de recomendación (`WeatherAdvisor`). |
| `:core:domain` | Kotlin JVM | Dominio (Lógica) | Contratos de repositorio (`WeatherRepository`, `UserPreferencesRepository`, `LocationRepository`) y casos de uso (`GetWeatherForCityUseCase`, `SearchCitiesUseCase`, `ResolveActiveCityUseCase`). |
| `:core:data` | Android Library | Datos y Red | Consumo REST de Open-Meteo (`OpenMeteoRemoteDataSource`, `WeatherApiConfig`), parseo JSON (`WeatherJsonParser`), persistencia local (`SharedPrefsUserPreferencesDataSource`), GPS (`AndroidLocationDataSource`) e implementaciones de repositorio. |
| `:core:ui` | Android Library | Presentación compartida | Tema Material 3 (`PruebaTheme`) y componentes Compose reutilizables (`GreetingHeader`, `ClockCard`, `WeatherMetricTile`, `HourlyForecastStrip`, `EntranceSection`). |
| `:feature:dashboard` | Android Library | Presentación (Feature) | Pantalla principal con saludo contextual, reloj digital 12h/24h, clima actual, selector de ciudad y búsqueda remota. |
| `:feature:forecast` | Android Library | Presentación (Feature) | Detalle extendido del pronóstico por horas y recomendaciones dinámicas según temperatura, lluvia, viento y humedad. |
| `:feature:settings` | Android Library | Presentación (Feature) | Configuración de nombre, formato horario, unidad térmica (°C/°F), ubicación automática e información de endpoints de datos. |
| `:app` | Android Application | Ensamblador | `PruebaApplication`, contenedor DI manual (`AppContainer`), `MainActivity` y grafo de navegación Compose (`AppNavHost`). |

## Documentación técnica

* [Arquitectura, diagramas y mapa de navegación](docs/ARQUITECTURA_Y_DISENO.md)
* [Servidores, acceso a datos y ambientes de desarrollo y pruebas](docs/AMBIENTES_Y_SERVIDORES.md)

## Comandos principales

```powershell
# Compilar APK de depuración
.\gradlew.bat assembleDebug

# Ejecutar todas las pruebas unitarias de todos los módulos
.\gradlew.bat testDebugUnitTest test --console=plain
```
