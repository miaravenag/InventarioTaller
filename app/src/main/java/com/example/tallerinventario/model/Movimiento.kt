package com.example.tallerinventario.model

/** Los nombres (INGRESO, VENTA...) coinciden con el enum TipoMovimiento del microservicio. */
enum class TipoMovimiento(val etiqueta: String) {
    INGRESO("Ingreso"),
    VENTA("Venta"),
    CONSUMO("Consumo"),
    DEVOLUCION("Devolución"),
    AJUSTE("Ajuste (merma)")
}

/** Cuerpo del POST /api/movimientos. */
data class MovimientoRequest(
    val codigoProducto: String,
    val tipo: TipoMovimiento,
    val cantidad: Int,
    val nota: String
)

/** Movimiento ya registrado (respuesta del microservicio / historial). */
data class Movimiento(
    val id: Long,
    val codigoProducto: String,
    val nombreProducto: String,
    val tipo: TipoMovimiento,
    val cantidad: Int,
    val stockResultante: Int,
    val nota: String?,
    val fecha: String
)
