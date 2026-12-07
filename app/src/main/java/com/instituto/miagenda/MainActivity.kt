package com.instituto.miagenda

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.appcompat.widget.Toolbar
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.instituto.miagenda.ui.ContactosScreen
import com.instituto.miagenda.ui.ContactosUiState
import com.instituto.miagenda.ui.theme.MiAgendaTheme

/**
 * Actividad principal de la aplicación de agenda.
 * Integra la pantalla de lista de contactos migrada a Jetpack Compose a través de ComposeView.
 * Soporta toque corto (ver detalles) y toque largo (editar directamente).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var repository: SqliteAgendaRepository
    private lateinit var preferencias: PreferenciasAgenda

    private lateinit var campoBusqueda: EditText
    private lateinit var botonBuscar: Button
    private lateinit var switchFavoritos: SwitchCompat
    private lateinit var composeList: ComposeView
    private lateinit var botonAnadir: Button

    private var filtroBusqueda: String = ""
    private var soloFavoritos: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.barra)
        setSupportActionBar(toolbar)

        repository = RepositoryProvider.getInstance(this)
        preferencias = PreferenciasAgenda(this)

        campoBusqueda = findViewById(R.id.campoBusqueda)
        botonBuscar = findViewById(R.id.botonBuscar)
        switchFavoritos = findViewById(R.id.switchFavoritos)
        composeList = findViewById(R.id.composeList)
        botonAnadir = findViewById(R.id.botonAnadir)

        if (savedInstanceState != null) {
            filtroBusqueda = savedInstanceState.getString("filtro_busqueda", "")
            soloFavoritos = savedInstanceState.getBoolean("solo_favoritos", false)
            campoBusqueda.setText(filtroBusqueda)
            switchFavoritos.isChecked = soloFavoritos
        }

        composeList.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )

        botonBuscar.setOnClickListener {
            filtroBusqueda = campoBusqueda.text.toString().trim()
            cargarContactos()
        }

        campoBusqueda.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtroBusqueda = s?.toString()?.trim() ?: ""
                cargarContactos()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        switchFavoritos.setOnCheckedChangeListener { _, isChecked ->
            soloFavoritos = isChecked
            cargarContactos()
        }

        botonAnadir.setOnClickListener {
            val intent = Intent(this, ContactoFormActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        cargarContactos()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("filtro_busqueda", filtroBusqueda)
        outState.putBoolean("solo_favoritos", soloFavoritos)
    }

    private fun cargarContactos() {
        val ordenCategoria = preferencias.ordenCategoria
        val contactos = repository.obtenerContactos(filtroBusqueda, soloFavoritos, ordenCategoria)

        val porCategoria = contactos.groupingBy { it.categoria }.eachCount()
        val detalleCat = if (porCategoria.isNotEmpty()) {
            porCategoria.entries.joinToString(", ") { "${it.key}: ${it.value}" }
        } else {
            ""
        }

        composeList.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    state = ContactosUiState.Success(
                        contactos = contactos,
                        detalleCategorias = detalleCat
                    ),
                    onContactoClick = { contacto ->
                        // 1 Toque (Clic corto): Abrir pantalla de detalles
                        val intent = Intent(this, ContactoDetalleActivity::class.java).apply {
                            putExtra("contacto_id", contacto.id)
                        }
                        startActivity(intent)
                    },
                    onContactoLongClick = { contacto ->
                        // Mantener pulsado (Clic largo): Abrir pantalla de edición directamente
                        val intent = Intent(this, ContactoFormActivity::class.java).apply {
                            putExtra("contacto_id", contacto.id)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_principal, menu)
        val ordenCategoria = preferencias.ordenCategoria
        if (ordenCategoria) {
            menu?.findItem(R.id.ordenCategoria)?.isChecked = true
        } else {
            menu?.findItem(R.id.ordenNombre)?.isChecked = true
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.ordenNombre -> {
                preferencias.ordenCategoria = false
                item.isChecked = true
                cargarContactos()
                true
            }
            R.id.ordenCategoria -> {
                preferencias.ordenCategoria = true
                item.isChecked = true
                cargarContactos()
                true
            }
            R.id.accionAjustes -> {
                val intent = Intent(this, AjustesActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
