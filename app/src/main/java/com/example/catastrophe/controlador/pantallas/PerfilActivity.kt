package com.example.catastrophe.controlador.pantallas

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.catastrophe.R
import com.example.catastrophe.modelo.database.Basedatos

class PerfilActivity : AppCompatActivity() {

    private lateinit var bd: Basedatos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.perfil)
        bd = Basedatos(this)

        // Botón para volver a la pantalla principal
        val btnVolver = findViewById<Button>(R.id.btnVolver)
        btnVolver.setOnClickListener {
            finish() // Cierra esta actividad y regresa a Inicio
        }
    }

    override fun onResume() {
        super.onResume()
        mostrarEstadisticas() // Se refresca cada vez que se vuelve al perfil
    }

    override fun onDestroy() {
        bd.close()
        super.onDestroy()
    }

    private fun mostrarEstadisticas() {
        val e = bd.obtenerEstadisticas()

        findViewById<TextView>(R.id.txtPuntuacion).text =
            getString(R.string.perfil_record, e.recordMaximo)
        findViewById<TextView>(R.id.txtPartidas).text =
            getString(R.string.perfil_partidas, e.partidasJugadas, e.ultimaPuntuacion)
        findViewById<TextView>(R.id.txtTiempo).text =
            getString(R.string.perfil_tiempo, formatearTiempo(e.tiempoJugadoSegundos))
        findViewById<TextView>(R.id.txtPersonajes).text =
            getString(R.string.perfil_personajes, e.personajesObtenidos, Basedatos.TOTAL_PERSONAJES)
        findViewById<TextView>(R.id.txtMonedas).text =
            getString(R.string.perfil_monedas, e.monedas)
    }

    /** 9234 s -> "2h 33m", 125 s -> "2m 5s", 40 s -> "40s". */
    private fun formatearTiempo(segundos: Long): String {
        val h = segundos / 3600
        val m = (segundos % 3600) / 60
        val s = segundos % 60
        return when {
            h > 0 -> "${h}h ${m}m"
            m > 0 -> "${m}m ${s}s"
            else -> "${s}s"
        }
    }
}
