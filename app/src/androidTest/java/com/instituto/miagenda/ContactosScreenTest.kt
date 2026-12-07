package com.instituto.miagenda

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.instituto.miagenda.ui.ContactosScreen
import com.instituto.miagenda.ui.ContactosUiState
import com.instituto.miagenda.ui.theme.MiAgendaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de UI con Jetpack Compose para la pantalla de contactos.
 */
class ContactosScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val ana = Contacto(
        id = 1,
        nombre = "Ana Pérez",
        telefono = "600111222",
        email = "ana@mail.com",
        categoria = "Familia",
        favorito = true,
        notas = ""
    )

    @Test
    fun conContactos_muestraNombres() {
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    state = ContactosUiState.Success(
                        contactos = listOf(ana),
                        detalleCategorias = "Familia: 1"
                    ),
                    onContactoClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Ana Pérez").assertIsDisplayed()
    }

    @Test
    fun listaVacia_muestraMensaje() {
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    state = ContactosUiState.Success(
                        contactos = emptyList(),
                        detalleCategorias = ""
                    ),
                    onContactoClick = {}
                )
            }
        }
        composeRule.onNodeWithText("Aún no tienes contactos").assertIsDisplayed()
    }

    @Test
    fun clicEnContacto_invocaCallback() {
        var recibido: Contacto? = null
        composeRule.setContent {
            MiAgendaTheme {
                ContactosScreen(
                    state = ContactosUiState.Success(
                        contactos = listOf(ana),
                        detalleCategorias = "Familia: 1"
                    ),
                    onContactoClick = { recibido = it }
                )
            }
        }
        composeRule.onNodeWithText("Ana Pérez").performClick()
        assertEquals(ana, recibido)
    }
}
