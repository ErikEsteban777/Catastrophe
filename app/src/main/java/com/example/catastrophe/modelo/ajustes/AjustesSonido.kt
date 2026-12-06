package com.example.catastrophe.modelo.ajustes

import android.content.Context
import androidx.core.content.edit

/**
 * Guarda los ajustes de sonido (0 a 100) en SharedPreferences.
 * Se usa SharedPreferences y no la base de datos porque son solo
 * unos pocos valores sueltos (clave = valor), sin tablas ni historial.
 */
class AjustesSonido(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    var musica: Int
        get() = prefs.getInt(CLAVE_MUSICA, MUSICA_POR_DEFECTO)
        set(valor) = prefs.edit { putInt(CLAVE_MUSICA, valor.coerceIn(0, 100)) }

    /** Volumen de los efectos de sonido del juego (salto, monedas, choque...). */
    var efectos: Int
        get() = prefs.getInt(CLAVE_EFECTOS, EFECTOS_POR_DEFECTO)
        set(valor) = prefs.edit { putInt(CLAVE_EFECTOS, valor.coerceIn(0, 100)) }

    /** Volumen general: multiplica a la música y a los efectos. */
    var volumen: Int
        get() = prefs.getInt(CLAVE_VOLUMEN, VOLUMEN_POR_DEFECTO)
        set(valor) = prefs.edit { putInt(CLAVE_VOLUMEN, valor.coerceIn(0, 100)) }

    /** Volumen real de la música (0.0 a 1.0) = Música x Volumen general. */
    fun volumenMusica(): Float = (musica / 100f) * (volumen / 100f)

    /** Volumen real de los efectos (0.0 a 1.0) = Efectos x Volumen general. */
    fun volumenEfectos(): Float = (efectos / 100f) * (volumen / 100f)

    private companion object {
        const val ARCHIVO = "catastrophe_ajustes"
        const val CLAVE_MUSICA = "musica"
        const val CLAVE_EFECTOS = "efectos"
        const val CLAVE_VOLUMEN = "volumen"
        const val MUSICA_POR_DEFECTO = 60
        const val EFECTOS_POR_DEFECTO = 75
        const val VOLUMEN_POR_DEFECTO = 100
    }
}
