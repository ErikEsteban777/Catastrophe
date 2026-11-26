package com.example.catastrophe.modelo.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class Basedatos(context: Context) :
    SQLiteOpenHelper(context, "Catastrophe.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE Jugador (
                idJugador INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                personaje TEXT,
                puntuacion INTEGER DEFAULT 0,
                recordMaximo INTEGER DEFAULT 0,
                fechaRegistro TEXT
            )
        """)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
    }
}