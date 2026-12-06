package com.example.catastrophe.controlador

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.example.catastrophe.R
import com.example.catastrophe.controlador.pantallas.JuegoActivity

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
        // Los efectos de sonido se preparan una sola vez, al abrir la app.
        EfectosSonido.cargar(this)
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                pantallasVisibles++
                // Sonido de clic en todos los botones de la pantalla que se muestra.
                EfectosSonido.ponerEnBotones(activity.window.decorView)
                // En el juego suena la canción de siempre; en el resto de pantallas, la del menú.
                // Si ya suena la canción correcta, sigue sin reiniciarse.
                val cancion = if (activity is JuegoActivity) R.raw.themesong else R.raw.musica_menu
                MusicaFondo.reproducir(this@CatastropheApp, cancion)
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
