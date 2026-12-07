package com.instituto.miagenda

import android.content.ContentValues // Importa ContentValues para almacenar pares clave-valor al insertar/actualizar datos en SQLite
import android.content.Context // Importa Context para acceder al entorno de la aplicación y recursos del sistema
import android.database.sqlite.SQLiteException // Importa SQLiteException para capturar errores y excepciones de la base de datos

/**
 * Repositorio encargado de gestionar las operaciones de persistencia y consultas
 * de contactos en la base de datos SQLite (CRUD completo).
 */
class SqliteAgendaRepository(context: Context) {

    // Inicializa el ayudante de base de datos AgendaDbHelper pasando el contexto recibido
    private val dbHelper = AgendaDbHelper(context)

    /** Libera la conexión cuando el propietario del repositorio deja de usarlo. */
    fun cerrar() {
        dbHelper.close()
    }

    /**
     * Obtiene una lista de contactos filtrada por nombre, por favoritos y ordenada según la preferencia.
     */
    fun     obtenerContactos(filtroNombre: String?, soloFavoritos: Boolean, ordenCategoria: Boolean): List<Contacto> {
        // Crea una lista mutable vacía donde se almacenarán los contactos recuperados de la BD
        val lista = mutableListOf<Contacto>()

        // Obtiene una instancia de la base de datos en modo lectura (readableDatabase)
        val db = dbHelper.readableDatabase

        // Crea una lista mutable para acumular las condiciones de filtrado (cláusula WHERE)
        val selectionList = mutableListOf<String>()

        // Crea una lista mutable para acumular los valores/argumentos correspondientes a las condiciones
        val selectionArgsList = mutableListOf<String>()

        // Comprueba si el filtro de nombre no es nulo ni está vacío
        if (!filtroNombre.isNullOrBlank()) {
            // Añade la condición SQL de búsqueda por aproximación (LIKE) usando un marcador '?'
            selectionList.add("${AgendaDbHelper.COLUMN_NOMBRE} LIKE ?")
            // Añade el texto de búsqueda rodeado de '%' para buscar coincidencias parciales
            selectionArgsList.add("%$filtroNombre%")
        }

        // Comprueba si el interruptor de solo favoritos está activado
        if (soloFavoritos) {
            // Añade la condición SQL para filtrar únicamente los contactos marcados como favoritos (1)
            selectionList.add("${AgendaDbHelper.COLUMN_FAVORITO} = 1")
        }

        // Si hay condiciones en la lista, las une con "AND"; de lo contrario, establece la selección como nula
        val selection = if (selectionList.isNotEmpty()) selectionList.joinToString(" AND ") else null

        // Si hay argumentos, los convierte a un arreglo de Strings; de lo contrario, establece los argumentos como nulos
        val selectionArgs = if (selectionArgsList.isNotEmpty()) selectionArgsList.toTypedArray() else null

        // Define la regla de ordenación (ORDER BY) según la preferencia del usuario (por categoría o por nombre)
        val orderBy = if (ordenCategoria) {
            "${AgendaDbHelper.COLUMN_CATEGORIA} ASC, ${AgendaDbHelper.COLUMN_NOMBRE} ASC"
        } else {
            "${AgendaDbHelper.COLUMN_NOMBRE} ASC"
        }

        // Bloque try-catch para manejar posibles errores o excepciones durante la consulta SQLite
        try {
            // Ejecuta la consulta en la base de datos y utiliza '.use' para cerrar el cursor automáticamente al finalizar
            db.query(
                AgendaDbHelper.TABLE_CONTACTOS, // Nombre de la tabla
                null,                           // Columnas a devolver (null = todas)
                selection,                      // Cláusula WHERE construida dinámicamente
                selectionArgs,                  // Argumentos para la cláusula WHERE
                null,                           // GROUP BY
                null,                           // HAVING
                orderBy                         // ORDER BY
            ).use { cursor ->
                // Obtiene el índice numérico de la columna ID
                val idIdx = cursor.getColumnIndex(AgendaDbHelper.COLUMN_ID)
                // Obtiene el índice numérico de la columna Nombre
                val nombreIdx = cursor.getColumnIndex(AgendaDbHelper.COLUMN_NOMBRE)
                // Obtiene el índice numérico de la columna Teléfono
                val telefonoIdx = cursor.getColumnIndex(AgendaDbHelper.COLUMN_TELEFONO)
                // Obtiene el índice numérico de la columna Email
                val emailIdx = cursor.getColumnIndex(AgendaDbHelper.COLUMN_EMAIL)
                // Obtiene el índice numérico de la columna Categoría
                val categoriaIdx = cursor.getColumnIndex(AgendaDbHelper.COLUMN_CATEGORIA)
                // Obtiene el índice numérico de la columna Favorito
                val favoritoIdx = cursor.getColumnIndex(AgendaDbHelper.COLUMN_FAVORITO)
                // Obtiene el índice numérico de la columna Notas
                val notasIdx = cursor.getColumnIndex(AgendaDbHelper.COLUMN_NOTAS)

                // Bucle para recorrer cada registro devuelto por el cursor mientras haya filas siguientes
                while (cursor.moveToNext()) {
                    // Crea un objeto Contacto extrayendo los valores de cada columna usando sus índices
                    val contacto = Contacto(
                        id = cursor.getLong(idIdx),
                        nombre = cursor.getString(nombreIdx) ?: "",
                        telefono = cursor.getString(telefonoIdx) ?: "",
                        email = cursor.getString(emailIdx) ?: "",
                        categoria = cursor.getString(categoriaIdx) ?: "Otros",
                        favorito = cursor.getInt(favoritoIdx) == 1,
                        notas = cursor.getString(notasIdx) ?: ""
                    )
                    // Añade el contacto creado a la lista resultante
                    lista.add(contacto)
                }
            }
        } catch (e: SQLiteException) {
            // Imprime la traza del error en caso de que ocurra una excepción en SQLite
            e.printStackTrace()
        }
        // Retorna la lista con todos los contactos encontrados
        return lista
    }

