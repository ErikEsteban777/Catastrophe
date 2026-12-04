package com.example.catastrophe.controlador.pantallas

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.catastrophe.R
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

        val logica = LogicaJuego(GestorPuntuacion(this))
        logica.listener = this
        juegoView.logica = logica
        onPuntuacionCambiada(0, logica.puntuacion.record)

        // Volver a jugar: oculta el Game Over y empieza una partida nueva.
        findViewById<Button>(R.id.btnVolverAJugar).setOnClickListener {
            panelGameOver.visibility = View.GONE
            mostrarIndicacion()
            juegoView.reiniciarPartida()
        }

        // Menú principal: cierra esta actividad y regresa a Inicio.
        findViewById<Button>(R.id.btnMenuPrincipal).setOnClickListener {
            finish()
        }

        mostrarIndicacion()
    }

    override fun onResume() {
        super.onResume()
        if (panelGameOver.visibility != View.VISIBLE) juegoView.reanudar()
    }

    override fun onPause() {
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
    }

    override fun onGameOver(puntos: Int, record: Int, nuevoRecord: Boolean) {
        txtIndicacion.removeCallbacks(ocultarIndicacion)
        txtIndicacion.visibility = View.GONE
        txtRecord.text = getString(R.string.juego_record, record)
        txtPuntuacionFinal.text = getString(
            R.string.juego_puntuacion_final, puntos, record, juegoView.logica?.puntuacion?.monedasGanadas ?: 0
        )
        txtNuevoRecord.visibility = if (nuevoRecord) View.VISIBLE else View.GONE
        panelGameOver.visibility = View.VISIBLE
    }

    // ---------- Utilidades ----------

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
