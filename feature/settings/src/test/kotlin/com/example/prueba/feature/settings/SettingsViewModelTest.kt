package com.example.prueba.feature.settings

import com.example.prueba.core.domain.repository.UserPreferencesRepository
import com.example.prueba.core.model.CityLocation
import com.example.prueba.core.model.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun updatingPreferences_reflectsInSettingsUiState() = runTest {
        val prefsRepo = object : UserPreferencesRepository {
            private val _settings = MutableStateFlow(UserSettings())
            override val settings: StateFlow<UserSettings> = _settings
            override fun updateUserName(name: String) {
                _settings.value = _settings.value.copy(userName = name.trim())
            }
            override fun set24HourFormat(enabled: Boolean) {
                _settings.value = _settings.value.copy(use24HourFormat = enabled)
            }
            override fun setFahrenheit(enabled: Boolean) {
                _settings.value = _settings.value.copy(useFahrenheit = enabled)
            }
            override fun setUsingDeviceLocation(useDevice: Boolean) {
                _settings.value = _settings.value.copy(usingDeviceLocation = useDevice)
            }
            override fun saveCity(city: CityLocation) {
                _settings.value = _settings.value.copy(savedCity = city)
            }
        }

        val viewModel = SettingsViewModel(prefsRepo)
        viewModel.updateUserName("  Carolina ")
        viewModel.set24HourFormat(true)
        viewModel.setFahrenheit(true)
        viewModel.setUsingDeviceLocation(false)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Carolina", state.userName)
        assertEquals(true, state.use24HourFormat)
        assertEquals(true, state.useFahrenheit)
        assertEquals(false, state.usingDeviceLocation)
    }
}
