package com.example.catastrophe.controlador.pantallas

import android.app.Activity
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Pone la pantalla en modo completo: oculta la barra de estado y la de navegación
 * para que no se encimen sobre los botones (por ejemplo el engrane o "Volver").
 * Deslizando desde el borde aparecen un momento y se vuelven a ocultar solas.
 *
 * Llamar después de setContentView y también en onWindowFocusChanged, porque
 * al regresar de otra pantalla o de un diálogo Android puede volver a mostrarlas.
 */
fun Activity.pantallaCompleta() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    WindowInsetsControllerCompat(window, window.decorView).apply {
        hide(WindowInsetsCompat.Type.systemBars())
        systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    // En teléfonos con muesca (cámara en la pantalla) se deja ese espacio libre
    // para que ningún botón quede tapado por ella.
    val contenido = findViewById<View>(android.R.id.content)
    ViewCompat.setOnApplyWindowInsetsListener(contenido) { v, insets ->
        val muesca = insets.getInsets(WindowInsetsCompat.Type.displayCutout())
        v.setPadding(muesca.left, muesca.top, muesca.right, muesca.bottom)
        insets
    }
}
