package com.instituto.miagenda

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.appcompat.widget.Toolbar

/**
 * Actividad de Ajustes de la aplicación.
 * Permite al usuario configurar preferencias generales como el criterio de ordenación
 * de los contactos y la confirmación antes de eliminar un contacto.
 */
class AjustesActivity : AppCompatActivity() {

    private lateinit var preferencias: PreferenciasAgenda

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ajustes)

        val toolbar = findViewById<Toolbar>(R.id.barra)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.ajustes)
        toolbar.setNavigationOnClickListener { finish() }

        preferencias = PreferenciasAgenda(this)

        val spinnerOrden = findViewById<Spinner>(R.id.spinnerOrden)
        val switchConfirmar = findViewById<SwitchCompat>(R.id.switchConfirmar)

        let {
            val ordenes = resources.getStringArray(R.array.ordenes)
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ordenes)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerOrden.adapter = adapter
        }

        spinnerOrden.setSelection(if (preferencias.ordenCategoria) 1 else 0)
        switchConfirmar.isChecked = preferencias.confirmarBorrado

        spinnerOrden.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                preferencias.ordenCategoria = (position == 1)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        switchConfirmar.setOnCheckedChangeListener { _, isChecked ->
            preferencias.confirmarBorrado = isChecked
        }
    }
}
