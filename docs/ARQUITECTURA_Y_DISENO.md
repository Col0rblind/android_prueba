# Arquitectura, Diagramas y Mapa de Navegación

## 1. Requerimientos del sistema

### Requerimientos funcionales
* **RF-01 Saludo contextual:** Mostrar un saludo dinámico según la hora del día (mañana, tarde, noche) personalizado con el nombre del usuario.
* **RF-02 Reloj en tiempo real:** Visualizar hora actual con segundos en vivo, fecha en español y conmutador entre formato `12 h` y `24 h`.
* **RF-03 Consulta meteorológica:** Obtener temperatura actual, sensación térmica, humedad, velocidad del viento, mínima/máxima diaria y pronóstico horario desde un servicio remoto.
* **RF-04 Geolocalización y búsqueda de ciudades:** Detectar la ciudad mediante GPS/Geocoder del dispositivo (con manejo de permisos en tiempo de ejecución) o permitir buscar y seleccionar ciudades manualmente.
* **RF-05 Conversión de unidades y caché offline:** Alternar entre `°C` y `°F`, persistir preferencias localmente y mostrar el último pronóstico guardado cuando no hay conexión.
* **RF-06 Detalle y recomendaciones:** Mostrar vista detallada por horas con sugerencias prácticas según las condiciones climáticas.
* **RF-07 Configuración centralizada:** Permitir editar nombre, preferencias de formato/unidad, modo de ubicación y visualizar endpoints de datos activos.

### Requerimientos no funcionales
* **RNF-01 Plataforma:** Android SDK mínimo `24` (Android 7.0) y objetivo `37`.
* **RNF-02 Usabilidad:** Diseño adaptativo Material 3 con tema claro/oscuro, color dinámico y gradientes atmosféricos.
* **RNF-03 Mantenibilidad:** Separación modular por capas y cobertura con pruebas unitarias por módulo.
* **RNF-04 Seguridad y resiliencia:** Comunicación HTTPS, tiempos de espera (`10 s`) y degradación elegante ante errores de red.

---

## 2. Metodología de desarrollo de software

Se adopta un enfoque **Ágil iterativo-incremental (basado en Scrum)** organizado por módulos funcionales:
1. **Planeación y diseño modular:** Definición de requerimientos, arquitectura por capas y contratos de dominio.
2. **Construcción incremental:** Implementación de módulos base (`:core:*`) seguida de módulos de características (`:feature:*`) e integración en `:app`.
3. **Verificación continua:** Pruebas unitarias automatizadas con JUnit 4 y `kotlinx-coroutines-test` en cada módulo.
4. **Control de versiones con Git:** Uso de ramas por funcionalidad (`feature/*`), commits atómicos descriptivos e integración sobre la rama principal (`main`).

---

## 3. Librerías, frameworks y patrones de diseño

### Frameworks y librerías principales
* **Lenguaje:** Kotlin `2.2.10` + Kotlin Coroutines `1.9.0` (`StateFlow`, `viewModelScope`).
* **Capa de presentación:** Jetpack Compose (BOM `2026.02.01`), Material 3, Material Icons Extended, Lifecycle Runtime/ViewModel Compose (`2.11.1`), Navigation Compose (`2.8.9`).
* **Pruebas:** JUnit `4.13.2`, `kotlinx-coroutines-test`, `org.json` para validación de parsers en JVM.

### Patrones de diseño aplicados
* **MVVM (Model-View-ViewModel):** Separación entre pantallas `@Composable` sin estado de negocio y `ViewModel` que expone `StateFlow<UiState>`.
* **Repository Pattern + Inversión de Dependencias:** `:core:domain` define interfaces (`WeatherRepository`, `UserPreferencesRepository`, `LocationRepository`) implementadas en `:core:data`.
* **Use Case / Interactor:** Clases de propósito único (`GetWeatherForCityUseCase`, `SearchCitiesUseCase`, `ResolveActiveCityUseCase`).
* **Factory Pattern:** `DashboardViewModelFactory`, `ForecastDetailViewModelFactory` y `SettingsViewModelFactory`.
* **Manual Dependency Injection Container:** `AppContainer` centraliza la creación y ciclo de vida de fuentes de datos, repositorios y casos de uso.
* **State Pattern:** `WeatherUiState` (`Loading`, `Success`, `Error`) mediante `sealed interface`.
* **Mapper / DTO:** `WeatherJsonParser` transforma respuestas JSON externas en modelos de dominio puros.

---

## 4. Diagrama de componentes y capas

```mermaid
flowchart TB
    subgraph Presentacion["Capa de Presentación (UI + ViewModel)"]
        APP[":app (MainActivity / AppNavHost / AppContainer)"]
        FD[":feature:dashboard"]
        FF[":feature:forecast"]
        FS[":feature:settings"]
        UI[":core:ui (Componentes y Tema M3)"]
    end

    subgraph Dominio["Capa de Dominio (Reglas y Contratos)"]
        DOM[":core:domain (UseCases + Interfaces Repository)"]
        MOD[":core:model (Entidades, Formatter, WeatherAdvisor)"]
    end

    subgraph Datos["Capa de Datos y Servidores"]
        DAT[":core:data (Remote, Local, Location, Repositories)"]
        API[("Open-Meteo REST APIs")]
        PREFS[("SharedPreferences")]
        GPS[("Android LocationManager & Geocoder")]
    end

    APP --> FD
    APP --> FF
    APP --> FS
    APP --> UI
    APP --> DAT
    APP --> DOM

    FD --> UI
    FD --> DOM
    FD --> MOD
    FF --> UI
    FF --> DOM
    FF --> MOD
    FS --> UI
    FS --> DOM
    FS --> MOD

    UI --> MOD
    DOM --> MOD
    DAT --> DOM
    DAT --> MOD
    DAT --> API
    DAT --> PREFS
    DAT --> GPS
```

