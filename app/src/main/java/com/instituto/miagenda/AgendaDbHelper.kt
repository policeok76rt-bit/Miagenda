package com.instituto.miagenda

import android.content.Context // Importa Context para acceder al entorno de la aplicación y crear la base de datos
import android.database.sqlite.SQLiteDatabase // Importa SQLiteDatabase para ejecutar sentencias SQL en la base de datos
import android.database.sqlite.SQLiteOpenHelper // Importa SQLiteOpenHelper para gestionar la creación y versiones de la BD SQLite

/**
 * Ayudante de base de datos SQLite para la gestión de la agenda de contactos.
 * Se encarga de la creación inicial y actualización de la tabla de contactos.
 */
class AgendaDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    // Bloque companion object para definir constantes estáticas accesibles en toda la app
    companion object {
        const val DATABASE_NAME = "agenda.db" // Nombre del archivo físico de la base de datos en el dispositivo
        const val DATABASE_VERSION = 1 // Versión actual de la base de datos (se incrementa si cambia el esquema)

        const val TABLE_CONTACTOS = "contactos" // Nombre de la tabla principal de contactos
        const val COLUMN_ID = "id" // Columna de identificación única (clave primaria)
        const val COLUMN_NOMBRE = "nombre" // Columna para el nombre del contacto
        const val COLUMN_TELEFONO = "telefono" // Columna para el teléfono del contacto
        const val COLUMN_EMAIL = "email" // Columna para el correo electrónico
        const val COLUMN_CATEGORIA = "categoria" // Columna para la categoría (ej. Familia, Trabajo, etc.)
        const val COLUMN_FAVORITO = "favorito" // Columna booleana (1 o 0) para indicar si es favorito
        const val COLUMN_NOTAS = "notas" // Columna para notas adicionales del contacto
    }

    // Método que se ejecuta automáticamente la primera vez que se crea la base de datos en el dispositivo
    override fun onCreate(db: SQLiteDatabase) {
        // Variable que almacena la sentencia SQL DDL para crear la tabla con sus campos y restricciones
        val createTableQuery = """
            CREATE TABLE $TABLE_CONTACTOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOMBRE TEXT NOT NULL,
                $COLUMN_TELEFONO TEXT NOT NULL,
                $COLUMN_EMAIL TEXT,
                $COLUMN_CATEGORIA TEXT NOT NULL,
                $COLUMN_FAVORITO INTEGER NOT NULL,
                $COLUMN_NOTAS TEXT
            )
        """.trimIndent()
        // Ejecuta la sentencia SQL en la base de datos proporcionada
        db.execSQL(createTableQuery)
    }

    // Método que se ejecuta automáticamente cuando se detecta una versión de base de datos superior (DATABASE_VERSION)
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Elimina la tabla anterior si ya existe para evitar conflictos de estructura
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONTACTOS")
        // Vuelve a llamar a onCreate para recrear la tabla con la nueva estructura
        onCreate(db)
    }

    // Método que gestiona de manera segura los casos en que la versión guardada en el dispositivo es superior
    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onUpgrade(db, oldVersion, newVersion)
    }
}
