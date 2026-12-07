package com.instituto.miagenda.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.instituto.miagenda.ui.theme.MiAgendaTheme

/**
 * Componente ejecutable en Compose que muestra la cabecera con el conteo de contactos.
 */
@Composable
fun CabeceraAgenda(
    total: Int,
    detalleCategorias: String = "",
    modifier: Modifier = Modifier
) {
    val texto = if (detalleCategorias.isNotBlank()) {
        "Contactos guardados: $total ($detalleCategorias)"
    } else {
        "Contactos guardados: $total"
    }

    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .padding(16.dp)
            .semantics { heading() }
    )
}

@Preview(showBackground = true)
@Composable
private fun CabeceraAgendaPreview() {
    MiAgendaTheme {
        CabeceraAgenda(total = 3, detalleCategorias = "Familia: 2, Trabajo: 1")
    }
}
