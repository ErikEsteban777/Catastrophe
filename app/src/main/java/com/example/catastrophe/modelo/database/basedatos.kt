package com.example.catastrophe.modelo.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.catastrophe.modelo.juego.CatalogoPersonajes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Estadísticas acumuladas del jugador que se muestran en el perfil. */
data class Estadisticas(
    val nombre: String,
    val personaje: String,   // id del personaje seleccionado (ver CatalogoPersonajes)
    val ultimaPuntuacion: Int,
    val recordMaximo: Int,
    val monedas: Int,
    val tiempoJugadoSegundos: Long,
    val partidasJugadas: Int,
    val personajesObtenidos: Int,
)

/** Resultado de intentar comprar un personaje. */
enum class ResultadoCompra { COMPRADO, SIN_MONEDAS, YA_LO_TIENE }

/**
 * Base de datos local del juego.
 *  - Jugador: un único jugador con sus estadísticas acumuladas.
 *  - Partida: historial de cada partida jugada.
 *  - Desbloqueo: qué personajes tiene el jugador (una fila por personaje).
 */
class Basedatos(context: Context) :
    SQLiteOpenHelper(context.applicationContext, NOMBRE_BD, null, VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE Jugador (
                idJugador INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                personaje TEXT,
                puntuacion INTEGER DEFAULT 0,
                recordMaximo INTEGER DEFAULT 0,
                monedas INTEGER DEFAULT 0,
                tiempoJugado INTEGER DEFAULT 0,
                partidasJugadas INTEGER DEFAULT 0,
                personajesObtenidos INTEGER DEFAULT 1,
                fechaRegistro TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE Partida (
                idPartida INTEGER PRIMARY KEY AUTOINCREMENT,
                idJugador INTEGER NOT NULL,
                puntuacion INTEGER NOT NULL,
                duracion INTEGER NOT NULL,
                monedas INTEGER NOT NULL,
                fecha TEXT,
                FOREIGN KEY (idJugador) REFERENCES Jugador(idJugador)
            )
        """)

        // Jugador por defecto: empieza con el gato desbloqueado y seleccionado.
        db.insert("Jugador", null, ContentValues().apply {
            put("idJugador", ID_JUGADOR)
            put("nombre", NOMBRE_POR_DEFECTO)
            put("personaje", CatalogoPersonajes.ID_INICIAL)
            put("personajesObtenidos", 1)
            put("fechaRegistro", fechaActual())
        })

        crearTablaDesbloqueo(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // La versión 1 no guardaba datos todavía, así que se puede recrear sin perder nada.
            db.execSQL("DROP TABLE IF EXISTS Desbloqueo")
            db.execSQL("DROP TABLE IF EXISTS Partida")
            db.execSQL("DROP TABLE IF EXISTS Jugador")
            onCreate(db)
            return
        }
        if (oldVersion < 3) {
            // De la 2 a la 3 solo se agrega la tabla de desbloqueos (sin borrar nada),
            // así el jugador conserva su récord, monedas y partidas.
            crearTablaDesbloqueo(db)
            // Antes "personaje" guardaba el nombre ("El Gato"); ahora guarda el id ("gato").
            db.execSQL(
                "UPDATE Jugador SET personaje = ? WHERE idJugador = ?",
                arrayOf<Any>(CatalogoPersonajes.ID_INICIAL, ID_JUGADOR)
            )
        }
    }

    /** Crea la tabla Desbloqueo y le da al jugador el personaje inicial. */
    private fun crearTablaDesbloqueo(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS Desbloqueo (
                idJugador INTEGER NOT NULL,
                personaje TEXT NOT NULL,
                fecha TEXT,
                PRIMARY KEY (idJugador, personaje),
                FOREIGN KEY (idJugador) REFERENCES Jugador(idJugador)
            )
        """)
        insertarDesbloqueo(db, CatalogoPersonajes.ID_INICIAL)
    }

    fun obtenerEstadisticas(): Estadisticas {
        readableDatabase.rawQuery(
            """SELECT nombre, personaje, puntuacion, recordMaximo, monedas,
                      tiempoJugado, partidasJugadas, personajesObtenidos
               FROM Jugador WHERE idJugador = ?""",
            arrayOf(ID_JUGADOR.toString())
        ).use { c ->
            if (!c.moveToFirst()) {
                return Estadisticas(NOMBRE_POR_DEFECTO, CatalogoPersonajes.ID_INICIAL, 0, 0, 0, 0, 0, 1)
            }
            return Estadisticas(
                nombre = c.getString(0),
                personaje = c.getString(1) ?: CatalogoPersonajes.ID_INICIAL,
                ultimaPuntuacion = c.getInt(2),
                recordMaximo = c.getInt(3),
                monedas = c.getInt(4),
                tiempoJugadoSegundos = c.getLong(5),
                partidasJugadas = c.getInt(6),
                personajesObtenidos = c.getInt(7),
            )
        }
    }

    /** Guarda una partida terminada y actualiza las estadísticas acumuladas. */
    fun registrarPartida(puntuacion: Int, duracionSegundos: Long, monedas: Int) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.insert("Partida", null, ContentValues().apply {
                put("idJugador", ID_JUGADOR)
                put("puntuacion", puntuacion)
                put("duracion", duracionSegundos)
                put("monedas", monedas)
                put("fecha", fechaActual())
            })
            db.execSQL(
                """UPDATE Jugador SET
                       puntuacion = ?,
                       recordMaximo = MAX(recordMaximo, ?),
                       monedas = monedas + ?,
                       tiempoJugado = tiempoJugado + ?,
                       partidasJugadas = partidasJugadas + 1
                   WHERE idJugador = ?""",
                arrayOf<Any>(puntuacion, puntuacion, monedas, duracionSegundos, ID_JUGADOR)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /** Sube el récord si [valor] es mayor (sirve para migrar el récord antiguo). */
    fun actualizarRecord(valor: Int) {
        writableDatabase.execSQL(
            "UPDATE Jugador SET recordMaximo = MAX(recordMaximo, ?) WHERE idJugador = ?",
            arrayOf<Any>(valor, ID_JUGADOR)
        )
    }

    // ---------- Nombre y personajes ----------

    /** Cambia el nombre del jugador (el que se edita en el Perfil). */
    fun cambiarNombre(nombre: String) {
        writableDatabase.execSQL(
            "UPDATE Jugador SET nombre = ? WHERE idJugador = ?",
            arrayOf<Any>(nombre, ID_JUGADOR)
        )
    }

    /** Guarda cuál personaje usará el jugador en la siguiente partida. */
    fun seleccionarPersonaje(idPersonaje: String) {
        writableDatabase.execSQL(
            "UPDATE Jugador SET personaje = ? WHERE idJugador = ?",
            arrayOf<Any>(idPersonaje, ID_JUGADOR)
        )
    }

    /** Ids de los personajes que el jugador ya tiene. */
    fun obtenerDesbloqueados(): Set<String> {
        val ids = mutableSetOf<String>()
        readableDatabase.rawQuery(
            "SELECT personaje FROM Desbloqueo WHERE idJugador = ?",
            arrayOf(ID_JUGADOR.toString())
        ).use { c ->
            while (c.moveToNext()) ids += c.getString(0)
        }
        return ids
    }

    /**
     * Compra un personaje: resta las monedas y lo desbloquea.
     * Todo va en una transacción para que nunca se quiten monedas sin dar el personaje.
     */
    fun comprarPersonaje(idPersonaje: String, precio: Int): ResultadoCompra {
        if (idPersonaje in obtenerDesbloqueados()) return ResultadoCompra.YA_LO_TIENE
        if (obtenerEstadisticas().monedas < precio) return ResultadoCompra.SIN_MONEDAS

        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL(
                "UPDATE Jugador SET monedas = monedas - ? WHERE idJugador = ?",
                arrayOf<Any>(precio, ID_JUGADOR)
            )
            insertarDesbloqueo(db, idPersonaje)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return ResultadoCompra.COMPRADO
    }

    /** Desbloquea un personaje gratis (se usa para el logro). Devuelve false si ya lo tenía. */
    fun regalarPersonaje(idPersonaje: String): Boolean {
        if (idPersonaje in obtenerDesbloqueados()) return false
        insertarDesbloqueo(writableDatabase, idPersonaje)
        return true
    }

    /** Agrega la fila en Desbloqueo y actualiza el contador personajesObtenidos de Jugador. */
    private fun insertarDesbloqueo(db: SQLiteDatabase, idPersonaje: String) {
        db.insertWithOnConflict("Desbloqueo", null, ContentValues().apply {
            put("idJugador", ID_JUGADOR)
            put("personaje", idPersonaje)
            put("fecha", fechaActual())
        }, SQLiteDatabase.CONFLICT_IGNORE)
        db.execSQL(
            """UPDATE Jugador SET personajesObtenidos =
                   (SELECT COUNT(*) FROM Desbloqueo WHERE idJugador = ?)
               WHERE idJugador = ?""",
            arrayOf<Any>(ID_JUGADOR, ID_JUGADOR)
        )
    }

    private fun fechaActual(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    companion object {
        private const val NOMBRE_BD = "Catastrophe.db"
        private const val VERSION = 3
        private const val ID_JUGADOR = 1
        const val NOMBRE_POR_DEFECTO = "Jugador"
        const val LARGO_MAXIMO_NOMBRE = 16
        val TOTAL_PERSONAJES = CatalogoPersonajes.todos.size
    }
}
