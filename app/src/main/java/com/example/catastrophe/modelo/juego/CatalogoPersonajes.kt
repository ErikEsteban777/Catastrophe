package com.example.catastrophe.modelo.juego

import androidx.annotation.DrawableRes
import com.example.catastrophe.R

/** Cómo se consigue un personaje. */
enum class TipoPersonaje {
    GRATIS,   // se tiene desde el inicio
    COMPRA,   // se compra con pejecoins
    LOGRO     // se regala al cumplir un logro
}

/**
 * Datos fijos de un personaje (skin). No cambian nunca, por eso viven en el código
 * y no en la base de datos. La base de datos solo guarda QUÉ personajes tiene
 * el jugador (por su [id]) y cuál está seleccionado.
 */
data class InfoPersonaje(
    val id: String,
    val nombre: String,
    val descripcion: String,
    @DrawableRes val sprite: Int,
    val tipo: TipoPersonaje
)

/** Lista de todos los personajes del juego, en el orden en que se muestran. */
object CatalogoPersonajes {

    /** Todos los personajes que se compran cuestan lo mismo. */
    const val PRECIO = 67

    const val ID_INICIAL = "gato"
    const val ID_LOGRO = "gato_dorado"

    val todos: List<InfoPersonaje> = listOf(
        InfoPersonaje(
            ID_INICIAL, "El Gato",
            "Un pequeño gato listo para superar cualquier obstáculo.",
            R.drawable.cat, TipoPersonaje.GRATIS
        ),
        InfoPersonaje(
            "gato_traje", "Gato Ejecutivo",
            "Va de traje a todas partes. Salta los obstáculos como si llegara tarde a una junta.",
            R.drawable.gato_traje, TipoPersonaje.COMPRA
        ),
        InfoPersonaje(
            "gato_navidad", "Gato Navideño",
            "Gorro y bufanda bien puestos. Lleva el espíritu navideño a cada salto.",
            R.drawable.gato_navidad, TipoPersonaje.COMPRA
        ),
        InfoPersonaje(
            "gato_cool", "Gato Cool",
            "Lentes oscuros y cadena de oro. Ni los obstáculos le quitan el estilo.",
            R.drawable.gato_cool, TipoPersonaje.COMPRA
        ),
        InfoPersonaje(
            "gato_mago", "Gato Mago",
            "Sombrero y capa de mago. Dicen que sus saltos son pura magia.",
            R.drawable.gato_mago, TipoPersonaje.COMPRA
        ),
        InfoPersonaje(
            ID_LOGRO, "Gato Dorado",
            "Logro: se regala al desbloquear a todos los demás personajes.",
            R.drawable.gato_dorado, TipoPersonaje.LOGRO
        )
    )

    /** Busca un personaje por su id. Si no existe (dato viejo o raro), regresa el gato inicial. */
    fun buscar(id: String?): InfoPersonaje = todos.firstOrNull { it.id == id } ?: todos.first()

    /** true si el jugador ya tiene todos los personajes que hacen falta para el logro. */
    fun cumpleLogro(desbloqueados: Set<String>): Boolean =
        todos.filter { it.tipo != TipoPersonaje.LOGRO }.all { it.id in desbloqueados }
}
