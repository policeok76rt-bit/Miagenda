package com.instituto.miagenda

import android.content.Context
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Prueba el repositorio de la app con SQLite, sin sustituirlo por mocks. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SqliteAgendaRepositoryTest {
    private lateinit var context: Context
    private lateinit var repository: SqliteAgendaRepository

    @Before
    fun prepararBaseDeDatosVacia() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(AgendaDbHelper.DATABASE_NAME)
        repository = SqliteAgendaRepository(context)
    }

    @After
    fun limpiarBaseDeDatos() {
        repository.cerrar()
        context.deleteDatabase(AgendaDbHelper.DATABASE_NAME)
    }

    @Test
    fun crearContacto_guardaTodosLosCamposYPermaneceAlReabrir() {
        val contacto = contactoDePrueba("Ana Pérez", "600111222")
        assertTrue(repository.obtenerContactos(null, false, false).isEmpty())

        assertTrue(repository.guardarContacto(contacto))
        reabrirRepositorio()

        val contactos = repository.obtenerContactos(null, false, false)
        assertEquals(1, contactos.size)
        val guardado = contactos.single()
        assertTrue("SQLite debe asignar un ID", guardado.id > 0)
        assertEquals(contacto.copy(id = guardado.id), guardado)
        assertEquals(guardado, repository.obtenerContactoPorId(guardado.id))
    }

    @Test
    fun eliminarContacto_loBorraYConservaLosDemasAlReabrir() {
        assertTrue(repository.guardarContacto(contactoDePrueba("Ana Pérez", "600111222")))
        assertTrue(repository.guardarContacto(contactoDePrueba("Luis Gómez", "600333444")))
        val contactos = repository.obtenerContactos(null, false, false)
        val ana = contactos.single { it.nombre == "Ana Pérez" }
        val luis = contactos.single { it.nombre == "Luis Gómez" }

        assertTrue(repository.eliminarContacto(ana.id))
        reabrirRepositorio()

        assertNull(repository.obtenerContactoPorId(ana.id))
        assertEquals(listOf(luis), repository.obtenerContactos(null, false, false))
        assertEquals(luis, repository.obtenerContactoPorId(luis.id))
        assertFalse("No se puede borrar dos veces el mismo contacto", repository.eliminarContacto(ana.id))
    }

    private fun reabrirRepositorio() {
        repository.cerrar()
        repository = SqliteAgendaRepository(context)
    }

    private fun contactoDePrueba(nombre: String, telefono: String) = Contacto(
        nombre = nombre,
        telefono = telefono,
        email = "contacto@example.com",
        categoria = "Familia",
        favorito = true,
        notas = "Contacto de prueba con acentos: reunión"
    )
}
