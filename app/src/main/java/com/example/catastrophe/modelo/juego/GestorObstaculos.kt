package com.example.catastrophe.modelo.juego

import android.graphics.RectF
import kotlin.random.Random

/**
 * Crea, mueve y elimina los obstáculos, y comprueba colisiones con el personaje.
 */
class GestorObstaculos(private val random: Random = Random.Default) {

    private val lista = mutableListOf<Obstaculo>()
    val obstaculos: List<Obstaculo> get() = lista

    private var distanciaHastaSiguiente = 0f
    private val hitboxTemporal = RectF()

    /** Formas posibles (tipo, columnas, filas) con su peso de aparición. */
    private data class Forma(val tipo: TipoObstaculo, val columnas: Int, val filas: Int, val peso: Int)

    private val formas = listOf(
        Forma(TipoObstaculo.CACTUS, 1, 1, 5),
        Forma(TipoObstaculo.CACTUS, 2, 1, 3),
        Forma(TipoObstaculo.CACTUS, 1, 2, 2),
        Forma(TipoObstaculo.CAJA, 1, 1, 4),
        Forma(TipoObstaculo.CAJA, 2, 1, 2),
        Forma(TipoObstaculo.CAJA, 1, 2, 2),
        Forma(TipoObstaculo.PERRO, 1, 1, 3)
    )
    private val pesoTotal = formas.sumOf { it.peso }

    fun reiniciar(distanciaInicial: Float) {
        lista.clear()
        distanciaHastaSiguiente = distanciaInicial
    }

    /**
     * Desplaza los obstáculos [dx] píxeles a la izquierda y genera uno nuevo
     * cuando se ha recorrido la distancia aleatoria pendiente.
     */
    fun actualizar(dx: Float, velocidad: Float, anchoPantalla: Float, sueloY: Float, unidad: Float) {
        lista.forEach { it.mover(dx) }
        lista.removeAll { it.fueraDePantalla() }

        distanciaHastaSiguiente -= dx
        if (distanciaHastaSiguiente <= 0f) {
            val nuevo = crearObstaculo(anchoPantalla, sueloY, unidad)
            lista += nuevo
            // La separación se mide en "segundos de recorrido": así siempre da tiempo
            // a aterrizar y volver a saltar, aunque la velocidad aumente.
            val segundos = SEPARACION_MIN + random.nextFloat() * (SEPARACION_MAX - SEPARACION_MIN)
            distanciaHastaSiguiente = nuevo.ancho + velocidad * segundos
        }
    }

    fun hayColision(hitboxPersonaje: RectF): Boolean =
        lista.any { RectF.intersects(it.hitbox(hitboxTemporal), hitboxPersonaje) }

    private fun crearObstaculo(anchoPantalla: Float, sueloY: Float, unidad: Float): Obstaculo {
        var r = random.nextInt(pesoTotal)
        val forma = formas.first { r -= it.peso; r < 0 }
        return Obstaculo(forma.tipo, forma.columnas, forma.filas, unidad, anchoPantalla, sueloY)
    }

    private companion object {
        const val SEPARACION_MIN = 0.9f
        const val SEPARACION_MAX = 1.9f
    }
}
