package com.example.tallerinventario.ui.producto

import com.example.tallerinventario.model.EstadoStock
import com.example.tallerinventario.model.Producto

data class ProductoUiState(
    val id: Long = 0,
    val codigo: String = "",
    val nombre: String = "",
    val categoria: String = "",
    val marca: String = "",
    val cantidad: String = "",
    val stockMinimo: String = "",
    val proveedorId: String = "",

    val codigoError: String? = null,
    val nombreError: String? = null,
    val categoriaError: String? = null,
    val marcaError: String? = null,
    val cantidadError: String? = null,
    val stockMinimoError: String? = null,
    val proveedorError: String? = null,
    val errorGeneral: String? = null,

    val guardando: Boolean = false,
    val guardadoExitosamente: Boolean = false
) {
    val esEdicion: Boolean get() = id != 0L
}

/** Filtros rápidos de la lista. */
enum class FiltroStock(val etiqueta: String) {
    TODOS("Todos"),
    STOCK_BAJO("Stock bajo"),
    AGOTADOS("Agotados");

    fun acepta(p: Producto): Boolean = when (this) {
        TODOS -> true
        STOCK_BAJO -> p.estadoStock == EstadoStock.STOCK_BAJO
        AGOTADOS -> p.estadoStock == EstadoStock.AGOTADO
    }
}

/** Estado de la LISTA de productos. */
data class ProductoListaUiState(
    val productos: List<Producto> = emptyList(),
    val busqueda: String = "",
    val filtro: FiltroStock = FiltroStock.TODOS,
    val cargando: Boolean = true
)

/** Totales mostrados en el menú. */
data class ResumenInventario(
    val total: Int = 0,
    val stockBajo: Int = 0,
    val agotados: Int = 0
)
