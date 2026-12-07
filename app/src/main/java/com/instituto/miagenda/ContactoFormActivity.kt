package com.instituto.miagenda

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

/**
 * Actividad que proporciona un formulario para la creación de un nuevo contacto
 * o la edición de uno ya existente, incluyendo validación de campos.
 */
class
ContactoFormActivity : AppCompatActivity() {

    private lateinit var repository: SqliteAgendaRepository
    private var contactoId: Long = 0L

    private lateinit var campoNombre: EditText
    private lateinit var campoTelefono: EditText
    private lateinit var campoEmail: EditText
    private lateinit var spinnerCategoria: Spinner
    private lateinit var casillaFavorito: CheckBox
    private lateinit var campoNotas: EditText
    private lateinit var botonGuardar: Button
    private lateinit var botonCancelar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacto_form)

        val toolbar = findViewById<Toolbar>(R.id.barra)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        repository = RepositoryProvider.getInstance(this)

        campoNombre = findViewById(R.id.campoNombre)
        campoTelefono = findViewById(R.id.campoTelefono)
        campoEmail = findViewById(R.id.campoEmail)
        spinnerCategoria = findViewById(R.id.spinnerCategoria)
        casillaFavorito = findViewById(R.id.casillaFavorito)
        campoNotas = findViewById(R.id.campoNotas)
        botonGuardar = findViewById(R.id.botonGuardar)
        botonCancelar = findViewById(R.id.botonCancelar)

        val categorias = resources.getStringArray(R.array.categorias)
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategoria.adapter = spinnerAdapter

        contactoId = intent.getLongExtra("contacto_id", 0L)
        if (contactoId != 0L) {
            supportActionBar?.title = getString(R.string.editar_contacto)
            val contacto = repository.obtenerContactoPorId(contactoId)
            if (contacto != null) {
                campoNombre.setText(contacto.nombre)
                campoTelefono.setText(contacto.telefono)
                campoEmail.setText(contacto.email)
                val catIndex = categorias.indexOf(contacto.categoria)
                if (catIndex >= 0) spinnerCategoria.setSelection(catIndex)
                casillaFavorito.isChecked = contacto.favorito
                campoNotas.setText(contacto.notas)
            }
        } else {
            supportActionBar?.title = getString(R.string.nuevo_contacto)
        }

        botonGuardar.setOnClickListener {
            if (validarFormulario()) {
                val nombre = campoNombre.text.toString().trim()
                val telefono = campoTelefono.text.toString().trim()
                val email = campoEmail.text.toString().trim()
                val categoria = spinnerCategoria.selectedItem.toString()
                val favorito = casillaFavorito.isChecked
                val notas = campoNotas.text.toString().trim()

                val contacto = Contacto(
                    id = contactoId,
                    nombre = nombre,
                    telefono = telefono,
                    email = email,
                    categoria = categoria,
                    favorito = favorito,
                    notas = notas
                )

                val exito = repository.guardarContacto(contacto)
                if (exito) {
                    Toast.makeText(this, R.string.contacto_guardado, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, R.string.error_persistencia, Toast.LENGTH_SHORT).show()
                }
            }
        }

        botonCancelar.setOnClickListener {
            finish()
        }
    }

    private fun validarFormulario(): Boolean {
        val nombre = campoNombre.text.toString().trim()
        val telefono = campoTelefono.text.toString().trim()
        val email = campoEmail.text.toString().trim()

        if (nombre.isEmpty()) {
            campoNombre.error = getString(R.string.error_nombre)
            campoNombre.requestFocus()
            return false
        }

        if (telefono.length != 9 || !telefono.all { it.isDigit() }) {
            campoTelefono.error = getString(R.string.error_telefono)
            campoTelefono.requestFocus()
            return false
        }

        if (email.isNotEmpty() && (!email.contains("@") || !email.contains("."))) {
            campoEmail.error = getString(R.string.error_email)
            campoEmail.requestFocus()
            return false
        }

        return true
    }
}
