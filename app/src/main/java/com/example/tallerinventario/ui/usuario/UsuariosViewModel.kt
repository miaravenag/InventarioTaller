package com.example.tallerinventario.ui.usuario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tallerinventario.data.repository.UsuarioRepository
import com.example.tallerinventario.model.CrearUsuarioRequest
import com.example.tallerinventario.model.EditarUsuarioRequest
import com.example.tallerinventario.model.Rol
import com.example.tallerinventario.model.Usuario
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

/** Datos del cuadro de diálogo de crear / editar usuario. */
data class FormularioUsuario(
    val id: Long = 0,                       // 0 = usuario nuevo
    val usuario: String = "",
    val nombre: String = "",
    val clave: String = "",
    val rol: Rol = Rol.USUARIO,
    val usuarioError: String? = null,
    val nombreError: String? = null,
    val claveError: String? = null,
    val errorServidor: String? = null,
    val guardando: Boolean = false
) {
    val esNuevo: Boolean get() = id == 0L
}

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val mensaje: String? = null,
    val formulario: FormularioUsuario? = null      // null = cuadro cerrado
)

class UsuariosViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(UsuariosUiState())
    val estado: StateFlow<UsuariosUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    /** GET al microservicio de usuarios. */
    fun cargar() {
        viewModelScope.launch {
            try {
                val lista = repository.listar()
                _estado.update { it.copy(usuarios = lista, cargando = false, error = null) }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, error = MENSAJE_SIN_CONEXION) }
            }
        }
    }

    // ------------------------- CUADRO DE FORMULARIO -------------------------
    fun nuevo() = _estado.update { it.copy(formulario = FormularioUsuario(), mensaje = null) }

    fun editar(usuario: Usuario) = _estado.update {
        it.copy(
            formulario = FormularioUsuario(
                id = usuario.id, usuario = usuario.usuario, nombre = usuario.nombre, rol = usuario.rol
            ),
            mensaje = null
        )
    }

    fun cerrarFormulario() = _estado.update { it.copy(formulario = null) }

    private fun cambiar(transformar: (FormularioUsuario) -> FormularioUsuario) =
        _estado.update { s -> s.copy(formulario = s.formulario?.let(transformar)) }

    fun onUsuarioChange(valor: String) =
        cambiar { it.copy(usuario = valor, usuarioError = null, errorServidor = null) }

    fun onNombreChange(valor: String) =
        cambiar { it.copy(nombre = valor, nombreError = null, errorServidor = null) }

    fun onClaveChange(valor: String) =
        cambiar { it.copy(clave = valor, claveError = null, errorServidor = null) }

    fun onRolChange(valor: Rol) =
        cambiar { it.copy(rol = valor, errorServidor = null) }

    // ------------------------- GUARDAR (POST / PUT) -------------------------
    fun guardar() {
        val f = _estado.value.formulario ?: return
        if (f.guardando) return

        val usuarioError = if (f.esNuevo && !REGEX_USUARIO.matches(f.usuario.trim()))
            "3 a 20 caracteres: letras, números, punto o guion" else null
        val nombreError = if (f.nombre.isBlank()) "El nombre es obligatorio" else null
        val claveError = when {
            f.esNuevo && f.clave.length < LARGO_MINIMO_CLAVE -> "La clave debe tener al menos $LARGO_MINIMO_CLAVE caracteres"
            !f.esNuevo && f.clave.isNotEmpty() && f.clave.length < LARGO_MINIMO_CLAVE ->
                "La clave debe tener al menos $LARGO_MINIMO_CLAVE caracteres"
            else -> null
        }

        if (usuarioError != null || nombreError != null || claveError != null) {
            cambiar { it.copy(usuarioError = usuarioError, nombreError = nombreError, claveError = claveError) }
            return
        }

        cambiar { it.copy(guardando = true, errorServidor = null) }

        viewModelScope.launch {
            try {
                if (f.esNuevo) {
                    repository.crear(
                        CrearUsuarioRequest(f.usuario.trim().lowercase(), f.nombre.trim(), f.clave, f.rol)
                    )
                } else {
                    repository.editar(
                        f.id,
                        EditarUsuarioRequest(f.nombre.trim(), f.rol, f.clave.ifBlank { null })
                    )
                }
                _estado.update { it.copy(formulario = null, mensaje = "Usuario guardado correctamente") }
                cargar()
            } catch (e: HttpException) {
                cambiar { it.copy(guardando = false, errorServidor = mensajeDe(e)) }
            } catch (e: Exception) {
                cambiar { it.copy(guardando = false, errorServidor = MENSAJE_SIN_CONEXION) }
            }
        }
    }

    // ------------------------- ELIMINAR (DELETE) -------------------------
    fun eliminar(id: Long) {
        viewModelScope.launch {
            try {
                repository.eliminar(id)
                _estado.update { it.copy(mensaje = "Usuario eliminado", error = null) }
                cargar()
            } catch (e: HttpException) {
                _estado.update { it.copy(error = mensajeDe(e), mensaje = null) }
            } catch (e: Exception) {
                _estado.update { it.copy(error = MENSAJE_SIN_CONEXION, mensaje = null) }
            }
        }
    }

    /** Lee el {"mensaje": "..."} que envía el microservicio cuando responde un error. */
    private fun mensajeDe(e: HttpException): String =
        try {
            val cuerpo = e.response()?.errorBody()?.string()
            JsonParser.parseString(cuerpo).asJsonObject.get("mensaje").asString
        } catch (ex: Exception) {
            "Error del servidor (${e.code()})"
        }

    private companion object {
        const val MENSAJE_SIN_CONEXION = "No se pudo conectar con el servidor de usuarios."
        const val LARGO_MINIMO_CLAVE = 4
        val REGEX_USUARIO = Regex("^[A-Za-z0-9._-]{3,20}$")
    }
}
