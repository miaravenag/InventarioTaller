package com.example.tallerinventario.ui.reposicion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tallerinventario.data.repository.ProductoRepository
import com.example.tallerinventario.data.repository.ProveedorRepository
import com.example.tallerinventario.model.GrupoReposicion
import com.example.tallerinventario.model.Proveedor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReposicionUiState(
    val grupos: List<GrupoReposicion> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)

class ReposicionViewModel(
    private val productoRepository: ProductoRepository,
    private val proveedorRepository: ProveedorRepository
) : ViewModel() {

    // null = todavía no se consulta la API de proveedores
    private val _proveedores = MutableStateFlow<List<Proveedor>?>(null)
    private val _error = MutableStateFlow<String?>(null)

    /**
     * Productos agotados o bajo el mínimo, agrupados por proveedor.
     * Se recalcula solo cuando cambia el inventario (Room) o llegan los proveedores (API).
     */
    val estado: StateFlow<ReposicionUiState> =
        combine(productoRepository.observarProductos(""), _proveedores, _error) { productos, proveedores, error ->
            val grupos = productos
                .filter { it.requiereReposicion }
                .groupBy { it.proveedorId }
                .map { (proveedorId, lista) ->
                    val proveedor = proveedores?.firstOrNull { it.id == proveedorId }
                        ?: Proveedor(proveedorId, "Proveedor #$proveedorId", "", "")
                    GrupoReposicion(proveedor, lista)
                }
                .sortedBy { it.proveedor.id }
            ReposicionUiState(
                grupos = grupos,
                cargando = proveedores == null && error == null,
                error = error
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReposicionUiState())

    init {
        cargarProveedores()
    }

    /** Consulta la API externa de proveedores. */
    fun cargarProveedores() {
        viewModelScope.launch {
            try {
                _error.value = null
                _proveedores.value = proveedorRepository.obtenerProveedores()
            } catch (e: Exception) {
                _error.value = "No se pudo consultar la API de proveedores."
            }
        }
    }
}
