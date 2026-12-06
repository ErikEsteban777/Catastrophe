package com.example.catastrophe.modelo.juego

import android.graphics.RectF
import kotlin.math.min
import kotlin.math.pow

/**
 * Lógica central de una partida: estado, velocidad progresiva, avance,
 * colisiones y puntuación. No dibuja nada; la vista solo lee su estado.
 */
class LogicaJuego(val puntuacion: GestorPuntuacion) {

    enum class Estado { PREPARADO, JUGANDO, GAME_OVER }

    interface Listener {
        fun onPuntuacionCambiada(puntos: Int, record: Int)
        fun onGameOver(puntos: Int, record: Int, nuevoRecord: Boolean)
        /** El personaje acaba de despegar del suelo (para el sonido de salto). */
        fun onSalto() {}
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

    /**
     * Progreso de la dificultad entre 0 (inicio) y 1 (máxima). Crece con la
     * puntuación, más deprisa al principio, y controla la velocidad, la separación
     * entre obstáculos y la aparición de obstáculos más grandes.
     */
    val dificultad: Float
        get() = min(puntuacion.puntos / PUNTOS_DIFICULTAD_MAXIMA, 1f).pow(CURVA_DIFICULTAD)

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
        if (personaje.saltar()) listener?.onSalto() else saltoPendiente = TIEMPO_BUFFER_SALTO
    }

    /** Avanza la simulación [dt] segundos. */
    fun actualizar(dt: Float) {
        if (estado != Estado.JUGANDO) return

        // Dificultad progresiva: la velocidad crece con la puntuación hasta un máximo.
        val nivel = dificultad
        velocidad = alto * (VELOCIDAD_INICIAL + (VELOCIDAD_MAXIMA - VELOCIDAD_INICIAL) * nivel)
        val dx = velocidad * dt
        distanciaRecorrida += dx

        puntuacion.sumarTiempo(dt)
        personaje.actualizar(dt)
        if (saltoPendiente > 0f) {
            saltoPendiente -= dt
            if (personaje.saltar()) {
                saltoPendiente = 0f
                listener?.onSalto()
            }
        }

        gestorObstaculos.actualizar(dx, velocidad, ancho, sueloY, unidadObstaculo, nivel)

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
        const val VELOCIDAD_MAXIMA = 3.0f

        // Puntos a los que se alcanza la dificultad máxima y forma de la curva
        // (< 1: sube deprisa al principio y se suaviza al final).
        const val PUNTOS_DIFICULTAD_MAXIMA = 1500f
        const val CURVA_DIFICULTAD = 0.8f

        // ~9 puntos por segundo al inicio.
        const val PIXELES_POR_PUNTO = 0.1f
        const val TIEMPO_BUFFER_SALTO = 0.12f
    }
}
