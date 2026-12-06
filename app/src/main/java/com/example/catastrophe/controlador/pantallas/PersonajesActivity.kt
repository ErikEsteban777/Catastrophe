package com.example.catastrophe.controlador.pantallas

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.catastrophe.R
import com.example.catastrophe.controlador.EfectosSonido
import com.example.catastrophe.modelo.database.Basedatos
import com.example.catastrophe.modelo.database.ResultadoCompra
import com.example.catastrophe.modelo.juego.CatalogoPersonajes
import com.example.catastrophe.modelo.juego.InfoPersonaje
import com.example.catastrophe.modelo.juego.TipoPersonaje
import com.example.catastrophe.vista.mostrarPixelArt

/**
 * Selección de personaje: con las flechas se recorre el catálogo. Cada personaje
 * muestra su descripción y un botón que, según el caso, sirve para
 * Seleccionar, Comprar (67 pejecoins) o avisa que es de Logro.
 */
class PersonajesActivity : AppCompatActivity() {

    private lateinit var bd: Basedatos
    private lateinit var imgPersonaje: ImageView
    private lateinit var txtNombre: TextView
    private lateinit var txtDescripcion: TextView
    private lateinit var txtSaldo: TextView
    private lateinit var btnSeleccionar: Button
    private lateinit var indicadores: LinearLayout

    private val catalogo = CatalogoPersonajes.todos

    /** Posición (dentro del catálogo) del personaje que se está viendo. */
    private var indice = 0

    // Al volver de un diálogo o de otra app, Android puede mostrar otra vez las barras: se ocultan de nuevo.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) pantallaCompleta()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.personajes)
        pantallaCompleta()
        bd = Basedatos(this)

        imgPersonaje = findViewById(R.id.imgPersonaje)
        txtNombre = findViewById(R.id.txtNombre)
        txtDescripcion = findViewById(R.id.txtDescripcion)
        txtSaldo = findViewById(R.id.txtSaldo)
        btnSeleccionar = findViewById(R.id.btnSeleccionar)
        indicadores = findViewById(R.id.indicadores)

        // Botón para volver a la pantalla principal
        val btnVolver = findViewById<Button>(R.id.btnVolver)
        btnVolver.setOnClickListener {
            finish() // Cierra esta actividad y regresa a Inicio
        }

        // Flechas: avanzan o retroceden. Al llegar al final se da la vuelta.
        findViewById<Button>(R.id.btnSiguiente).setOnClickListener {
            indice = (indice + 1) % catalogo.size
            mostrarPersonaje()
        }
        findViewById<Button>(R.id.btnAnterior).setOnClickListener {
            indice = (indice - 1 + catalogo.size) % catalogo.size
            mostrarPersonaje()
        }

        btnSeleccionar.setOnClickListener { alPresionarBoton() }

        crearIndicadores()

