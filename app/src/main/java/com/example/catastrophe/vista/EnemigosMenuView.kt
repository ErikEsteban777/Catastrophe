package com.example.catastrophe.vista

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import com.example.catastrophe.R
import kotlin.math.abs
import kotlin.math.sin

/**
 * Animación decorativa del menú principal: los enemigos del juego
 * (cebolla con pelos y lol) caminan en fila de derecha a izquierda, sin fin.
 * Es solo un dibujo: no recibe toques, así que no estorba a los botones.
 */
class EnemigosMenuView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // Los sprites se cargan una sola vez, igual que en JuegoView.
    private val opcionesSprite = BitmapFactory.Options().apply { inScaled = false }
    private val spriteCebolla: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.cebollaconpelos, opcionesSprite)
    private val spriteLol: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.lol, opcionesSprite)

    // Sin filtrado para que el pixel art se vea nítido.
    private val pinturaSprite = Paint().apply { isFilterBitmap = false }
    private val destino = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w == 0f || h == 0f) return

        // La posición depende solo del reloj: no hace falta guardar estado entre frames.
        val segundos = SystemClock.uptimeMillis() / 1000f
        val separacion = h * SEPARACION
        // Un recorrido completo: cruzar la pantalla más lo que mide la fila entera.
        val periodo = w + separacion * CANTIDAD
        val avance = segundos * h * VELOCIDAD

        for (i in 0 until CANTIDAD) {
            val esCebolla = i % 2 == 0
            val sprite = if (esCebolla) spriteCebolla else spriteLol
            val alto = h * if (esCebolla) ALTO_CEBOLLA else ALTO_LOL
            val ancho = alto * sprite.width / sprite.height

            // Cada enemigo parte de una posición distinta y avanza hacia la izquierda;
            // al salir por la izquierda vuelve a entrar por la derecha.
            val x = modulo(w + i * separacion - avance, periodo) - separacion
            // Pequeño rebote al caminar (cada uno desfasado para que no vayan al unísono).
            val rebote = abs(sin(segundos * 7f + i)) * h * 0.06f

            destino.set(x, h - alto - rebote, x + ancho, h - rebote)
            canvas.drawBitmap(sprite, null, destino, pinturaSprite)
        }

        // Pide el siguiente frame. Si la pantalla no está visible, Android no vuelve
        // a dibujar y la animación se detiene sola hasta que se regrese al menú.
        postInvalidateOnAnimation()
    }

    private fun modulo(valor: Float, periodo: Float): Float {
        val r = valor % periodo
        return if (r < 0f) r + periodo else r
    }

    private companion object {
        const val CANTIDAD = 4            // enemigos en la fila (se alternan cebolla y lol)
        const val SEPARACION = 1.6f       // distancia entre enemigos, en "alturas de la vista"
        const val VELOCIDAD = 1.2f        // alturas de la vista por segundo
        const val ALTO_CEBOLLA = 0.55f    // proporción de la altura de la vista
        const val ALTO_LOL = 0.9f
    }
}
