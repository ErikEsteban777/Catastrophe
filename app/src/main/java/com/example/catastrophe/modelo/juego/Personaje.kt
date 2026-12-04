package com.example.catastrophe.modelo.juego

import android.graphics.RectF

/**
 * Personaje principal (el gato). Se mantiene en una posición horizontal fija
 * mientras el escenario se desplaza, lo que da la sensación de que corre hacia la derecha.
 * Solo controla su física vertical: salto y gravedad.
 */
class Personaje {

    var x = 0f
        private set
    var y = 0f
        private set
    var tamano = 0f
        private set
    var enSuelo = true
        private set

    /** Tiempo acumulado corriendo; la vista lo usa para la animación de trote. */
    var tiempoCarrera = 0f
        private set

    private var velocidadY = 0f
    private var sueloY = 0f
    private var gravedad = 0f
    private var impulsoSalto = 0f

    /**
     * Ajusta el personaje a las dimensiones de la pantalla. Todo es proporcional
     * a la altura para que el juego se vea igual en cualquier dispositivo.
     */
    fun configurar(posicionX: Float, sueloY: Float, tamano: Float, altoPantalla: Float) {
        this.x = posicionX
        this.sueloY = sueloY
        this.tamano = tamano
        gravedad = altoPantalla * GRAVEDAD_FACTOR
        impulsoSalto = altoPantalla * IMPULSO_FACTOR
        reiniciar()
    }

    fun reiniciar() {
        y = sueloY - tamano
        velocidadY = 0f
        enSuelo = true
        tiempoCarrera = 0f
    }

    /** Intenta saltar. Devuelve false si ya está en el aire. */
    fun saltar(): Boolean {
        if (!enSuelo) return false
        velocidadY = -impulsoSalto
        enSuelo = false
        return true
    }

    fun actualizar(dt: Float) {
        tiempoCarrera += dt
        if (enSuelo) return

        velocidadY += gravedad * dt
        y += velocidadY * dt

        val yEnSuelo = sueloY - tamano
        if (y >= yEnSuelo) {
            y = yEnSuelo
            velocidadY = 0f
            enSuelo = true
        }
    }

    /** Caja de colisión algo más pequeña que el dibujo para que los choques se sientan justos. */
    fun hitbox(destino: RectF): RectF {
        val margen = tamano * 0.18f
        destino.set(x + margen, y + margen, x + tamano - margen, y + tamano - margen * 0.5f)
        return destino
    }

    private companion object {
        // Con estos valores el salto dura ~0.7 s y alcanza ~38 % de la altura de la pantalla.
        const val GRAVEDAD_FACTOR = 6.2f
        const val IMPULSO_FACTOR = 2.17f
    }
}
