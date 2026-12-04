package com.example.catastrophe.modelo.juego

import android.content.Context
import androidx.core.content.edit

/**
 * Cuenta los puntos de la partida según la distancia recorrida y
 * guarda el récord de forma persistente (SharedPreferences).
 */
class GestorPuntuacion(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NOMBRE, Context.MODE_PRIVATE)

    var puntos = 0
        private set
    var record = prefs.getInt(CLAVE_RECORD, 0)
        private set

    private var distancia = 0f

    fun reiniciar() {
        puntos = 0
        distancia = 0f
    }

    /** Suma distancia recorrida. Devuelve true si la puntuación visible cambió. */
    fun sumarDistancia(dx: Float, pixelesPorPunto: Float): Boolean {
        distancia += dx
        val nuevos = (distancia / pixelesPorPunto).toInt()
        if (nuevos == puntos) return false
        puntos = nuevos
        return true
    }

    /** Guarda el récord si se superó. Devuelve true si hay nuevo récord. */
    fun registrarFinDePartida(): Boolean {
        if (puntos <= record) return false
        record = puntos
        prefs.edit { putInt(CLAVE_RECORD, record) }
        return true
    }

    private companion object {
        const val PREFS_NOMBRE = "catastrophe_juego"
        const val CLAVE_RECORD = "record"
    }
}
