package com.example.prueba.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.prueba.di.AppContainer
import com.example.prueba.feature.dashboard.DashboardScreen
import com.example.prueba.feature.dashboard.DashboardViewModel
import com.example.prueba.feature.forecast.ForecastDetailScreen
import com.example.prueba.feature.forecast.ForecastDetailViewModel
import com.example.prueba.feature.settings.SettingsScreen
import com.example.prueba.feature.settings.SettingsViewModel

/**
 * Rutas del mapa de navegación de la aplicación.
 */
sealed class AppDestination(val route: String) {
    data object Dashboard : AppDestination("dashboard")
    data object ForecastDetail : AppDestination("forecast_detail")
    data object Settings : AppDestination("settings")
}

/**
 * Grafo de navegación principal que conecta los módulos funcionales de la aplicación.
 */
@Composable
fun AppNavHost(
    container: AppContainer,
    onRequestLocationPermission: () -> Unit,
    onRegisterPermissionCallback: ((Boolean) -> Unit) -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Dashboard.route
    ) {
        composable(AppDestination.Dashboard.route) {
            val viewModel: DashboardViewModel = viewModel(
                factory = container.dashboardViewModelFactory()
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            var hasRequestedInitialPermission by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(viewModel) {
                onRegisterPermissionCallback(viewModel::onLocationPermissionResult)
                if (!hasRequestedInitialPermission &&
                    uiState.usingDeviceLocation &&
                    !uiState.hasLocationPermission
                ) {
                    hasRequestedInitialPermission = true
                    onRequestLocationPermission()
                }
            }

            DashboardScreen(
                state = uiState,
                onRefreshWeather = viewModel::refreshWeather,
                onToggleTimeFormat = viewModel::toggleTimeFormat,
                onToggleTemperatureUnit = viewModel::toggleTemperatureUnit,
                onUpdateUserName = viewModel::updateUserName,
                onSelectCity = viewModel::selectCity,
                onUseDeviceLocation = viewModel::useDeviceLocation,
                onRequestLocationPermission = onRequestLocationPermission,
                onCitySearchQueryChange = viewModel::updateCitySearchQuery,
                onDismissWelcomeChip = viewModel::dismissWelcomeChip,
                onOpenForecastDetail = {
                    navController.navigate(AppDestination.ForecastDetail.route)
                },
                onOpenSettings = {
                    navController.navigate(AppDestination.Settings.route)
                }
            )
        }

        composable(AppDestination.ForecastDetail.route) {
            val viewModel: ForecastDetailViewModel = viewModel(
                factory = container.forecastDetailViewModelFactory()
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ForecastDetailScreen(
                state = uiState,
                onNavigateBack = { navController.popBackStack() },
                onRefresh = viewModel::refreshForecast
            )
        }

        composable(AppDestination.Settings.route) {
            val viewModel: SettingsViewModel = viewModel(
                factory = container.settingsViewModelFactory()
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            SettingsScreen(
                state = uiState,
                onNavigateBack = { navController.popBackStack() },
                onUpdateUserName = viewModel::updateUserName,
                onToggle24HourFormat = viewModel::set24HourFormat,
                onToggleFahrenheit = viewModel::setFahrenheit,
                onToggleDeviceLocation = viewModel::setUsingDeviceLocation
            )
        }
    }
}
