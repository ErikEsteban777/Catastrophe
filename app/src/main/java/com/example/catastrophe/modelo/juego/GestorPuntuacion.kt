package com.example.catastrophe.modelo.juego

import android.content.Context
import androidx.core.content.edit
import com.example.catastrophe.modelo.database.Basedatos

/**
 * Cuenta los puntos y el tiempo de la partida y, al terminar, guarda
 * las estadísticas en la base de datos ([Basedatos]).
 */
class GestorPuntuacion(context: Context) {

    private val bd = Basedatos(context)

    var puntos = 0
        private set
    var record: Int
        private set

    /** Monedas ganadas en la última partida terminada. */
    var monedasGanadas = 0
        private set

    /** Pejecoins que lleva la partida en curso: una por cada 100 puntos. */
    val monedasPartida: Int get() = puntos / PUNTOS_POR_MONEDA

    private var distancia = 0f
    private var tiempoPartida = 0f

    init {
        // Migra el récord que antes se guardaba en SharedPreferences.
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS_ANTIGUAS, Context.MODE_PRIVATE)
        val recordAntiguo = prefs.getInt(CLAVE_RECORD_ANTIGUO, 0)
        if (recordAntiguo > 0) {
            bd.actualizarRecord(recordAntiguo)
            prefs.edit { remove(CLAVE_RECORD_ANTIGUO) }
        }
        record = bd.obtenerEstadisticas().recordMaximo
    }

    fun reiniciar() {
        puntos = 0
        distancia = 0f
        tiempoPartida = 0f
        monedasGanadas = 0
    }

    /** Suma tiempo jugado en la partida actual. */
    fun sumarTiempo(dt: Float) {
        tiempoPartida += dt
    }

    /** Suma distancia recorrida. Devuelve true si la puntuación visible cambió. */
    fun sumarDistancia(dx: Float, pixelesPorPunto: Float): Boolean {
        distancia += dx
        val nuevos = (distancia / pixelesPorPunto).toInt()
        if (nuevos == puntos) return false
        puntos = nuevos
        return true
    }

    /** Guarda la partida en la base de datos. Devuelve true si hay nuevo récord. */
    fun registrarFinDePartida(): Boolean {
        monedasGanadas = monedasPartida
        bd.registrarPartida(puntos, tiempoPartida.toLong(), monedasGanadas)
        if (puntos <= record) return false
        record = puntos
        return true
    }

    private companion object {
        const val PREFS_ANTIGUAS = "catastrophe_juego"
        const val CLAVE_RECORD_ANTIGUO = "record"
        const val PUNTOS_POR_MONEDA = 100
    }
}
