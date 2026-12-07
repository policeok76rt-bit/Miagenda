package com.instituto.miagenda

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.instituto.miagenda.ui.DetalleContactoScreen
import com.instituto.miagenda.ui.theme.MiAgendaTheme

/**
 * Actividad encargada de mostrar el detalle completo de un contacto en modo SOLO LECTURA,
 * con botones para llamar, enviar correo, abrir el formulario de edición o eliminar el contacto.
 */
class ContactoDetalleActivity : AppCompatActivity() {

    private lateinit var repository: SqliteAgendaRepository
    private var contactoId: Long = 0L
    private var contactoActual: Contacto? = null
    private lateinit var composeDetalle: ComposeView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacto_detalle)

        val toolbar = findViewById<Toolbar>(R.id.barra)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.detalle_contacto)
        toolbar.setNavigationOnClickListener { finish() }

        repository = RepositoryProvider.getInstance(this)
        contactoId = intent.getLongExtra("contacto_id", 0L)

        composeDetalle = findViewById(R.id.composeDetalle)
        composeDetalle.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
    }

    override fun onResume() {
        super.onResume()
        cargarContacto()
    }

    private fun cargarContacto() {
        contactoActual = repository.obtenerContactoPorId(contactoId)
        val actual = contactoActual
        if (actual != null) {
            composeDetalle.setContent {
                MiAgendaTheme {
                    DetalleContactoScreen(
                        contacto = actual,
                        onEditar = { contacto ->
                            val intent = Intent(this, ContactoFormActivity::class.java).apply {
                                putExtra("contacto_id", contacto.id)
                            }
                            startActivity(intent)
                        },
                        onBorrar = { contacto ->
                            confirmarYEliminar(contacto)
                        },
                        onLlamar = { numeroTelefono ->
                            if (numeroTelefono.isNotBlank()) {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", numeroTelefono, null))
                                try {
                                    startActivity(intent)
                                } catch (e: ActivityNotFoundException) {
                                    Toast.makeText(this, R.string.sin_marcador, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onCorreo = { direccionEmail ->
                            if (direccionEmail.isNotBlank()) {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", direccionEmail, null))
                                try {
                                    startActivity(intent)
                                } catch (e: ActivityNotFoundException) {
                                    Toast.makeText(this, R.string.sin_app_correo, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        } else {
            Toast.makeText(this, R.string.contacto_no_encontrado, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun confirmarYEliminar(contacto: Contacto) {
        val preferencias = PreferenciasAgenda(this)
        if (preferencias.confirmarBorrado) {
            AlertDialog.Builder(this)
                .setTitle(R.string.eliminar)
                .setMessage(getString(R.string.confirmar_eliminacion, contacto.nombre))
                .setPositiveButton(R.string.si) { _, _ ->
                    eliminarContactoReal(contacto.id)
                }
                .setNegativeButton(R.string.no, null)
                .show()
        } else {
            eliminarContactoReal(contacto.id)
        }
    }

    private fun eliminarContactoReal(id: Long) {
        val exito = repository.eliminarContacto(id)
        if (exito) {
            Toast.makeText(this, R.string.contacto_eliminado, Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, R.string.error_persistencia, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_contacto, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.accionEditar -> {
                contactoActual?.let { c ->
                    val intent = Intent(this, ContactoFormActivity::class.java).apply {
                        putExtra("contacto_id", c.id)
                    }
                    startActivity(intent)
                }
                true
            }
            R.id.accionEliminar -> {
                contactoActual?.let { c -> confirmarYEliminar(c) }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
