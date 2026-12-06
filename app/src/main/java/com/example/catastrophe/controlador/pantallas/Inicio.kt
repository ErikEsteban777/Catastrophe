package com.example.catastrophe.controlador.pantallas

import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.catastrophe.R
import com.example.catastrophe.controlador.EfectosSonido
import com.example.catastrophe.modelo.database.Basedatos

class Inicio : AppCompatActivity() {
    // Al volver de un diálogo o de otra app, Android puede mostrar otra vez las barras: se ocultan de nuevo.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) pantallaCompleta()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantallaprincipal)
        pantallaCompleta()

        // Botón de Ajustes (icono de engranaje superior derecho)
        val btnConfiguracion = findViewById<TextView>(R.id.btnConfiguracion)
        btnConfiguracion.setOnClickListener {
            val intent = Intent(this, AjustesActivity::class.java)
            startActivity(intent)
        }

        // Botón JUGAR: abre la pantalla de juego y comienza la partida.
        // La primera vez pide un nombre (como en slither.io).
        val btnJugar = findViewById<Button>(R.id.btnJugar)
        btnJugar.setOnClickListener {
            if (esPrimeraVez()) pedirNombreYJugar() else abrirJuego()
        }

        // Botón de Personajes
        val btnPersonaje = findViewById<Button>(R.id.btnPersonaje)
        btnPersonaje.setOnClickListener {
            val intent = Intent(this, PersonajesActivity::class.java)
            startActivity(intent)
        }

        // Botón de Perfil
        val btnPerfil = findViewById<Button>(R.id.btnPerfil)
        btnPerfil.setOnClickListener {
            val intent = Intent(this, PerfilActivity::class.java)
            startActivity(intent)
        }
    }

    private fun abrirJuego() {
        startActivity(Intent(this, JuegoActivity::class.java))
    }

    /** Es la primera vez si nunca ha jugado y sigue con el nombre por defecto. */
    private fun esPrimeraVez(): Boolean {
        val bd = Basedatos(this)
        val e = bd.obtenerEstadisticas()
        bd.close()
        return e.partidasJugadas == 0 && e.nombre == Basedatos.NOMBRE_POR_DEFECTO
    }

    /** Ventana con un campo de texto para escribir el nombre antes de la primera partida. */
    private fun pedirNombreYJugar() {
        val campo = EditText(this).apply {
            hint = getString(R.string.perfil_nombre_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PERSON_NAME
            filters = arrayOf(InputFilter.LengthFilter(Basedatos.LARGO_MAXIMO_NOMBRE))
            setSingleLine(true)
        }
        // Un contenedor con margen para que el campo no quede pegado a los bordes.
        val margen = (20 * resources.displayMetrics.density).toInt()
        val contenedor = FrameLayout(this).apply {
            setPadding(margen, 0, margen, 0)
            addView(campo)
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.nombre_titulo)
            .setMessage(R.string.nombre_mensaje)
            .setView(contenedor)
            .setPositiveButton(R.string.nombre_aceptar) { _, _ ->
                val nombre = campo.text.toString().trim()
                if (nombre.isNotEmpty()) {
                    val bd = Basedatos(this)
                    bd.cambiarNombre(nombre)
                    bd.close()
                }
                abrirJuego()
            }
            .setNegativeButton(R.string.personajes_cancelar, null)
            .show()
            .also { EfectosSonido.ponerEnBotones(it) }
    }
}