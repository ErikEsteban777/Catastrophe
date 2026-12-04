package com.example.catastrophe.modelo.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Estadísticas acumuladas del jugador que se muestran en el perfil. */
data class Estadisticas(
    val nombre: String,
    val personaje: String,
    val ultimaPuntuacion: Int,
    val recordMaximo: Int,
    val monedas: Int,
    val tiempoJugadoSegundos: Long,
    val partidasJugadas: Int,
    val personajesObtenidos: Int,
)

/**
 * Base de datos local del juego.
 *  - Jugador: un único jugador con sus estadísticas acumuladas.
 *  - Partida: historial de cada partida jugada.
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

        // Jugador por defecto: empieza con el gato desbloqueado.
        db.insert("Jugador", null, ContentValues().apply {
            put("idJugador", ID_JUGADOR)
            put("nombre", "Jugador")
            put("personaje", "El Gato")
            put("personajesObtenidos", 1)
            put("fechaRegistro", fechaActual())
        })
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // La versión 1 no guardaba datos todavía, así que se puede recrear sin perder nada.
        db.execSQL("DROP TABLE IF EXISTS Partida")
        db.execSQL("DROP TABLE IF EXISTS Jugador")
        onCreate(db)
    }

    fun obtenerEstadisticas(): Estadisticas {
        readableDatabase.rawQuery(
            """SELECT nombre, personaje, puntuacion, recordMaximo, monedas,
                      tiempoJugado, partidasJugadas, personajesObtenidos
               FROM Jugador WHERE idJugador = ?""",
            arrayOf(ID_JUGADOR.toString())
        ).use { c ->
            if (!c.moveToFirst()) return Estadisticas("Jugador", "El Gato", 0, 0, 0, 0, 0, 1)
            return Estadisticas(
                nombre = c.getString(0),
                personaje = c.getString(1) ?: "El Gato",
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

    private fun fechaActual(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    companion object {
        private const val NOMBRE_BD = "Catastrophe.db"
        private const val VERSION = 2
        private const val ID_JUGADOR = 1
        const val TOTAL_PERSONAJES = 4
    }
}
