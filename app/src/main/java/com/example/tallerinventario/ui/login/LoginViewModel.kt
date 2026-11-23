package com.example.tallerinventario.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tallerinventario.data.repository.AuthRepository
import com.example.tallerinventario.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val usuarioError: String? = null,
    val claveError: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val loginExitoso: Boolean = false,
    val usuarioActual: Usuario? = null      // sesión: quién inició sesión (con su rol)
)

class LoginViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun onUsuarioChange(valor: String) =
        _estado.update { it.copy(usuario = valor, usuarioError = null, errorGeneral = null) }

    fun onClaveChange(valor: String) =
        _estado.update { it.copy(clave = valor, claveError = null, errorGeneral = null) }

    fun iniciarSesion() {
        val s = _estado.value
        if (s.cargando) return

        val usuarioError = if (s.usuario.isBlank()) "Ingresa tu usuario" else null
        val claveError = if (s.clave.isBlank()) "Ingresa tu contraseña" else null

        if (usuarioError != null || claveError != null) {
            _estado.update { it.copy(usuarioError = usuarioError, claveError = claveError) }
            return
        }

        _estado.update { it.copy(cargando = true, errorGeneral = null) }

        viewModelScope.launch {
            try {
                val usuario = repository.login(s.usuario, s.clave)
                if (usuario != null) {
                    _estado.update { it.copy(cargando = false, loginExitoso = true, usuarioActual = usuario) }
                } else {
                    _estado.update { it.copy(cargando = false, errorGeneral = "Usuario o contraseña incorrectos") }
                }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(cargando = false, errorGeneral = "No se pudo conectar con el servidor de usuarios. Para entrar sin conexión, inicia sesión al menos una vez con el servidor activo.")
                }
            }
        }
    }

    fun reiniciar() {
        _estado.value = LoginUiState()
    }
}
