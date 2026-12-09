package com.example.prueba

import android.app.Application
import com.example.prueba.di.AppContainer

/**
 * Clase Application encargada de inicializar el contenedor global de dependencias.
 */
class PruebaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
