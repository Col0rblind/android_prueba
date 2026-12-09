package com.example.prueba.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prueba.core.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de gestionar las preferencias persistentes desde el módulo de configuración.
 */
class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            userName = preferencesRepository.settings.value.userName,
            use24HourFormat = preferencesRepository.settings.value.use24HourFormat,
            useFahrenheit = preferencesRepository.settings.value.useFahrenheit,
            usingDeviceLocation = preferencesRepository.settings.value.usingDeviceLocation,
            activeCity = preferencesRepository.settings.value.savedCity
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.settings.collect { settings ->
                _uiState.update { current ->
                    current.copy(
                        userName = settings.userName,
                        use24HourFormat = settings.use24HourFormat,
                        useFahrenheit = settings.useFahrenheit,
                        usingDeviceLocation = settings.usingDeviceLocation,
                        activeCity = settings.savedCity
                    )
                }
            }
        }
    }

    fun updateUserName(name: String) = preferencesRepository.updateUserName(name)

    fun set24HourFormat(enabled: Boolean) = preferencesRepository.set24HourFormat(enabled)

    fun setFahrenheit(enabled: Boolean) = preferencesRepository.setFahrenheit(enabled)

    fun setUsingDeviceLocation(enabled: Boolean) =
        preferencesRepository.setUsingDeviceLocation(enabled)
}

class SettingsViewModelFactory(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(preferencesRepository = preferencesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
