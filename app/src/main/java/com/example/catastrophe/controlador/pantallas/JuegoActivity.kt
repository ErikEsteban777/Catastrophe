package com.example.catastrophe.controlador.pantallas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.catastrophe.R
import com.example.catastrophe.controlador.EfectosSonido
import com.example.catastrophe.controlador.EfectosSonido.Efecto
import com.example.catastrophe.modelo.database.Basedatos
import com.example.catastrophe.modelo.juego.CatalogoPersonajes
import com.example.catastrophe.modelo.juego.GestorPuntuacion
import com.example.catastrophe.modelo.juego.LogicaJuego
import com.example.catastrophe.vista.JuegoView

/**
 * Pantalla de juego. Une la lógica ([LogicaJuego]) con la vista ([JuegoView])
 * y gestiona la interfaz: puntuación, Game Over y botones.
 */
class JuegoActivity : AppCompatActivity(), LogicaJuego.Listener {

    private lateinit var juegoView: JuegoView
    private lateinit var txtPuntos: TextView
    private lateinit var txtRecord: TextView
    private lateinit var txtIndicacion: TextView
    private lateinit var panelGameOver: LinearLayout
    private lateinit var txtPuntuacionFinal: TextView
    private lateinit var txtNuevoRecord: TextView
    private lateinit var txtMonedasPartida: TextView
    private lateinit var txtMonedasFinal: TextView
    private lateinit var btnPausa: TextView
    private lateinit var panelPausa: FrameLayout

    // true mientras el menú de pausa está abierto.
    private var pausado = false

    // Última cantidad de monedas mostrada, para animar solo cuando sube.
    private var monedasMostradas = 0

