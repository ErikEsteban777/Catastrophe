package com.example.catastrophe.controlador

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.example.catastrophe.R
import com.example.catastrophe.modelo.ajustes.AjustesSonido

/**
 * Música de fondo de toda la app. Es un "object" (una sola instancia) para que
 * la canción no se reinicie al cambiar de pantalla: todas las Activities usan
 * el mismo reproductor.
 *
 * Hay una canción para los menús y otra para el juego; [CatastropheApp] elige
 * cuál pedir según la pantalla que se muestra.
 */
object MusicaFondo {

    private var reproductor: MediaPlayer? = null
    @RawRes private var cancionActual = 0

    /** Empieza (o continúa) la canción indicada, en bucle. */
    fun reproducir(context: Context, @RawRes cancion: Int = R.raw.themesong) {
        if (reproductor == null || cancion != cancionActual) {
            liberar()
            // applicationContext: el reproductor vive más que cualquier pantalla.
            reproductor = MediaPlayer.create(context.applicationContext, cancion)?.apply {
                isLooping = true
            }
            // El volumen sale de lo que el jugador guardó en Ajustes.
            aplicarVolumen(AjustesSonido(context).volumenMusica())
            cancionActual = cancion
        }
        reproductor?.let { if (!it.isPlaying) it.start() }
    }

    /** Cambia el volumen al momento (0.0 = silencio, 1.0 = máximo). Se usa desde Ajustes. */
    fun aplicarVolumen(volumen: Float) {
        reproductor?.setVolume(volumen, volumen)
    }

    /** Pausa la canción (se queda en el mismo punto para continuar después). */
    fun pausar() {
        reproductor?.let { if (it.isPlaying) it.pause() }
    }

    /** Suelta el reproductor y su memoria. */
    fun liberar() {
        reproductor?.release()
        reproductor = null
        cancionActual = 0
    }
}
