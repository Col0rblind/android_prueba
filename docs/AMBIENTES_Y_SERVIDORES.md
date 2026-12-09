# Configuración de Servidores, Acceso a Datos y Ambientes

## 1. Configuración de servidores y acceso a datos

### Servicios remotos (Open-Meteo REST APIs)
La configuración de red se centraliza en `WeatherApiConfig` (`:core:data`):

* **Servidor de pronóstico:** `https://api.open-meteo.com/v1/forecast`
  * Parámetros: `latitude`, `longitude`, `current` (`temperature_2m`, `relative_humidity_2m`, `apparent_temperature`, `is_day`, `weather_code`, `wind_speed_10m`), `hourly` (`temperature_2m`, `weather_code`, `is_day`), `daily` (`temperature_2m_max`, `temperature_2m_min`), `timezone=auto`, `forecast_days=2`.
* **Servidor de geocodificación:** `https://geocoding-api.open-meteo.com/v1/search`
  * Parámetros: `name` (codificado UTF-8), `count=8`, `language=es`, `format=json`.
* **Timeouts HTTP:** `CONNECT_TIMEOUT_MS = 10_000` ms y `READ_TIMEOUT_MS = 10_000` ms sobre `HttpURLConnection`.
* **Parseo:** `WeatherJsonParser` convierte las respuestas JSON a objetos `WeatherInfo`, `HourlyForecast` y `CityLocation`.

### Persistencia local y caché offline
Implementada en `SharedPrefsUserPreferencesDataSource` sobre `SharedPreferences` (`hora_clima_prefs`):
* Almacena nombre del usuario, formato horario (`use_24h_format`), unidad térmica (`use_fahrenheit`), modo de ubicación (`use_device_location`), última ciudad seleccionada y el payload JSON cacheado (`cached_weather_json`) con marca temporal (`cached_weather_time`).
* Expone un `StateFlow<UserSettings>` que mantiene sincronizados los módulos `:feature:dashboard`, `:feature:forecast` y `:feature:settings`.

### Permisos y ubicación del dispositivo
Declarados en `app/src/main/AndroidManifest.xml`:
* `android.permission.INTERNET` y `android.permission.ACCESS_NETWORK_STATE`
* `android.permission.ACCESS_COARSE_LOCATION` y `android.permission.ACCESS_FINE_LOCATION`
* `AndroidLocationDataSource` utiliza `LocationManager` (`FUSED_PROVIDER` / `NETWORK_PROVIDER` / `GPS_PROVIDER`) y `Geocoder` para geocodificación inversa.

---

## 2. Ambiente de desarrollo

| Componente | Versión / Ruta configurada |
| :--- | :--- |
| **Sistema Operativo** | Windows 10 / 11 (x64) |
| **IDEs** | Android Studio + Visual Studio Code |
| **Extensiones VS Code** | `jetbrains.kotlin-server`, `adelphes.android-dev-ext`, `redhat.vscode-xml`, `vscjava.vscode-gradle`, `vscjava.vscode-java-pack` |
| **JDK** | Java 21 LTS / OpenJDK 25 (Android Studio JBR); bytecode target `JavaVersion.VERSION_11` |
| **Gradle / AGP** | Gradle `9.9.3` / Android Gradle Plugin `9.5.3` / Kotlin `2.2.10` |
| **Android SDK** | `C:\Users\d_o_o\AppData\Local\Android\Sdk` (`platforms/android-37.0`, `build-tools/36.0.0`, `adb 37.0.3`) |
| **Configuración Windows** | `android.overridePathCheck=true` en `gradle.properties` (necesario cuando la ruta local contiene caracteres acentuados como `EJECUCIÓN`) |

### Flujo de compilación y despliegue local

```powershell
# Sincronizar y compilar la app de depuración
.\gradlew.bat assembleDebug

# Verificar dispositivos o emuladores conectados
adb devices

# Instalar APK generado en el dispositivo/emulador
.\gradlew.bat installDebug
```

---

## 3. Ambiente de pruebas

### Pruebas unitarias (JVM / Host local)
No requieren emulador ni red externa; usan repositorios simulados (*Fakes*), `StandardTestDispatcher` para corrutinas y payloads JSON controlados:

* **`:core:model`:** `TimeGreetingFormatterTest`, `WeatherAdvisorTest`
* **`:core:domain`:** `DomainUseCasesTest`
* **`:core:data`:** `WeatherDataModuleTest`
* **`:feature:dashboard`:** `DashboardViewModelTest`
* **`:feature:forecast`:** `ForecastDetailViewModelTest`
* **`:feature:settings`:** `SettingsViewModelTest`
* **`:app`:** `AppNavigationTest`, `ExampleUnitTest`

Ejecución completa de pruebas unitarias:
```powershell
.\gradlew.bat :core:model:test :core:domain:test :core:data:testDebugUnitTest :feature:dashboard:testDebugUnitTest :feature:forecast:testDebugUnitTest :feature:settings:testDebugUnitTest :app:testDebugUnitTest --console=plain
```

### Pruebas instrumentadas (Emulador o dispositivo Android)
* Ubicadas en `app/src/androidTest/java/com/example/prueba/ExampleInstrumentedTest.kt` (`AndroidJUnit4` + Espresso + Compose UI Test).
* Ejecución con dispositivo/emulador activo:
```powershell
.\gradlew.bat connectedDebugAndroidTest
```