---

## 5. Diagrama de paquetes

```mermaid
flowchart LR
    root["com.example.prueba"]
    root --> di["di (AppContainer)"]
    root --> nav["navigation (AppDestination, AppNavHost)"]
    root --> coreModel["core.model (GreetingModels, WeatherModels, TimeModels, UserSettings, WeatherAdvisor)"]
    root --> coreDomain["core.domain"]
    coreDomain --> domRepo["repository (WeatherRepository, UserPreferencesRepository, LocationRepository)"]
    coreDomain --> domUc["usecase (GetWeatherForCity, SearchCities, ResolveActiveCity)"]
    root --> coreData["core.data"]
    coreData --> dataRemote["remote (WeatherApiConfig, WeatherJsonParser, WeatherRemoteDataSource)"]
    coreData --> dataLocal["local (UserPreferencesDataSource)"]
    coreData --> dataLoc["location (LocationDataSource)"]
    coreData --> dataRepo["repository (DefaultWeather, DefaultUserPreferences, DefaultLocation)"]
    root --> coreUi["core.ui"]
    coreUi --> uiTheme["theme (Color, Type, Theme)"]
    coreUi --> uiComp["components (GreetingHeader, ClockCard, WeatherMetricTile, HourlyForecastStrip)"]
    root --> featDash["feature.dashboard"]
    root --> featFore["feature.forecast"]
    root --> featSet["feature.settings"]
```

---

## 6. Diagrama de clases (núcleo del sistema)

```mermaid
classDiagram
    class WeatherRepository {
        <<interface>>
        +defaultCity: CityLocation
        +popularCities: List~CityLocation~
        +fetchWeather(city: CityLocation) Result~WeatherInfo~
        +searchCities(query: String) Result~List~CityLocation~~
        +loadCachedWeather() WeatherInfo?
    }

    class UserPreferencesRepository {
        <<interface>>
        +settings: StateFlow~UserSettings~
        +updateUserName(name: String)
        +set24HourFormat(enabled: Boolean)
        +setFahrenheit(enabled: Boolean)
        +setUsingDeviceLocation(useDevice: Boolean)
        +saveCity(city: CityLocation)
    }

    class LocationRepository {
        <<interface>>
        +hasLocationPermission() Boolean
        +getCurrentCityOrNull() CityLocation?
    }

    class DefaultWeatherRepository {
        -remoteDataSource: WeatherRemoteDataSource
        -preferencesDataSource: UserPreferencesDataSource
        +fetchWeather(city: CityLocation) Result~WeatherInfo~
        +searchCities(query: String) Result~List~CityLocation~~
        +loadCachedWeather() WeatherInfo?
    }

    class DashboardViewModel {
        +uiState: StateFlow~DashboardUiState~
        +refreshWeather()
        +selectCity(city: CityLocation)
        +toggleTimeFormat()
        +toggleTemperatureUnit()
        +updateCitySearchQuery(query: String)
    }

    class ForecastDetailViewModel {
        +uiState: StateFlow~ForecastDetailUiState~
        +refreshForecast()
    }

    class SettingsViewModel {
        +uiState: StateFlow~SettingsUiState~
        +updateUserName(name: String)
        +set24HourFormat(enabled: Boolean)
        +setFahrenheit(enabled: Boolean)
        +setUsingDeviceLocation(enabled: Boolean)
    }

    class WeatherInfo {
        +cityName: String
        +temperatureC: Double
        +condition: WeatherCondition
        +hourlyForecasts: List~HourlyForecast~
    }

    WeatherRepository <|.. DefaultWeatherRepository
    DashboardViewModel --> WeatherRepository
    DashboardViewModel --> UserPreferencesRepository
    DashboardViewModel --> LocationRepository
    ForecastDetailViewModel --> WeatherRepository
    ForecastDetailViewModel --> UserPreferencesRepository
    SettingsViewModel --> UserPreferencesRepository
    DefaultWeatherRepository ..> WeatherInfo
```

---

## 7. Mapa de navegación de la aplicación

```mermaid
flowchart LR
    D["Dashboard (Inicio: dashboard)"]
    F["ForecastDetail (Pronóstico: forecast_detail)"]
    S["Settings (Configuración: settings)"]
    D1["Diálogo: Editar Nombre"]
    D2["Diálogo: Selector y Búsqueda de Ciudad"]

    D -->|"Botón 'Ver detalle'"| F
    F -->|"Botón Volver"| D
    D -->|"Ícono Configuración"| S
    S -->|"Botón Volver"| D
    D -->|"Ícono Editar"| D1
    D -->|"Tarjeta Ubicación"| D2
```