    /**
     * Busca y retorna un contacto específico según su ID único.
     */
    fun obtenerContactoPorId(id: Long): Contacto? {
        // Obtiene una instancia de lectura de la base de datos
        val db = dbHelper.readableDatabase
        try {
            // Realiza la consulta filtrando exactamente por el ID proporcionado
            db.query(
                AgendaDbHelper.TABLE_CONTACTOS,
                null,
                "${AgendaDbHelper.COLUMN_ID} = ?",
                arrayOf(id.toString()),
                null, null, null
            ).use { cursor ->
                // Si el cursor encuentra al menos un registro
                if (cursor.moveToFirst()) {
                    // Retorna un objeto Contacto construido con los datos de ese registro
                    return Contacto(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_ID)),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_NOMBRE)) ?: "",
                        telefono = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_TELEFONO)) ?: "",
                        email = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_EMAIL)) ?: "",
                        categoria = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_CATEGORIA)) ?: "Otros",
                        favorito = cursor.getInt(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_FAVORITO)) == 1,
                        notas = cursor.getString(cursor.getColumnIndexOrThrow(AgendaDbHelper.COLUMN_NOTAS)) ?: ""
                    )
                }
            }
        } catch (e: SQLiteException) {
            // Imprime la traza si ocurre un error SQLite
            e.printStackTrace()
        }
        // Retorna null si no se encontró ningún contacto con ese ID o hubo un error
        return null
    }

    /**
     * Guarda un contacto (inserta uno nuevo si el ID es 0 o actualiza uno existente).
     */
    fun guardarContacto(contacto: Contacto): Boolean {
        // Obtiene una instancia de escritura de la base de datos
        val db = dbHelper.writableDatabase

        // Empaqueta los datos del objeto Contacto en un contenedor ContentValues (clave-valor)
        val values = ContentValues().apply {
            put(AgendaDbHelper.COLUMN_NOMBRE, contacto.nombre)
            put(AgendaDbHelper.COLUMN_TELEFONO, contacto.telefono)
            put(AgendaDbHelper.COLUMN_EMAIL, contacto.email)
            put(AgendaDbHelper.COLUMN_CATEGORIA, contacto.categoria)
            put(AgendaDbHelper.COLUMN_FAVORITO, if (contacto.favorito) 1 else 0) // Convierte booleano a entero (1 o 0)
            put(AgendaDbHelper.COLUMN_NOTAS, contacto.notas)
        }

        // Intenta realizar la operación de inserción o actualización de manera segura
        return try {
            if (contacto.id == 0L) {
                // Si el ID es 0, inserta un nuevo registro en la tabla y obtiene el nuevo ID asignado
                val newId = db.insert(AgendaDbHelper.TABLE_CONTACTOS, null, values)
                // Retorna true si la inserción fue exitosa (newId distinto de -1)
                newId != -1L
            } else {
                // Si el ID es distinto de 0, actualiza el registro existente que coincida con ese ID
                val rows = db.update(
                    AgendaDbHelper.TABLE_CONTACTOS,
                    values,
                    "${AgendaDbHelper.COLUMN_ID} = ?",
                    arrayOf(contacto.id.toString())
                )
                // Retorna true si se actualizó al menos una fila (rows mayor que 0)
                rows > 0
            }
        } catch (e: SQLiteException) {
            // Imprime la traza de error y retorna false si falla
            e.printStackTrace()
            false
        }
    }

    /**
     * Elimina un contacto de la base de datos utilizando su ID único.
     */
    fun eliminarContacto(id: Long): Boolean {
        // Obtiene una instancia de escritura de la base de datos
        val db = dbHelper.writableDatabase
        return try {
            // Ejecuta la sentencia DELETE en la tabla filtrando por el ID del contacto
            val rows = db.delete(
                AgendaDbHelper.TABLE_CONTACTOS,
                "${AgendaDbHelper.COLUMN_ID} = ?",
                arrayOf(id.toString())
            )
            // Retorna true si se borró con éxito al menos una fila
            rows > 0
        } catch (e: SQLiteException) {
            // Imprime la traza de error y retorna false si falla
            e.printStackTrace()
            false
        }
    }
}

/**
 * Proveedor Singleton para instanciar y compartir de forma segura
 * una única instancia de SqliteAgendaRepository utilizando el contexto de la aplicación.
 */
object RepositoryProvider {
    // Variable volátil para almacenar la única instancia del repositorio y garantizar visibilidad entre hilos
    @Volatile
    private var instance: SqliteAgendaRepository? = null

    /**
     * Retorna la instancia única del repositorio (Singleton), creándola de forma segura si aún no existe.
     */
    fun getInstance(context: Context): SqliteAgendaRepository {
        return instance ?: synchronized(this) {
            instance ?: SqliteAgendaRepository(context.applicationContext).also { instance = it }
        }
    }
}
