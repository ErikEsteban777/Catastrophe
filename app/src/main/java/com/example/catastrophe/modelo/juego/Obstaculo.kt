package com.example.catastrophe.modelo.juego

import android.graphics.RectF

/** Tipos de obstáculo disponibles. Cada uno se dibuja con su emoji. */
enum class TipoObstaculo(val emoji: String) {
    CACTUS("🌵"),
    CAJA("📦"),
    PERRO("🐶")
}

/**
 * Un obstáculo sobre el suelo. Está formado por una cuadrícula de
 * [columnas] x [filas] bloques del mismo tipo (p. ej. dos cajas apiladas).
 */
class Obstaculo(
    val tipo: TipoObstaculo,
    val columnas: Int,
    val filas: Int,
    val unidad: Float,
    var x: Float,
    sueloY: Float
) {
    val ancho = columnas * unidad
    val alto = filas * unidad
    val y = sueloY - alto

    fun mover(dx: Float) {
        x -= dx
    }

    fun fueraDePantalla(): Boolean = x + ancho < 0f

    fun hitbox(destino: RectF): RectF {
        val margen = unidad * 0.14f
        destino.set(x + margen, y + margen, x + ancho - margen, y + alto)
        return destino
    }
}
