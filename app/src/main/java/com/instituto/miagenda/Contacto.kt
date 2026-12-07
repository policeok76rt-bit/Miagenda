package com.instituto.miagenda

import java.io.Serializable

/**
 * Modelo de datos que representa un contacto dentro de la agenda,
 * incluyendo información de identificación, contacto, categoría y notas.
 */
data class Contacto(
    val id: Long = 0,
    val nombre: String,
    val telefono: String,
    val email: String,
    val categoria: String,
    val favorito: Boolean,
    val notas: String
) : Serializable
