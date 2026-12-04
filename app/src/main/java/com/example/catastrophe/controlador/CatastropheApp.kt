package com.example.catastrophe.controlador

import android.app.Activity
import android.app.Application
import android.os.Bundle

/**
 * Clase Application: Android la crea una sola vez, antes que cualquier pantalla.
 * Aquí se vigila si la app está visible para controlar la música de fondo:
 *  - cuando se muestra la primera pantalla, la música suena;
 *  - cuando ya no hay ninguna pantalla visible (la app pasó a segundo plano), se pausa.
 * Se registra en AndroidManifest.xml con android:name=".controlador.CatastropheApp".
 */
class CatastropheApp : Application() {

    /** Cuántas pantallas están visibles ahora mismo. */
    private var pantallasVisibles = 0

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                pantallasVisibles++
                if (pantallasVisibles == 1) MusicaFondo.reproducir(this@CatastropheApp)
            }

            override fun onActivityStopped(activity: Activity) {
                pantallasVisibles--
                // Al cambiar de pantalla, la nueva se inicia antes de que la vieja se detenga,
                // así que el contador solo llega a 0 cuando la app se va a segundo plano.
                if (pantallasVisibles == 0) MusicaFondo.pausar()
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
