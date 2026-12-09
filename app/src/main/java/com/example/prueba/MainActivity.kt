package com.example.prueba

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.prueba.core.ui.theme.PruebaTheme
import com.example.prueba.navigation.AppNavHost

/**
 * Actividad principal que hospeda el grafo de navegación Compose y permisos del sistema.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PruebaApplication).container

        setContent {
            PruebaTheme {
                var permissionResultCallback by remember {
                    mutableStateOf<((Boolean) -> Unit)?>(null)
                }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    permissionResultCallback?.invoke(granted)
                }

                val launchLocationPermission = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    )
                }

                AppNavHost(
                    container = container,
                    onRequestLocationPermission = launchLocationPermission,
                    onRegisterPermissionCallback = { callback ->
                        permissionResultCallback = callback
                    }
                )
            }
        }
    }
}
