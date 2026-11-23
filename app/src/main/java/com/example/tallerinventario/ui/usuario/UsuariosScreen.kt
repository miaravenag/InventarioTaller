package com.example.tallerinventario.ui.usuario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.tallerinventario.model.Rol
import com.example.tallerinventario.model.Usuario
import com.example.tallerinventario.ui.theme.appTopBarColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(
    viewModel: UsuariosViewModel,
    usuarioActual: Usuario?,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = appTopBarColors(),
                title = { Text("Gestión de usuarios", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::nuevo,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo usuario") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            estado.error?.let {
                item {
                    Column {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = viewModel::cargar) { Text("Reintentar") }
                    }
                }
            }
            estado.mensaje?.let {
                item { Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium) }
            }

            items(estado.usuarios, key = { it.id }) { usuario ->
                val esYo = usuario.id == usuarioActual?.id
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                if (esYo) "${usuario.nombre} (tú)" else usuario.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "@${usuario.usuario} · ${usuario.rol.etiqueta}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.editar(usuario) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                        // No puedes eliminar tu propia cuenta
                        IconButton(onClick = { porEliminar = usuario }, enabled = !esYo) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            }
        }
    }

    estado.formulario?.let { formulario ->
        DialogUsuario(
            formulario = formulario,
            viewModel = viewModel
        )
    }

    porEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar a ${usuario.nombre} (@${usuario.usuario})? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(usuario.id)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DialogUsuario(formulario: FormularioUsuario, viewModel: UsuariosViewModel) {
    AlertDialog(
        onDismissRequest = viewModel::cerrarFormulario,
        title = { Text(if (formulario.esNuevo) "Nuevo usuario" else "Editar usuario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = formulario.usuario,
                    onValueChange = viewModel::onUsuarioChange,
                    label = { Text("Usuario") },
                    enabled = formulario.esNuevo,          // el nombre de usuario no se cambia
                    isError = formulario.usuarioError != null,
                    supportingText = { Text(formulario.usuarioError ?: "") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = formulario.nombre,
                    onValueChange = viewModel::onNombreChange,
                    label = { Text("Nombre") },
                    isError = formulario.nombreError != null,
                    supportingText = { Text(formulario.nombreError ?: "") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = formulario.clave,
                    onValueChange = viewModel::onClaveChange,
                    label = { Text(if (formulario.esNuevo) "Clave" else "Nueva clave (opcional)") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = formulario.claveError != null,
                    supportingText = { Text(formulario.claveError ?: "") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Rol.entries.forEach { rol ->
                        FilterChip(
                            selected = formulario.rol == rol,
                            onClick = { viewModel.onRolChange(rol) },
                            label = { Text(rol.etiqueta) }
                        )
                    }
                }
                formulario.errorServidor?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = viewModel::guardar, enabled = !formulario.guardando) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = viewModel::cerrarFormulario) { Text("Cancelar") }
        }
    )
}
