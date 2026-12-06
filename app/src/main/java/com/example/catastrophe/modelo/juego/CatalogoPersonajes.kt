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
    val tipo: TipoPersonaje,
    /** false si el sprite es una foto real: se dibuja suavizado en vez de pixelado. */
    val pixelArt: Boolean = true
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
            "mario", "Mario",
            "Gorra roja y overol azul. Lleva toda la vida saltando, esto es pan comido.",
            R.drawable.personaje_mario, TipoPersonaje.COMPRA
        ),
        InfoPersonaje(
            "megaman", "Megaman",
            "El robot azul llega de un salto. Ningún obstáculo resiste su determinación.",
            R.drawable.personaje_megaman, TipoPersonaje.COMPRA
        ),
        InfoPersonaje(
            "sans", "Sans",
            "Un esqueleto muy relajado. Esquiva los obstáculos sin quitarse la sonrisa.",
            R.drawable.personaje_sans, TipoPersonaje.COMPRA
        ),
        InfoPersonaje(
            "sonic", "Sonic",
            "El erizo más rápido del mundo. Mientras más velocidad, mejor para él.",
            R.drawable.personaje_sonic, TipoPersonaje.COMPRA
        ),
        InfoPersonaje(
            "gorra_roja", "Piratita de Culiacán",
            "Asi nomas quedo ira",
            R.drawable.personaje_gorra_roja, TipoPersonaje.COMPRA, pixelArt = false
        ),
        InfoPersonaje(
            "camaro", "Poncho Escobar",
            "Bragado",
            R.drawable.personaje_camaro, TipoPersonaje.COMPRA, pixelArt = false
        ),
        InfoPersonaje(
            "davo", "Davo",
            "Hincha de Boca a muerte. Salta los obstáculos como si fuera un gol en la Bombonera.",
            R.drawable.personaje_davo, TipoPersonaje.COMPRA, pixelArt = false
        ),
        InfoPersonaje(
            "goku_gucci", "Goku Gucci",
            "El saiyajin más fresa. Entrenó toda su vida para saltar sin arrugar la chamarra.",
            R.drawable.personaje_goku_gucci, TipoPersonaje.COMPRA, pixelArt = false
        ),
        InfoPersonaje(
            "gucci_morty", "Gucci Morty",
            "Dejó las aventuras con el abuelo por la moda. Ahora salta con playera de marca.",
            R.drawable.personaje_gucci_morty, TipoPersonaje.COMPRA, pixelArt = false
        ),
        InfoPersonaje(
            "soldier_boy", "Soldier Boy",
            "El primer superhéroe de la historia. Con su escudo no hay obstáculo que lo pare.",
            R.drawable.personaje_soldier_boy, TipoPersonaje.COMPRA, pixelArt = false
        ),
        InfoPersonaje(
            "tung_tung", "Tung Tung Tung Sahur",
            "Tung tung tung tung sahur. Lleva su bate a todos lados, por si acaso.",
            R.drawable.personaje_tung_tung, TipoPersonaje.COMPRA, pixelArt = false
        ),
        InfoPersonaje(
            "walter_white", "Walter White",
            "Profesor de química. Él no esquiva los obstáculos: él es el peligro.",
            R.drawable.personaje_walter_white, TipoPersonaje.COMPRA, pixelArt = false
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
