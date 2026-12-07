package com.instituto.miagenda.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.instituto.miagenda.Contacto
import com.instituto.miagenda.ui.theme.MiAgendaTheme

/**
 * Pantalla de detalle de un contacto en MODO SOLO LECTURA construida en Jetpack Compose.
 * Muestra la información del contacto y ofrece botones para llamar, enviar correo, editar o borrar.
 */
@Composable
fun DetalleContactoScreen(
    contacto: Contacto,
    onEditar: (Contacto) -> Unit,
    onBorrar: (Contacto) -> Unit,
    onLlamar: (String) -> Unit = {},
    onCorreo: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabecera con avatar e inicial
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contacto.nombre.take(1).uppercase(),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Text(
            text = contacto.nombre,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        if (contacto.favorito) {
            Text(
                text = "★ Contacto Favorito",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        // Tarjeta con los datos en solo lectura
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoDetalle(etiqueta = "Teléfono", valor = contacto.telefono)
                HorizontalDivider()
                CampoDetalle(
                    etiqueta = "Email",
                    valor = contacto.email.ifBlank { "Sin correo electrónico" }
                )
                HorizontalDivider()
                CampoDetalle(etiqueta = "Categoría", valor = contacto.categoria)
                HorizontalDivider()
                CampoDetalle(
                    etiqueta = "Notas",
                    valor = contacto.notas.ifBlank { "Sin notas adicionales" }
                )
            }
        }

        // Acciones directas: Llamar y Enviar Correo
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { onLlamar(contacto.telefono) },
                enabled = contacto.telefono.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Text("📞 Llamar")
            }
            Button(
                onClick = { onCorreo(contacto.email) },
                enabled = contacto.email.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Text("✉️ Correo")
            }
        }

        // Acciones de gestión: Editar y Borrar
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { onEditar(contacto) },
                modifier = Modifier.weight(1f)
            ) {
                Text("✏️ Editar")
            }
            OutlinedButton(
                onClick = { onBorrar(contacto) },
                modifier = Modifier.weight(1f)
            ) {
                Text("🗑️ Borrar")
            }
        }
    }
}

@Composable
private fun CampoDetalle(etiqueta: String, valor: String) {
    Column {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetalleContactoPreview() {
    MiAgendaTheme {
        DetalleContactoScreen(
            contacto = Contacto(
                id = 1,
                nombre = "Ana Pérez",
                telefono = "600111222",
                email = "ana@mail.com",
                categoria = "Familia",
                favorito = true,
                notas = "Nota de ejemplo"
            ),
            onEditar = {},
            onBorrar = {},
            onLlamar = {},
            onCorreo = {}
        )
    }
}
