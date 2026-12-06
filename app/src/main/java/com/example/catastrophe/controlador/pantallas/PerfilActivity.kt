package com.example.catastrophe.controlador.pantallas

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.catastrophe.R
import com.example.catastrophe.modelo.database.Basedatos
import com.example.catastrophe.modelo.juego.CatalogoPersonajes
import com.example.catastrophe.vista.mostrarPixelArt

class PerfilActivity : AppCompatActivity() {

    private lateinit var bd: Basedatos
    private lateinit var txtNombreJugador: EditText

    // Al volver de un diálogo o de otra app, Android puede mostrar otra vez las barras: se ocultan de nuevo.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) pantallaCompleta()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.perfil)
        pantallaCompleta()
        bd = Basedatos(this)

        // Botón para volver a la pantalla principal
        val btnVolver = findViewById<Button>(R.id.btnVolver)
        btnVolver.setOnClickListener {
            finish() // Cierra esta actividad y regresa a Inicio
        }

        // Área para cambiar el nombre: se guarda con el botón o con "Listo" del teclado.
        txtNombreJugador = findViewById(R.id.txtNombreJugador)
        txtNombreJugador.setText(bd.obtenerEstadisticas().nombre)
        findViewById<Button>(R.id.btnGuardarNombre).setOnClickListener { guardarNombre() }
        txtNombreJugador.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_DONE) {
                guardarNombre()
                true
            } else {
                false
            }
        }
    }

    private fun guardarNombre() {
        val nombre = txtNombreJugador.text.toString().trim()
        if (nombre.isEmpty()) {
            Toast.makeText(this, R.string.perfil_nombre_vacio, Toast.LENGTH_SHORT).show()
            return
        }
        bd.cambiarNombre(nombre)
        Toast.makeText(this, R.string.perfil_nombre_guardado, Toast.LENGTH_SHORT).show()

        // Oculta el teclado al terminar.
        txtNombreJugador.clearFocus()
        val teclado = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        teclado.hideSoftInputFromWindow(txtNombreJugador.windowToken, 0)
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

        // Personaje seleccionado: su sprite y su nombre.
        val personaje = CatalogoPersonajes.buscar(e.personaje)
        findViewById<ImageView>(R.id.imgAvatar).mostrarPixelArt(personaje.sprite, personaje.pixelArt)
        findViewById<TextView>(R.id.txtNombrePersonaje).text = personaje.nombre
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
