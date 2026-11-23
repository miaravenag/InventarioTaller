package com.example.tallerinventario.model

enum class EstadoStock(val etiqueta: String) {
    DISPONIBLE("Disponible"),
    STOCK_BAJO("Stock bajo"),
    AGOTADO("Agotado")
}

/**
 * Producto del inventario. Es el mismo modelo que viaja en el JSON de los microservicios
 * (los nombres de los atributos coinciden con la entidad Producto de Spring Boot).
 */
data class Producto(
    val id: Long = 0,
    val codigo: String,
    val nombre: String,
    val categoria: String,
    val cantidad: Int,
    val stockMinimo: Int,
    val marca: String = "",
    val proveedorId: Int = 1,
    val zona: String = "",
    val estante: String = "",
    val repisa: String = ""
) {
    val estadoStock: EstadoStock
        get() = when {
            cantidad == 0 -> EstadoStock.AGOTADO
            cantidad <= stockMinimo -> EstadoStock.STOCK_BAJO
            else -> EstadoStock.DISPONIBLE
        }

    /** true si el stock está en el mínimo o bajo él (se activa la reposición). */
    val requiereReposicion: Boolean
        get() = cantidad <= stockMinimo

    /** Cantidad sugerida de compra: reponer hasta el doble de la existencia mínima. */
    val cantidadSugerida: Int
        get() = (stockMinimo * 2 - cantidad).coerceAtLeast(1)

    val ubicacionTexto: String
        get() = if (zona.isBlank()) "Sin ubicación"
        else "Zona $zona · Estante $estante · Repisa $repisa"
}
