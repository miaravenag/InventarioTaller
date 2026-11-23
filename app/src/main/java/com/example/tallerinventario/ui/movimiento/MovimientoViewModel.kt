package com.example.tallerinventario.ui.movimiento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tallerinventario.data.repository.MovimientoRepository
import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.model.Movimiento
import com.example.tallerinventario.model.MovimientoRequest
import com.example.tallerinventario.model.TipoMovimiento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class MovimientoUiState(
    val codigo: String = "",
    val tipo: TipoMovimiento = TipoMovimiento.INGRESO,
    val cantidad: String = "",
    val nota: String = "",

    val codigoError: String? = null,
    val cantidadError: String? = null,
    val errorGeneral: String? = null,
    val mensaje: String? = null,

    val guardando: Boolean = false,
    val historial: List<Movimiento> = emptyList()
)

class MovimientoViewModel(
    private val repository: MovimientoRepository,
    private val productoRepository: ProductoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(MovimientoUiState())
    val estado: StateFlow<MovimientoUiState> = _estado.asStateFlow()

    init {
        cargarHistorial()
    }

    fun onCodigoChange(valor: String) =
        _estado.update { it.copy(codigo = valor, codigoError = null, errorGeneral = null, mensaje = null) }

    fun onTipoChange(valor: TipoMovimiento) =
        _estado.update { it.copy(tipo = valor, errorGeneral = null, mensaje = null) }

    fun onCantidadChange(valor: String) =
        _estado.update { it.copy(cantidad = valor, cantidadError = null, errorGeneral = null, mensaje = null) }

    fun onNotaChange(valor: String) =
        _estado.update { it.copy(nota = valor) }

    /** GET al microservicio de movimientos. */
    fun cargarHistorial() {
        viewModelScope.launch {
            try {
                val historial = repository.obtenerHistorial()
                _estado.update { it.copy(historial = historial) }
            } catch (e: Exception) {
                _estado.update { it.copy(errorGeneral = MENSAJE_SIN_CONEXION) }
            }
        }
    }

    /** Valida y registra el movimiento (POST). El microservicio actualiza el stock. */
    fun registrar() {
        val s = _estado.value
        if (s.guardando) return

        val codigo = s.codigo.trim().uppercase()
        val cantidad = s.cantidad.trim().toIntOrNull()

        val codigoError = if (codigo.isEmpty()) "Ingresa el código del producto" else null
        val cantidadError = when {
            s.cantidad.isBlank() -> "La cantidad es obligatoria"
            cantidad == null -> "La cantidad debe ser un número entero"
            cantidad <= 0 -> "La cantidad debe ser mayor a cero"
            else -> null
        }
        if (codigoError != null || cantidadError != null || cantidad == null) {
            _estado.update { it.copy(codigoError = codigoError, cantidadError = cantidadError) }
            return
        }

        _estado.update { it.copy(guardando = true, errorGeneral = null, mensaje = null) }

        viewModelScope.launch {
            try {
                val movimiento = repository.registrar(
                    MovimientoRequest(codigo, s.tipo, cantidad, s.nota.trim())
                )
                // El stock cambió en el servidor: actualizamos la copia local (menú y lista)
                runCatching { productoRepository.sincronizar() }
                _estado.update {
                    it.copy(
                        codigo = "", cantidad = "", nota = "", guardando = false,
                        mensaje = "Movimiento registrado. Stock actual de ${movimiento.nombreProducto}: ${movimiento.stockResultante}"
                    )
                }
                cargarHistorial()
            } catch (e: HttpException) {
                _estado.update {
                    when (e.code()) {
                        404 -> it.copy(guardando = false, codigoError = "No existe un producto con ese código")
                        409 -> it.copy(guardando = false, errorGeneral = "Stock insuficiente para este movimiento")
                        else -> it.copy(guardando = false, errorGeneral = "Error del servidor (${e.code()})")
                    }
                }
            } catch (e: Exception) {
                _estado.update { it.copy(guardando = false, errorGeneral = MENSAJE_SIN_CONEXION) }
            }
        }
    }

    private companion object {
        const val MENSAJE_SIN_CONEXION = "No se pudo conectar con el servidor."
    }
}
