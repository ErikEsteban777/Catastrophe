package com.example.catastrophe.controlador.pantallas

import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.catastrophe.R
import com.example.catastrophe.controlador.EfectosSonido
import com.example.catastrophe.controlador.MusicaFondo
import com.example.catastrophe.modelo.ajustes.AjustesSonido

class AjustesActivity : AppCompatActivity() {

    private lateinit var ajustes: AjustesSonido

    // Al volver de un diálogo o de otra app, Android puede mostrar otra vez las barras: se ocultan de nuevo.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) pantallaCompleta()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.ajustes)
        pantallaCompleta()
        ajustes = AjustesSonido(this)

        // Botón para volver a la pantalla principal
        val btnVolver = findViewById<Button>(R.id.btnVolver)
        btnVolver.setOnClickListener {
            finish() // Cierra esta actividad y regresa a la pantalla anterior (Inicio o el juego en pausa)
        }

        // Cada barra: muestra el valor guardado y, al moverla, guarda el nuevo valor.
        // Los cambios se oyen al instante; al soltar Efectos o Volumen suena un efecto de prueba.
        conectarBarra(R.id.seekMusica, R.id.txtMusica, ajustes.musica) { valor ->
            ajustes.musica = valor
            MusicaFondo.aplicarVolumen(ajustes.volumenMusica())
        }
        conectarBarra(R.id.seekEfectos, R.id.txtEfectos, ajustes.efectos, sonidoPrueba = true) { valor ->
            ajustes.efectos = valor
            EfectosSonido.aplicarVolumen(ajustes.volumenEfectos())
        }
        conectarBarra(R.id.seekVolumen, R.id.txtVolumen, ajustes.volumen, sonidoPrueba = true) { valor ->
            ajustes.volumen = valor
            MusicaFondo.aplicarVolumen(ajustes.volumenMusica())
            EfectosSonido.aplicarVolumen(ajustes.volumenEfectos())
        }
    }

    /**
     * Pone la barra [idBarra] en [valorInicial], muestra el porcentaje en [idTexto]
     * y llama a [alCambiar] cada vez que el jugador la mueve. Con [sonidoPrueba],
     * al soltar la barra suena un efecto para oír cómo queda el volumen.
     */
    private fun conectarBarra(
        idBarra: Int,
        idTexto: Int,
        valorInicial: Int,
        sonidoPrueba: Boolean = false,
        alCambiar: (Int) -> Unit
    ) {
        val barra = findViewById<SeekBar>(idBarra)
        val texto = findViewById<TextView>(idTexto)
        barra.progress = valorInicial
        texto.text = getString(R.string.ajustes_porcentaje, valorInicial)

        barra.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progreso: Int, delUsuario: Boolean) {
                texto.text = getString(R.string.ajustes_porcentaje, progreso)
                if (delUsuario) alCambiar(progreso)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {
                if (sonidoPrueba) EfectosSonido.reproducir(EfectosSonido.Efecto.MONEDA)
            }
        })
    }
}