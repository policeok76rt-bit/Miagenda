package com.instituto.miagenda.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.instituto.miagenda.Contacto
import com.instituto.miagenda.ui.theme.MiAgendaTheme

sealed interface ContactosUiState {
    data object Loading : ContactosUiState
    data class Error(val mensaje: String) : ContactosUiState
    data class Success(val contactos: List<Contacto>, val detalleCategorias: String) : ContactosUiState
}

/**
 * Pantalla principal en Compose que muestra la lista de contactos con LazyColumn,
 * soportando clic corto para ver detalles y clic largo para editar, con insets seguros de navegación.
 */
@Composable
fun ContactosScreen(
    state: ContactosUiState,
    onContactoClick: (Contacto) -> Unit,
    onContactoLongClick: (Contacto) -> Unit = {},
    modifier: Modifier = Modifier
) {
    when (state) {
        is ContactosUiState.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        is ContactosUiState.Error -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Text(state.mensaje, color = MaterialTheme.colorScheme.error)
        }
        is ContactosUiState.Success -> {
            if (state.contactos.isEmpty()) {
                Box(modifier.fillMaxSize(), Alignment.Center) {
                    Text("Aún no tienes contactos")
                }
            } else {
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    item {
                        CabeceraAgenda(
                            total = state.contactos.size,
                            detalleCategorias = state.detalleCategorias
                        )
                    }
                    items(state.contactos, key = { it.id }) { contacto ->
                        ContactoItem(
                            contacto = contacto,
                            onClick = onContactoClick,
                            onLongClick = onContactoLongClick
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactosScreenPreview() {
    MiAgendaTheme {
        ContactosScreen(
            state = ContactosUiState.Success(
                contactos = listOf(
                    Contacto(1, "Ana Pérez", "600111222", "ana@mail.com", "Familia", true, ""),
                    Contacto(2, "Luis Gómez", "600333444", "luis@mail.com", "Trabajo", false, ""),
                    Contacto(3, "Marta Ruiz", "600555666", "marta@mail.com", "Amigos", true, "")
                ),
                detalleCategorias = "Familia: 1, Trabajo: 1, Amigos: 1"
            ),
            onContactoClick = {},
            onContactoLongClick = {}
        )
    }
}
