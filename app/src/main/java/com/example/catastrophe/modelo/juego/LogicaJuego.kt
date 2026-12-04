package com.example.catastrophe.modelo.juego

import android.graphics.RectF
import kotlin.math.min

/**
 * Lógica central de una partida: estado, velocidad progresiva, avance,
 * colisiones y puntuación. No dibuja nada; la vista solo lee su estado.
 */
class LogicaJuego(val puntuacion: GestorPuntuacion) {

    enum class Estado { PREPARADO, JUGANDO, GAME_OVER }

    interface Listener {
        fun onPuntuacionCambiada(puntos: Int, record: Int)
        fun onGameOver(puntos: Int, record: Int, nuevoRecord: Boolean)
    }

    val personaje = Personaje()
    val gestorObstaculos = GestorObstaculos()
    var listener: Listener? = null

    var estado = Estado.PREPARADO
        private set

    var ancho = 0f
        private set
    var alto = 0f
        private set
    var sueloY = 0f
        private set
    var unidadObstaculo = 0f
        private set

    /** Velocidad actual del escenario en píxeles por segundo. */
    var velocidad = 0f
        private set

    /** Distancia total recorrida; la vista la usa para desplazar fondo y suelo. */
    var distanciaRecorrida = 0f
        private set

    private val hitboxPersonaje = RectF()
    private var saltoPendiente = 0f

    val dimensionesListas: Boolean get() = ancho > 0f && alto > 0f

    /** Calcula posiciones y tamaños proporcionales a la pantalla (horizontal). */
    fun configurarDimensiones(anchoPantalla: Float, altoPantalla: Float) {
        ancho = anchoPantalla
        alto = altoPantalla
        sueloY = altoPantalla * SUELO_FACTOR
        val tamanoPersonaje = altoPantalla * PERSONAJE_FACTOR
        unidadObstaculo = tamanoPersonaje * 0.75f
        personaje.configurar(anchoPantalla * 0.12f, sueloY, tamanoPersonaje, altoPantalla)
    }

    fun iniciarPartida() {
        puntuacion.reiniciar()
        personaje.reiniciar()
        gestorObstaculos.reiniciar(ancho * 0.6f)
        velocidad = alto * VELOCIDAD_INICIAL
        saltoPendiente = 0f
        estado = Estado.JUGANDO
        listener?.onPuntuacionCambiada(puntuacion.puntos, puntuacion.record)
    }

    fun saltar() {
        if (estado != Estado.JUGANDO) return
        // Si se toca justo antes de aterrizar, el salto se guarda unos instantes.
        if (!personaje.saltar()) saltoPendiente = TIEMPO_BUFFER_SALTO
    }

    /** Avanza la simulación [dt] segundos. */
    fun actualizar(dt: Float) {
        if (estado != Estado.JUGANDO) return

        // Dificultad progresiva: la velocidad crece con la puntuación hasta un máximo.
        velocidad = alto * min(VELOCIDAD_INICIAL + puntuacion.puntos * INCREMENTO_POR_PUNTO, VELOCIDAD_MAXIMA)
        val dx = velocidad * dt
        distanciaRecorrida += dx

        puntuacion.sumarTiempo(dt)
        personaje.actualizar(dt)
        if (saltoPendiente > 0f) {
            saltoPendiente -= dt
            if (personaje.saltar()) saltoPendiente = 0f
        }

        gestorObstaculos.actualizar(dx, velocidad, ancho, sueloY, unidadObstaculo)

        if (puntuacion.sumarDistancia(dx, alto * PIXELES_POR_PUNTO)) {
            listener?.onPuntuacionCambiada(puntuacion.puntos, puntuacion.record)
        }

        if (gestorObstaculos.hayColision(personaje.hitbox(hitboxPersonaje))) {
            terminarPartida()
        }
    }

    private fun terminarPartida() {
        estado = Estado.GAME_OVER
        val nuevoRecord = puntuacion.registrarFinDePartida()
        listener?.onGameOver(puntuacion.puntos, puntuacion.record, nuevoRecord)
    }

    private companion object {
        const val SUELO_FACTOR = 0.82f
        const val PERSONAJE_FACTOR = 0.16f

        // Velocidades expresadas en "alturas de pantalla por segundo".
        const val VELOCIDAD_INICIAL = 0.9f
        const val VELOCIDAD_MAXIMA = 2.4f
        const val INCREMENTO_POR_PUNTO = 0.0012f

        // ~9 puntos por segundo al inicio.
        const val PIXELES_POR_PUNTO = 0.1f
        const val TIEMPO_BUFFER_SALTO = 0.12f
    }
}
