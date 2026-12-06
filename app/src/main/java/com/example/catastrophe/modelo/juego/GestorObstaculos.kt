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

    /**
     * Formas posibles (tipo, columnas, filas). Su peso de aparición pasa de
     * [pesoInicial] a [pesoFinal] según avanza la dificultad, y no aparecen
     * hasta alcanzar [dificultadMinima].
     */
    private data class Forma(
        val tipo: TipoObstaculo,
        val columnas: Int,
        val filas: Int,
        val pesoInicial: Float,
        val pesoFinal: Float,
        val dificultadMinima: Float = 0f
    ) {
        fun peso(dificultad: Float): Float =
            if (dificultad < dificultadMinima) 0f
            else pesoInicial + (pesoFinal - pesoInicial) * dificultad
    }

    private val formas = listOf(
        Forma(TipoObstaculo.CACTUS, 1, 1, 5f, 1f),
        Forma(TipoObstaculo.CACTUS, 2, 1, 3f, 3f),
        Forma(TipoObstaculo.CACTUS, 1, 2, 2f, 4f),
        Forma(TipoObstaculo.CAJA, 1, 1, 4f, 1f),
        Forma(TipoObstaculo.CAJA, 2, 1, 2f, 3f),
        Forma(TipoObstaculo.CAJA, 1, 2, 2f, 4f),
        Forma(TipoObstaculo.PERRO, 1, 1, 3f, 2f),
        // Obstáculos más grandes que solo aparecen al avanzar.
        Forma(TipoObstaculo.CACTUS, 3, 1, 0f, 3f, dificultadMinima = 0.3f),
        Forma(TipoObstaculo.CAJA, 2, 2, 0f, 3f, dificultadMinima = 0.45f),
        Forma(TipoObstaculo.PERRO, 2, 1, 0f, 3f, dificultadMinima = 0.6f)
    )

    fun reiniciar(distanciaInicial: Float) {
        lista.clear()
        distanciaHastaSiguiente = distanciaInicial
    }

    /**
     * Desplaza los obstáculos [dx] píxeles a la izquierda y genera uno nuevo
     * cuando se ha recorrido la distancia aleatoria pendiente.
     * [dificultad] va de 0 a 1 y endurece la separación y el tipo de obstáculos.
     */
    fun actualizar(
        dx: Float,
        velocidad: Float,
        anchoPantalla: Float,
        sueloY: Float,
        unidad: Float,
        dificultad: Float
    ) {
        lista.forEach { it.mover(dx) }
        lista.removeAll { it.fueraDePantalla() }

        distanciaHastaSiguiente -= dx
        if (distanciaHastaSiguiente <= 0f) {
            val nuevo = crearObstaculo(anchoPantalla, sueloY, unidad, dificultad)
            lista += nuevo
            // La separación se mide en "segundos de recorrido": así siempre da tiempo
            // a aterrizar y volver a saltar, aunque la velocidad aumente.
            // Con la dificultad, los obstáculos llegan más seguidos.
            val minimo = lerp(SEPARACION_MIN_INICIAL, SEPARACION_MIN_FINAL, dificultad)
            val maximo = lerp(SEPARACION_MAX_INICIAL, SEPARACION_MAX_FINAL, dificultad)
            val segundos = minimo + random.nextFloat() * (maximo - minimo)
            distanciaHastaSiguiente = nuevo.ancho + velocidad * segundos
        }
    }

    fun hayColision(hitboxPersonaje: RectF): Boolean =
        lista.any { RectF.intersects(it.hitbox(hitboxTemporal), hitboxPersonaje) }

    private fun crearObstaculo(anchoPantalla: Float, sueloY: Float, unidad: Float, dificultad: Float): Obstaculo {
        val pesoTotal = formas.sumOf { it.peso(dificultad).toDouble() }.toFloat()
        var r = random.nextFloat() * pesoTotal
        val forma = formas.firstOrNull { r -= it.peso(dificultad); r < 0f } ?: formas.first()
        return Obstaculo(forma.tipo, forma.columnas, forma.filas, unidad, anchoPantalla, sueloY)
    }

    private companion object {
        // Separación en segundos de recorrido, al inicio y con dificultad máxima.
        const val SEPARACION_MIN_INICIAL = 0.9f
        const val SEPARACION_MAX_INICIAL = 1.9f
        const val SEPARACION_MIN_FINAL = 0.6f
        const val SEPARACION_MAX_FINAL = 1.05f

        fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
    }
}