    private val ocultarIndicacion = Runnable { txtIndicacion.visibility = View.GONE }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.juego)
        activarPantallaCompleta()

        juegoView = findViewById(R.id.juegoView)
        txtPuntos = findViewById(R.id.txtPuntos)
        txtRecord = findViewById(R.id.txtRecord)
        txtIndicacion = findViewById(R.id.txtIndicacion)
        panelGameOver = findViewById(R.id.panelGameOver)
        txtPuntuacionFinal = findViewById(R.id.txtPuntuacionFinal)
        txtNuevoRecord = findViewById(R.id.txtNuevoRecord)
        txtMonedasPartida = findViewById(R.id.txtMonedasPartida)
        txtMonedasFinal = findViewById(R.id.txtMonedasFinal)
        btnPausa = findViewById(R.id.btnPausa)
        panelPausa = findViewById(R.id.panelPausa)

        val logica = LogicaJuego(GestorPuntuacion(this))
        logica.listener = this
        juegoView.logica = logica
        usarPersonajeSeleccionado()
        onPuntuacionCambiada(0, logica.puntuacion.record)

        // Volver a jugar: oculta el Game Over y empieza una partida nueva.
        findViewById<Button>(R.id.btnVolverAJugar).setOnClickListener {
            panelGameOver.visibility = View.GONE
            btnPausa.visibility = View.VISIBLE
            mostrarIndicacion()
            juegoView.reiniciarPartida()
        }

        // Menú principal: cierra esta actividad y regresa a Inicio.
        findViewById<Button>(R.id.btnMenuPrincipal).setOnClickListener {
            finish()
        }

        // ---------- Menú de pausa ----------

        btnPausa.setOnClickListener {
            pausarJuego()
        }

        // Play: cierra el menú y la partida sigue exactamente donde se quedó.
        findViewById<Button>(R.id.btnReanudar).setOnClickListener {
            reanudarJuego()
        }

        // Regresar al menú: termina la partida (sin guardar puntos, igual que salir) y vuelve a Inicio.
        findViewById<Button>(R.id.btnPausaMenu).setOnClickListener { finish() }

        // Ajustes: abre la pantalla de Ajustes encima del juego. Al volver, el juego sigue en pausa.
        findViewById<Button>(R.id.btnPausaAjustes).setOnClickListener {
            startActivity(Intent(this, AjustesActivity::class.java))
        }

        mostrarIndicacion()
    }

    override fun onResume() {
        super.onResume()
        // Solo se reanuda si no hay Game Over ni menú de pausa abierto.
        if (!pausado && panelGameOver.visibility != View.VISIBLE) juegoView.reanudar()
    }

    override fun onPause() {
        // Si la app pasa a segundo plano (o se abre Ajustes) a mitad de partida,
        // se abre el menú de pausa para que el jugador decida cuándo seguir.
        if (!isFinishing && panelGameOver.visibility != View.VISIBLE) pausarJuego()
        juegoView.pausar()
        super.onPause()
    }

    override fun onDestroy() {
        txtIndicacion.removeCallbacks(ocultarIndicacion)
        super.onDestroy()
    }

    // ---------- LogicaJuego.Listener ----------

    override fun onPuntuacionCambiada(puntos: Int, record: Int) {
        txtPuntos.text = getString(R.string.juego_puntos, puntos)
        txtRecord.text = getString(R.string.juego_record, maxOf(record, puntos))

        // Pejecoins de la partida: se calculan a partir de los puntos (1 cada 100).
        val monedas = juegoView.logica?.puntuacion?.monedasPartida ?: 0
        if (monedas != monedasMostradas) {
            txtMonedasPartida.text = getString(R.string.juego_monedas, monedas)
            if (monedas > monedasMostradas) {
                animarMoneda()
                EfectosSonido.reproducir(Efecto.MONEDA)
            }
            monedasMostradas = monedas
        }
    }

    override fun onGameOver(puntos: Int, record: Int, nuevoRecord: Boolean) {
        txtIndicacion.removeCallbacks(ocultarIndicacion)
        txtIndicacion.visibility = View.GONE
        txtRecord.text = getString(R.string.juego_record, record)
        txtPuntuacionFinal.text = getString(R.string.juego_puntuacion_final, puntos, record)
        val monedasGanadas = juegoView.logica?.puntuacion?.monedasGanadas ?: 0
        txtMonedasFinal.text = getString(R.string.juego_monedas_final, monedasGanadas)
        txtNuevoRecord.visibility = if (nuevoRecord) View.VISIBLE else View.GONE
        btnPausa.visibility = View.GONE
        panelGameOver.visibility = View.VISIBLE

        // Sonido del choque y, si se batió el récord, una fanfarria justo después.
        EfectosSonido.reproducir(Efecto.GOLPE)
        if (nuevoRecord) panelGameOver.postDelayed({ EfectosSonido.reproducir(Efecto.RECORD) }, 600)
    }

    override fun onSalto() {
        EfectosSonido.reproducir(Efecto.SALTO)
    }

    // ---------- Utilidades ----------

    /** Lee de la base de datos el personaje seleccionado y le pasa su sprite a la vista. */
    private fun usarPersonajeSeleccionado() {
        val bd = Basedatos(this)
        val id = bd.obtenerEstadisticas().personaje
        bd.close()
        val personaje = CatalogoPersonajes.buscar(id)
        juegoView.usarSpritePersonaje(personaje.sprite, personaje.pixelArt)
    }

    /** Pequeño "salto" del contador cuando se gana una moneda. */
    private fun animarMoneda() {
        val fila = findViewById<View>(R.id.filaMonedas)
        fila.animate().cancel()
        fila.scaleX = 1.35f
        fila.scaleY = 1.35f
        fila.animate().scaleX(1f).scaleY(1f).setDuration(250).start()
    }

    /** Detiene el bucle de juego y muestra el menú de pausa. */
    private fun pausarJuego() {
        if (pausado) return
        pausado = true
        juegoView.pausar()
        txtIndicacion.removeCallbacks(ocultarIndicacion)
        txtIndicacion.visibility = View.GONE
        btnPausa.visibility = View.GONE
        panelPausa.visibility = View.VISIBLE
    }

    /** Oculta el menú de pausa y vuelve a arrancar el bucle de juego. */
    private fun reanudarJuego() {
        pausado = false
        panelPausa.visibility = View.GONE
        btnPausa.visibility = View.VISIBLE
        juegoView.reanudar()
    }

    private fun mostrarIndicacion() {
        txtIndicacion.visibility = View.VISIBLE
        txtIndicacion.removeCallbacks(ocultarIndicacion)
        txtIndicacion.postDelayed(ocultarIndicacion, 2500)
    }

    /** Oculta las barras del sistema y evita que la interfaz quede bajo la cámara/muesca. */
    private fun activarPantallaCompleta() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.hud)) { v, insets ->
            val bordes = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bordes.left, bordes.top, bordes.right, bordes.bottom)
            insets
        }
    }
}
