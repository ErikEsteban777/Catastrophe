package com.example.catastrophe.vista

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import androidx.annotation.DrawableRes
import com.example.catastrophe.R
import com.example.catastrophe.modelo.juego.LogicaJuego
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Vista que dibuja la partida (cielo, colinas, suelo, gato y obstáculos),
 * ejecuta el bucle de juego sincronizado con la pantalla y recibe los toques para saltar.
 */
class JuegoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs), Choreographer.FrameCallback {

    var logica: LogicaJuego? = null

    private var corriendo = false
    private var ultimoFrameNanos = 0L

    private val pinturaCielo = Paint().apply { color = Color.parseColor("#72C6F5") }
    private val pinturaColina = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8BD45E") }
    private val pinturaColinaLejana = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#A9E08A") }
    private val pinturaPasto = Paint().apply { color = Color.parseColor("#55A928") }
    private val pinturaTierra = Paint().apply { color = Color.parseColor("#8B5A2B") }
    private val pinturaFranja = Paint().apply { color = Color.parseColor("#3F8A1C") }
    private val pinturaEmoji = Paint(Paint.ANTI_ALIAS_FLAG)

    // Sprites de pixel art: se cargan una sola vez (no en cada frame).
    // inScaled = false evita que Android los reescale según la densidad de pantalla.
    private val opcionesSprite = BitmapFactory.Options().apply { inScaled = false }
    // El gato es "var" porque cambia según el personaje que el jugador seleccionó.
    private var spriteGato: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.cat, opcionesSprite)
    private val spriteCebolla: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.cebollaconpelos, opcionesSprite)
    private val spriteLol: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.lol, opcionesSprite)

    // Sin filtrado: al agrandar el pixel art los píxeles se mantienen nítidos (no borrosos).
    private val pinturaSprite = Paint().apply { isFilterBitmap = false }

    private val rectTemporal = RectF()
    private val rectSprite = RectF()
    private val limitesTexto = Rect()
    private val medidasEmoji = HashMap<String, Rect>()

    /** Cambia el dibujo del jugador por el sprite del personaje seleccionado. */
    fun usarSpritePersonaje(@DrawableRes sprite: Int) {
        spriteGato = BitmapFactory.decodeResource(resources, sprite, opcionesSprite)
        invalidate()
    }

    // ---------- Ciclo de vida (llamado desde la Activity) ----------

    fun reanudar() {
        if (corriendo) return
        corriendo = true
        ultimoFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun pausar() {
        corriendo = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    fun reiniciarPartida() {
        val juego = logica ?: return
        if (juego.dimensionesListas) juego.iniciarPartida()
        reanudar()
    }

    override fun onDetachedFromWindow() {
        pausar()
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val juego = logica ?: return
        if (w == 0 || h == 0) return
        juego.configurarDimensiones(w.toFloat(), h.toFloat())
        // La partida empieza en cuanto la pantalla tiene tamaño.
        if (juego.estado != LogicaJuego.Estado.GAME_OVER) juego.iniciarPartida()
    }

    // ---------- Bucle de juego ----------

    override fun doFrame(frameTimeNanos: Long) {
        if (!corriendo) return
        val juego = logica
        if (juego != null && ultimoFrameNanos != 0L) {
            // Se limita dt para evitar saltos bruscos tras una pausa o un frame lento.
            val dt = min((frameTimeNanos - ultimoFrameNanos) / 1_000_000_000f, 0.05f)
            juego.actualizar(dt)
        }
        ultimoFrameNanos = frameTimeNanos
        invalidate()

        if (juego?.estado == LogicaJuego.Estado.GAME_OVER) {
            corriendo = false // Se queda congelado el último frame.
        } else {
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    // ---------- Entrada ----------

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            logica?.saltar()
            return true
        }
        return super.onTouchEvent(event)
    }

    // ---------- Dibujo ----------

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val juego = logica ?: return
        if (!juego.dimensionesListas) return

        dibujarFondo(canvas, juego)
        dibujarSuelo(canvas, juego)
        dibujarObstaculos(canvas, juego)
        dibujarPersonaje(canvas, juego)
    }

    private fun dibujarFondo(canvas: Canvas, juego: LogicaJuego) {
        val w = juego.ancho
        val h = juego.alto
        val d = juego.distanciaRecorrida
        canvas.drawRect(0f, 0f, w, juego.sueloY, pinturaCielo)

        // Sol fijo y nubes con paralaje lento.
        val tamSol = h * 0.16f
        rectTemporal.set(w * 0.82f, h * 0.06f, w * 0.82f + tamSol, h * 0.06f + tamSol)
        dibujarEmoji(canvas, "☀️", rectTemporal)

        val tamNube = h * 0.13f
        val periodoNubes = w + tamNube
        for (i in 0 until 3) {
            val base = w * (0.15f + i * 0.33f)
            val x = modulo(base - d * 0.08f, periodoNubes) - tamNube
            val y = h * (0.08f + (i % 2) * 0.1f)
            rectTemporal.set(x, y, x + tamNube * 1.4f, y + tamNube)
            dibujarEmoji(canvas, "☁️", rectTemporal)
        }

        // Dos capas de colinas con distinta velocidad para dar profundidad.
        dibujarColinas(canvas, juego, pinturaColinaLejana, h * 0.28f, w * 0.55f, 0.15f)
        dibujarColinas(canvas, juego, pinturaColina, h * 0.18f, w * 0.38f, 0.35f)
    }

    private fun dibujarColinas(
        canvas: Canvas, juego: LogicaJuego, pintura: Paint,
        radio: Float, periodo: Float, factorParalaje: Float
    ) {
        val desplazamiento = modulo(juego.distanciaRecorrida * factorParalaje, periodo)
        var x = -desplazamiento
        while (x < juego.ancho + periodo) {
            canvas.drawCircle(x, juego.sueloY + radio * 0.35f, radio, pintura)
            x += periodo
        }
    }

    private fun dibujarSuelo(canvas: Canvas, juego: LogicaJuego) {
        val w = juego.ancho
        val suelo = juego.sueloY
        val grosorPasto = juego.alto * 0.04f
        canvas.drawRect(0f, suelo, w, suelo + grosorPasto, pinturaPasto)
        canvas.drawRect(0f, suelo + grosorPasto, w, juego.alto, pinturaTierra)

        // Franjas que se desplazan a la velocidad del juego: sensación de carrera.
        val periodo = juego.unidadObstaculo * 1.6f
        val anchoFranja = periodo * 0.45f
        var x = -modulo(juego.distanciaRecorrida, periodo)
        while (x < w) {
            canvas.drawRect(x, suelo + grosorPasto * 0.45f, x + anchoFranja, suelo + grosorPasto, pinturaFranja)
            x += periodo
        }
    }

    private fun dibujarObstaculos(canvas: Canvas, juego: LogicaJuego) {
        for (o in juego.gestorObstaculos.obstaculos) {
            if (o.x > juego.ancho) continue
            for (c in 0 until o.columnas) {
                val left = o.x + c * o.unidad
                if (o.filas > 1) {
                    // Obstáculo alto: un solo "lol" que ocupa toda la altura de la columna.
                    rectTemporal.set(left, o.y, left + o.unidad, o.y + o.alto)
                    dibujarSprite(canvas, spriteLol, rectTemporal)
                } else {
                    // Obstáculo bajo: una "cebolla con pelos" por cada bloque.
                    rectTemporal.set(left, o.y, left + o.unidad, o.y + o.unidad)
                    dibujarSprite(canvas, spriteCebolla, rectTemporal)
                }
            }
        }
    }

    private fun dibujarPersonaje(canvas: Canvas, juego: LogicaJuego) {
        val p = juego.personaje
        val gameOver = juego.estado == LogicaJuego.Estado.GAME_OVER
        // Pequeño rebote al correr por el suelo.
        val rebote = if (p.enSuelo && !gameOver) abs(sin(p.tiempoCarrera * 14f)) * p.tamano * 0.06f else 0f
        rectTemporal.set(p.x, p.y - rebote, p.x + p.tamano, p.y + p.tamano - rebote)
        dibujarSprite(canvas, spriteGato, rectTemporal)
    }

    /**
     * Dibuja [sprite] con la misma altura que [destino], conservando su proporción,
     * centrado horizontalmente. Así el dibujo coincide con la caja de colisión.
     */
    private fun dibujarSprite(canvas: Canvas, sprite: Bitmap, destino: RectF) {
        val ancho = destino.height() * sprite.width / sprite.height
        val left = destino.centerX() - ancho / 2f
        rectSprite.set(left, destino.top, left + ancho, destino.bottom)
        canvas.drawBitmap(sprite, null, rectSprite, pinturaSprite)
    }

    /** Dibuja un emoji ajustado y centrado dentro de [destino]. */
    private fun dibujarEmoji(canvas: Canvas, emoji: String, destino: RectF) {
        val limites = medidasEmoji.getOrPut(emoji) {
            pinturaEmoji.textSize = TAM_REFERENCIA
            pinturaEmoji.getTextBounds(emoji, 0, emoji.length, limitesTexto)
            Rect(limitesTexto)
        }
        if (limites.width() == 0 || limites.height() == 0) return
        val escala = min(destino.width() / limites.width(), destino.height() / limites.height())
        pinturaEmoji.textSize = TAM_REFERENCIA * escala
        val x = destino.centerX() - limites.exactCenterX() * escala
        val y = destino.centerY() - limites.exactCenterY() * escala
        canvas.drawText(emoji, x, y, pinturaEmoji)
    }

    private fun modulo(valor: Float, periodo: Float): Float {
        val r = valor % periodo
        return if (r < 0f) r + periodo else r
    }

    private companion object {
        const val TAM_REFERENCIA = 100f
    }
}