        // Se empieza mostrando el personaje que el jugador tiene seleccionado.
        val seleccionado = bd.obtenerEstadisticas().personaje
        indice = catalogo.indexOfFirst { it.id == seleccionado }.coerceAtLeast(0)
        mostrarPersonaje()
    }

    override fun onDestroy() {
        bd.close()
        super.onDestroy()
    }

    /** Actualiza toda la pantalla con los datos del personaje en [indice]. */
    private fun mostrarPersonaje() {
        val p = catalogo[indice]
        val stats = bd.obtenerEstadisticas()
        val desbloqueado = p.id in bd.obtenerDesbloqueados()

        txtSaldo.text = stats.monedas.toString()
        txtNombre.text = p.nombre
        txtDescripcion.text = p.descripcion

        imgPersonaje.mostrarPixelArt(p.sprite, p.pixelArt)
        // El de logro, mientras está bloqueado, se ve como silueta negra para dar curiosidad.
        if (p.tipo == TipoPersonaje.LOGRO && !desbloqueado) {
            imgPersonaje.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN)
        } else {
            imgPersonaje.clearColorFilter()
        }

        // El botón cambia según el estado del personaje.
        when {
            desbloqueado && p.id == stats.personaje ->
                configurarBoton(getString(R.string.personajes_seleccionado), "#2E8B57", activo = false)
            desbloqueado ->
                configurarBoton(getString(R.string.personajes_seleccionar), "#75D936", activo = true)
            p.tipo == TipoPersonaje.COMPRA ->
                configurarBoton(getString(R.string.personajes_comprar, CatalogoPersonajes.PRECIO), "#E0A400", activo = true)
            else ->
                configurarBoton(getString(R.string.personajes_bloqueado_logro), "#7A7A7A", activo = false)
        }

        actualizarIndicadores()
    }

    private fun configurarBoton(texto: String, color: String, activo: Boolean) {
        btnSeleccionar.text = texto
        btnSeleccionar.backgroundTintList = ColorStateList.valueOf(Color.parseColor(color))
        btnSeleccionar.isEnabled = activo
    }

    private fun alPresionarBoton() {
        val p = catalogo[indice]
        if (p.id in bd.obtenerDesbloqueados()) {
            bd.seleccionarPersonaje(p.id)
            mostrarPersonaje()
        } else if (p.tipo == TipoPersonaje.COMPRA) {
            confirmarCompra(p)
        }
    }

    /** Ventana para confirmar la compra por 67 pejecoins. */
    private fun confirmarCompra(p: InfoPersonaje) {
        val monedas = bd.obtenerEstadisticas().monedas
        if (monedas < CatalogoPersonajes.PRECIO) {
            avisarSinMonedas(monedas)
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.personajes_confirmar_titulo)
            .setMessage(getString(R.string.personajes_confirmar_mensaje, p.nombre, CatalogoPersonajes.PRECIO, monedas))
            .setIcon(R.drawable.moneda)
            .setPositiveButton(R.string.personajes_confirmar_si) { _, _ -> comprar(p) }
            .setNegativeButton(R.string.personajes_cancelar, null)
            .show()
            .also { EfectosSonido.ponerEnBotones(it) }
    }

    private fun comprar(p: InfoPersonaje) {
        when (bd.comprarPersonaje(p.id, CatalogoPersonajes.PRECIO)) {
            ResultadoCompra.COMPRADO -> {
                Toast.makeText(this, getString(R.string.personajes_comprado, p.nombre), Toast.LENGTH_SHORT).show()
                revisarLogro()
            }
            ResultadoCompra.SIN_MONEDAS -> avisarSinMonedas(bd.obtenerEstadisticas().monedas)
            ResultadoCompra.YA_LO_TIENE -> Unit
        }
        mostrarPersonaje()
    }

    private fun avisarSinMonedas(monedas: Int) {
        val faltan = CatalogoPersonajes.PRECIO - monedas
        Toast.makeText(this, getString(R.string.personajes_sin_monedas, faltan), Toast.LENGTH_LONG).show()
    }

    /** Si ya tiene todos los demás personajes, se le regala el Gato Dorado. */
    private fun revisarLogro() {
        if (!CatalogoPersonajes.cumpleLogro(bd.obtenerDesbloqueados())) return
        if (!bd.regalarPersonaje(CatalogoPersonajes.ID_LOGRO)) return // ya lo tenía

        val dorado = CatalogoPersonajes.buscar(CatalogoPersonajes.ID_LOGRO)
        AlertDialog.Builder(this)
            .setTitle(R.string.personajes_logro_titulo)
            .setMessage(getString(R.string.personajes_logro_mensaje, dorado.nombre))
            .setIcon(dorado.sprite)
            .setPositiveButton(R.string.personajes_logro_ok) { _, _ ->
                // Lleva al jugador a ver su premio.
                indice = catalogo.indexOf(dorado)
                mostrarPersonaje()
            }
            .show()
            .also { EfectosSonido.ponerEnBotones(it) }
    }

    // ---------- Puntitos de abajo (uno por personaje) ----------

    private fun crearIndicadores() {
        indicadores.removeAllViews()
        val tam = (28 * resources.displayMetrics.density).toInt()
        repeat(catalogo.size) {
            indicadores.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(tam, tam)
                gravity = Gravity.CENTER
                textSize = 18f
            })
        }
    }

    private fun actualizarIndicadores() {
        for (i in 0 until indicadores.childCount) {
            (indicadores.getChildAt(i) as TextView).text = if (i == indice) "🟢" else "🔵"
        }
    }
}
