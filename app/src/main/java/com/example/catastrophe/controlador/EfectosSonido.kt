package com.example.catastrophe.controlador

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import com.example.catastrophe.modelo.ajustes.AjustesSonido
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Efectos de sonido del juego. No usan archivos de audio: cada efecto se
 * genera por código al estilo "8 bits" (ondas cuadradas y ruido), igual que
 * en las consolas antiguas, y se guarda en memoria para sonar al instante.
 *
 * El volumen sale de Ajustes: Efectos de sonido x Volumen general.
 */
object EfectosSonido {

    enum class Efecto { SALTO, MONEDA, GOLPE, RECORD, BOTON }

    private const val FRECUENCIA_MUESTREO = 22050

    private val pistas = mutableMapOf<Efecto, AudioTrack>()
    private var volumen = 1f

    /** Prepara los efectos (solo la primera vez) y lee el volumen guardado. */
    fun cargar(context: Context) {
        aplicarVolumen(AjustesSonido(context).volumenEfectos())
        if (pistas.isNotEmpty()) return
        Efecto.entries.forEach { efecto ->
            crearPista(generar(efecto))?.let { pistas[efecto] = it }
        }
        aplicarVolumen(volumen)
    }

    /** Hace sonar un efecto desde el principio (si ya sonaba, vuelve a empezar). */
    fun reproducir(efecto: Efecto) {
        if (volumen <= 0f) return
        val pista = pistas[efecto] ?: return
        try {
            if (pista.playState == AudioTrack.PLAYSTATE_PLAYING) pista.stop()
            pista.reloadStaticData()
            pista.play()
        } catch (_: IllegalStateException) {
            // Si el sistema liberó el audio, simplemente no suena.
        }
    }

    /** Cambia el volumen al momento (0.0 = silencio, 1.0 = máximo). Se usa desde Ajustes. */
    fun aplicarVolumen(nuevo: Float) {
        volumen = nuevo.coerceIn(0f, 1f)
        pistas.values.forEach { it.setVolume(volumen) }
    }

    /**
     * Añade el sonido de botón a todos los botones dentro de [raiz] (toda una pantalla
     * o una ventana de diálogo). Así no hay que ponerlo a mano en cada botón, y los
     * botones nuevos lo tienen solos. Usa el mismo volumen que el resto de efectos.
     */
    @SuppressLint("ClickableViewAccessibility")
    fun ponerEnBotones(raiz: View) {
        // Solo vistas que hacen algo al pulsarlas (botones, el engranaje, etc.).
        // Las barras de Ajustes y el área de juego no tienen OnClickListener y quedan fuera.
        if (raiz.hasOnClickListeners()) {
            raiz.setOnTouchListener { vista, evento ->
                // Suena al soltar el dedo encima del botón, igual que cuando se ejecuta el clic.
                if (evento.actionMasked == MotionEvent.ACTION_UP && vista.isPressed && vista.isEnabled) {
                    reproducir(Efecto.BOTON)
                }
                false // false: el botón sigue funcionando con normalidad.
            }
        }
        if (raiz is ViewGroup) {
            for (i in 0 until raiz.childCount) ponerEnBotones(raiz.getChildAt(i))
        }
    }

    /** Lo mismo para los botones de una ventana de diálogo ya mostrada (Aceptar, Cancelar...). */
    fun ponerEnBotones(dialogo: Dialog) {
        dialogo.window?.decorView?.let { ponerEnBotones(it) }
    }

    /** Suelta la memoria de todos los efectos. */
    fun liberar() {
        pistas.values.forEach { it.release() }
        pistas.clear()
    }

    // ---------- Creación de los sonidos ----------

    private fun generar(efecto: Efecto): ShortArray = when (efecto) {
        // Salto: tono que sube rápido.
        Efecto.SALTO -> barrido(0.14f, 320f, 760f, 0.35f)
        // Moneda: dos notas agudas seguidas.
        Efecto.MONEDA -> unir(nota(0.07f, 1046f, 0.3f), nota(0.22f, 1568f, 0.3f))
        // Golpe: ruido corto mezclado con un tono que cae.
        Efecto.GOLPE -> mezclar(ruido(0.25f, 0.45f), barrido(0.55f, 420f, 80f, 0.35f))
        // Nuevo récord: arpegio ascendente.
        Efecto.RECORD -> unir(
            nota(0.1f, 523f, 0.3f), nota(0.1f, 659f, 0.3f),
            nota(0.1f, 784f, 0.3f), nota(0.3f, 1046f, 0.3f)
        )
        // Botón: "clic" muy corto.
        Efecto.BOTON -> nota(0.04f, 880f, 0.25f)
    }

    /** Onda cuadrada de frecuencia fija que se apaga al final. */
    private fun nota(segundos: Float, hz: Float, fuerza: Float) = barrido(segundos, hz, hz, fuerza)

    /** Onda cuadrada que va de [desdeHz] a [hastaHz] y se apaga poco a poco. */
    private fun barrido(segundos: Float, desdeHz: Float, hastaHz: Float, fuerza: Float): ShortArray {
        val n = (segundos * FRECUENCIA_MUESTREO).toInt()
        var fase = 0.0
        return ShortArray(n) { i ->
            val t = i.toFloat() / n
            val hz = desdeHz + (hastaHz - desdeHz) * t
            fase += 2 * PI * hz / FRECUENCIA_MUESTREO
            val onda = if (sin(fase) >= 0) 1f else -1f
            muestra(onda * fuerza * envolvente(i, n))
        }
    }

    /** Ruido blanco que se apaga (sirve para choques). */
    private fun ruido(segundos: Float, fuerza: Float): ShortArray {
        val n = (segundos * FRECUENCIA_MUESTREO).toInt()
        return ShortArray(n) { i -> muestra((Random.nextFloat() * 2f - 1f) * fuerza * envolvente(i, n)) }
    }

    /** Entra rápido (sin chasquido) y se apaga hasta el silencio al final. */
    private fun envolvente(i: Int, n: Int): Float {
        val entrada = (i / (FRECUENCIA_MUESTREO * 0.004f)).coerceAtMost(1f)
        return entrada * (1f - i.toFloat() / n)
    }

    private fun muestra(valor: Float): Short = (valor.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()

    /** Pone un sonido detrás de otro. */
    private fun unir(vararg partes: ShortArray): ShortArray {
        val total = ShortArray(partes.sumOf { it.size })
        var pos = 0
        partes.forEach { it.copyInto(total, pos); pos += it.size }
        return total
    }

    /** Suena dos sonidos a la vez. */
    private fun mezclar(a: ShortArray, b: ShortArray): ShortArray =
        ShortArray(maxOf(a.size, b.size)) { i ->
            val suma = a.getOrElse(i) { 0 } + b.getOrElse(i) { 0 }
            suma.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

    /** Guarda el sonido en un AudioTrack estático, listo para reproducirse sin espera. */
    private fun crearPista(datos: ShortArray): AudioTrack? = try {
        AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(FRECUENCIA_MUESTREO)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(datos.size * 2)
            .build()
            .apply { write(datos, 0, datos.size) }
    } catch (_: Exception) {
        null
    }
}
