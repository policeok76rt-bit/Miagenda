package com.instituto.miagenda

import android.content.Context
import android.content.SharedPreferences

/**
 * Clase que gestiona la persistencia de las preferencias del usuario
 * (como el criterio de ordenación y la confirmación de borrado) mediante SharedPreferences.
 */
class PreferenciasAgenda(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("agenda_prefs", Context.MODE_PRIVATE)

    companion object {
        const val PREF_ORDEN = "pref_orden" // 0: Nombre, 1: Categoría
        const val PREF_CONFIRMAR_BORRADO = "pref_confirmar_borrado"
    }

    var ordenCategoria: Boolean
        get() = prefs.getInt(PREF_ORDEN, 0) == 1
        set(value) = prefs.edit().putInt(PREF_ORDEN, if (value) 1 else 0).apply()

    var confirmarBorrado: Boolean
        get() = prefs.getBoolean(PREF_CONFIRMAR_BORRADO, true)
        set(value) = prefs.edit().putBoolean(PREF_CONFIRMAR_BORRADO, value).apply()
}
