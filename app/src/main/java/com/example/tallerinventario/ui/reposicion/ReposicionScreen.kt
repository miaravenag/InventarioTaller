package com.example.tallerinventario.ui.reposicion

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tallerinventario.model.GrupoReposicion
import com.example.tallerinventario.ui.theme.appTopBarColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReposicionScreen(
    viewModel: ReposicionViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = appTopBarColors(),
                title = { Text("Reposición", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (estado.cargando) {
                item { CircularProgressIndicator() }
            }

            estado.error?.let { mensaje ->
                item {
                    Column {
                        Text(mensaje, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = viewModel::cargarProveedores) { Text("Reintentar") }
                    }
                }
            }

            if (estado.grupos.isEmpty() && !estado.cargando) {
                item {
                    Text(
                        "No hay productos agotados ni bajo el mínimo.",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            items(estado.grupos, key = { it.proveedor.id }) { grupo ->
                GrupoCard(grupo = grupo, onPrepararCorreo = { abrirCorreo(context, grupo) })
            }
        }
    }
}

@Composable
private fun GrupoCard(grupo: GrupoReposicion, onPrepararCorreo: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(grupo.proveedor.nombreComercial, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                if (grupo.proveedor.correo.isBlank()) "Sin correo disponible" else grupo.proveedor.correo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            grupo.productos.forEach { producto ->
                Text(
                    "• ${producto.nombre} (${producto.codigo})",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "   Stock ${producto.cantidad} / mínimo ${producto.stockMinimo}  →  sugerido: ${producto.cantidadSugerida}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onPrepararCorreo,
                enabled = grupo.proveedor.correo.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Preparar correo")
            }
        }
    }
}

/** Abre el cliente de correo con el borrador. NO se envía nada automáticamente. */
private fun abrirCorreo(context: Context, grupo: GrupoReposicion) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(grupo.proveedor.correo))
        putExtra(Intent.EXTRA_SUBJECT, grupo.asunto)
        putExtra(Intent.EXTRA_TEXT, grupo.cuerpo)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay una app de correo instalada", Toast.LENGTH_LONG).show()
    }
}
